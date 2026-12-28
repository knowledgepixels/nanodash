package com.knowledgepixels.nanodash.page;

import java.io.ByteArrayInputStream;
import java.util.Base64;

import com.knowledgepixels.nanodash.NanopubElement;
import com.knowledgepixels.nanodash.NanopubLookup;
import com.knowledgepixels.nanodash.Utils;
import com.knowledgepixels.nanodash.component.NanopubItem;
import com.knowledgepixels.nanodash.component.TemplateFormPreview;
import org.nanopub.templates.Template;
import com.knowledgepixels.nanodash.component.TitleBar;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.util.string.Strings;
import org.eclipse.rdf4j.rio.RDFFormat;
import org.nanopub.MalformedNanopubException;
import org.nanopub.Nanopub;
import org.nanopub.NanopubImpl;
import org.nanopub.vocabulary.NTEMPLATE;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * ViewPage is the page that displays a single nanopublication.
 */
public class ViewPage extends NanodashPage {

    private static final Logger logger = LoggerFactory.getLogger(ViewPage.class);

    /**
     * The mount path for this page.
     */
    public static final String MOUNT_PATH = "/view";

    /**
     * {@inheritDoc}
     */
    @Override
    public String getMountPath() {
        return MOUNT_PATH;
    }

    /**
     * Constructor for the ViewPage.
     *
     * @param parameters The page parameters containing the nanopub ID and display options.
     */
    public ViewPage(final PageParameters parameters) {
        super(parameters);
        add(new Label("pagetitle", "nanopub view" + titleSuffix()));
        add(new TitleBar("titlebar", this));
        addNanopubItem(this, parameters);
    }

    static void addNanopubItem(NanodashPage page, final PageParameters parameters) {
        Nanopub np;
        String nanopubTrig = parameters.get("_nanopub_trig").toOptionalString();
        boolean isPreview = nanopubTrig != null;
        if (isPreview) {
            try {
                byte[] trig = Base64.getUrlDecoder().decode(nanopubTrig);
                np = new NanopubImpl(new ByteArrayInputStream(trig), RDFFormat.TRIG);
            } catch (MalformedNanopubException | java.io.IOException | IllegalArgumentException ex) {
                throw new RuntimeException("Failed to parse nanopub from '_nanopub_trig' parameter", ex);
            }
        } else {
            // Nothing to show without the nanopub itself, so a failed lookup goes to the
            // not-found page (or, for a malformed id, the error page explaining why).
            NanopubLookup lookup = NanopubLookup.lookUp(parameters.get("id").toString());
            if (!lookup.isFound()) {
                NanopubNotFoundPage.forwardFor(lookup);
            }
            np = lookup.getNanopub();
        }
        boolean showHeader = "on".equals(parameters.get("show-header").toOptionalString());
        boolean showFooter = "on".equals(parameters.get("show-footer").toOptionalString());
        boolean showProv = !"off".equals(parameters.get("show-prov").toOptionalString());
        boolean showPubinfo = !"off".equals(parameters.get("show-pubinfo").toOptionalString());
        String templateId = parameters.get("template").toString(null);
        page.add(new Label("heading", isPreview ? "Preview Nanopublication" : "Nanopublication"));
        // A nanopublication that came in with the request is shown from objects made for this
        // page: nothing vouches for its content, so it goes into none of the shared caches.
        NanopubElement element = isPreview ? NanopubElement.forUnverified(np) : NanopubElement.get(np);
        page.add(new NanopubItem("nanopub", element, templateId).setProvenanceHidden(!showProv).setPubinfoHidden(!showPubinfo).setHeaderHidden(!showHeader).setFooterHidden(!showFooter));

        // Only a nanopublication that carries a template body can be shown as a form. One
        // that merely types a resource as a template — the registration of a template's version-independent IRI, say —
        // has the type but nothing to render (issue #597).
        if (Utils.isNanopubOfClass(np, NTEMPLATE.ASSERTION_TEMPLATE) && Template.hasFullTemplateDefinition(np)) {
            WebMarkupContainer section = new WebMarkupContainer("template-form-preview-section");
            try {
                section.add(new TemplateFormPreview("template-form-preview", np, !isPreview));
            } catch (Exception ex) {
                logger.error("Failed to generate template form preview: {}", ex.getMessage());
                String message = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getName();
                section.add(new Label("template-form-preview", "<p class=\"negative\">Error generating template form preview: " + Strings.escapeMarkup(message) + "</p>").setEscapeModelStrings(false));
            }
            page.add(section);
        } else {
            page.add(new WebMarkupContainer("template-form-preview-section").setVisible(false));
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * A view definition, which is the subject of its own nanopublication page.
     */
    @Override
    protected boolean isIndexable() {
        return false;
    }
}
