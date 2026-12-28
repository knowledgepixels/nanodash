package com.knowledgepixels.nanodash.component;

import com.knowledgepixels.nanodash.NanodashSession;
import com.knowledgepixels.nanodash.domain.User;
import com.knowledgepixels.nanodash.template.ContextType;
import com.knowledgepixels.nanodash.template.TemplateDescriptions;
import org.nanopub.templates.Template;
import com.knowledgepixels.nanodash.template.TemplateContext;
import com.knowledgepixels.nanodash.template.TemplateData;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.markup.html.panel.Panel;
import org.eclipse.rdf4j.model.IRI;
import org.nanopub.Nanopub;

import java.util.ArrayList;
import java.util.List;

/**
 * A preview panel that shows what the template form will look like when used,
 * without the consent checkbox and publish/preview buttons.
 */
public class TemplateFormPreview extends Panel {

    /**
     * Creates a form preview for a template nanopub that may not yet be published.
     *
     * @param id              the Wicket component ID
     * @param templateNanopub the nanopub that defines the assertion template to preview
     */
    public TemplateFormPreview(String id, Nanopub templateNanopub) {
        this(id, templateNanopub, true);
    }

    /**
     * Creates a form preview for a template nanopub that may not yet be published.
     *
     * @param id                     the Wicket component ID
     * @param templateNanopub        the nanopub that defines the assertion template to preview
     * @param lookupApiChecksEnabled false for a nanopub that came in with a request, whose
     *                               lookup APIs are then not called just for showing it
     */
    public TemplateFormPreview(String id, Nanopub templateNanopub, boolean lookupApiChecksEnabled) {
        super(id);

        // The template is read for this preview only and not registered: the nanopub may be
        // unpublished, or not what its URI claims, and the registered templates are shared.
        // Reading answers with null for a nanopublication it cannot read as a template,
        // which is a state worth saying out loud: the callers show what is thrown.
        Template template = TemplateData.readTemplate(templateNanopub);
        if (template == null) {
            throw new IllegalArgumentException(
                    "This nanopublication does not define a template that can be shown as a form: "
                    + templateNanopub.getUri());
        }
        String templateId = template.getId();

        String targetNamespace = template.getTargetNamespace();
        if (targetNamespace == null) {
            targetNamespace = Template.DEFAULT_TARGET_NAMESPACE;
        }
        targetNamespace = targetNamespace + "~~~ARTIFACTCODE~~~/";

        // Assertion context
        TemplateContext assertionContext = new TemplateContext(ContextType.ASSERTION, template, "statement", targetNamespace);
        assertionContext.setLookupApiChecksEnabled(lookupApiChecksEnabled);
        assertionContext.initStatements();
        assertionContext.finalizeStatements();

        // Provenance context
        String prTemplateId;
        if (template.getDefaultProvenance() != null) {
            prTemplateId = template.getDefaultProvenance().stringValue();
        } else {
            prTemplateId = PublishForm.DEFAULT_PROV_TEMPLATE;
        }
        TemplateContext provenanceContext = new TemplateContext(ContextType.PROVENANCE, prTemplateId, "pr-statement", targetNamespace);
        provenanceContext.initStatements();
        provenanceContext.finalizeStatements();

        // Pubinfo contexts
        List<TemplateContext> pubInfoContexts = new ArrayList<>();
        pubInfoContexts.add(new TemplateContext(ContextType.PUBINFO, PublishForm.CREATOR_PUB_INFO_TEMPLATE, "pi-statement", targetNamespace));
        TemplateContext licenseContext = new TemplateContext(ContextType.PUBINFO, PublishForm.LICENSE_PUB_INFO_TEMPLATE, "pi-statement", targetNamespace);
        IRI defaultLicense = User.getDefaultLicense(NanodashSession.get().getUserIri());
        if (defaultLicense != null) {
            licenseContext.setParam("license", defaultLicense.stringValue());
        }
        pubInfoContexts.add(licenseContext);
        for (IRI r : template.getRequiredPubInfoElements()) {
            String rId = r.stringValue();
            boolean alreadyAdded = false;
            for (TemplateContext c : pubInfoContexts) {
                if (c.getTemplate().hasId(rId)) {
                    alreadyAdded = true;
                    break;
                }
            }
            if (!alreadyAdded) {
                pubInfoContexts.add(new TemplateContext(ContextType.PUBINFO, rId, "pi-statement", targetNamespace));
            }
        }
        for (TemplateContext c : pubInfoContexts) {
            c.initStatements();
            c.finalizeStatements();
        }

        // Statements that cannot produce valid RDF (e.g. a literal in subject position) are
        // listed above the form, which still renders so the problem can be located in it.
        List<String> statementErrors = template.getStatementErrors();
        WebMarkupContainer errorSection = new WebMarkupContainer("errors");
        errorSection.add(new ListView<String>("error", statementErrors) {
            protected void populateItem(ListItem<String> item) {
                item.add(new Label("errormessage", item.getModelObject()));
            }
        });
        errorSection.setVisible(!statementErrors.isEmpty());
        add(errorSection);

        // Build the form (needed for Wicket form components to render, but no submit action)
        Form<?> form = new NanodashForm<Void>("form");

        // Assertion section
        form.add(PublishForm.newSourceMenu("templatelink", templateId));
        form.add(new Label("templatename", template.getLabel()));
        form.add(new Label("templatedesc", TemplateDescriptions.getDescription(template)).setEscapeModelStrings(false));

        form.add(new ListView<StatementItem>("statements", assertionContext.getStatementItems()) {
            protected void populateItem(ListItem<StatementItem> item) {
                item.add(item.getModelObject());
            }
        });

        // Provenance section
        form.add(new Label("prtemplatename", provenanceContext.getTemplate().getLabel()));
        form.add(PublishForm.newSourceMenu("prtemplatelink", provenanceContext.getTemplate().getId()));

        form.add(new ListView<StatementItem>("pr-statements", provenanceContext.getStatementItems()) {
            protected void populateItem(ListItem<StatementItem> item) {
                item.add(item.getModelObject());
            }
        });

        // Pubinfo section
        form.add(new ListView<TemplateContext>("pis", pubInfoContexts) {
            protected void populateItem(ListItem<TemplateContext> item) {
                TemplateContext pic = item.getModelObject();
                item.add(new Label("pitemplatename", pic.getTemplate().getLabel()));
                item.add(PublishForm.newSourceMenu("pitemplatelink", pic.getTemplate().getId()));
                item.add(new ListView<StatementItem>("pi-statements", pic.getStatementItems()) {
                    protected void populateItem(ListItem<StatementItem> item) {
                        item.add(item.getModelObject());
                    }
                });
            }
        });

        add(form);
    }

}
