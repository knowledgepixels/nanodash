package com.knowledgepixels.nanodash.page;

import java.util.Set;

import org.apache.wicket.Component;
import org.apache.wicket.Page;
import org.apache.wicket.PageReference;
import org.apache.wicket.RestartResponseException;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.form.Button;
import org.apache.wicket.markup.html.form.CheckBox;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.panel.FeedbackPanel;
import org.apache.wicket.model.Model;
import org.apache.wicket.request.flow.RedirectToUrlException;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.validation.IValidatable;
import org.apache.wicket.validation.IValidator;
import org.apache.wicket.validation.ValidationError;
import org.apache.wicket.util.string.Strings;
import org.nanopub.Nanopub;
import org.nanopub.NanopubUtils;
import org.nanopub.vocabulary.NTEMPLATE;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.knowledgepixels.nanodash.NanodashSession;
import com.knowledgepixels.nanodash.NanopubElement;
import com.knowledgepixels.nanodash.NavigationContext;
import com.knowledgepixels.nanodash.PostPublishRefresh;
import com.knowledgepixels.nanodash.ProtectedNanopubs;
import com.knowledgepixels.nanodash.Utils;
import com.knowledgepixels.nanodash.WicketApplication;
import com.knowledgepixels.nanodash.component.NanopubItem;
import com.knowledgepixels.nanodash.component.PublishForm;
import com.knowledgepixels.nanodash.component.TemplateFormPreview;
import org.nanopub.templates.Template;
import com.knowledgepixels.nanodash.component.TitleBar;
import com.knowledgepixels.nanodash.domain.AbstractResourceWithProfile;
import com.knowledgepixels.nanodash.component.NanodashForm;

public class PreviewPage extends NanodashPage {

    private static final Logger logger = LoggerFactory.getLogger(PreviewPage.class);

    public static final String MOUNT_PATH = "/preview";

    @Override
    public String getMountPath() {
        return MOUNT_PATH;
    }

    public PreviewPage(final PageParameters parameters) {
        super(parameters);
        add(new Label("pagetitle", "Preview Nanopublication" + titleSuffix()));

        add(new TitleBar("titlebar", this));

        String previewId = parameters.get("id").toString();
        if (previewId == null) {
            throw new RestartResponseException(NavigationContext.homePageClass());
        }

        NanodashSession.PreviewNanopub preview = NanodashSession.get().getPreviewNanopub(previewId);
        if (preview == null) {
            throw new RestartResponseException(NavigationContext.homePageClass());
        }

        Nanopub signedNp = preview.getNanopub();
        PageParameters pageParams = preview.getPageParams();
        Class<? extends org.apache.wicket.markup.html.WebPage> confirmPageClass = preview.getConfirmPageClass();

        add(new NanopubItem("nanopub", NanopubElement.get(signedNp)).noActions());

        FeedbackPanel feedbackPanel = new FeedbackPanel("feedback");
        feedbackPanel.setOutputMarkupId(true);
        add(feedbackPanel);

        Form<Void> form = new NanodashForm<Void>("form") {
            @Override
            protected void onSubmit() {
                publishPreviewed(signedNp, pageParams, confirmPageClass, feedbackPanel,
                        () -> NanodashSession.get().removePreviewNanopub(previewId));
            }
        };
        add(form);

        // The protected marker is part of the signed nanopublication and so cannot be taken back
        // here: the checkbox is shown ticked and disabled, to say what this preview is (#671).
        boolean isProtected = ProtectedNanopubs.isProtected(signedNp);
        WebMarkupContainer protectedSection = new WebMarkupContainer("protected-section");
        protectedSection.add(new CheckBox("protectedcheck", new Model<>(true)).setEnabled(false));
        protectedSection.add(new Label("protected-note", ProtectedNanopubs.STAYS_LOCAL_NOTE));
        protectedSection.setVisible(isProtected);
        form.add(protectedSection);

        // Consent is about open publication, so a protected nanopublication has nothing to
        // consent to and no checkbox — the same rule as in the publish form.
        WebMarkupContainer consentSection = new WebMarkupContainer("consent-section");
        CheckBox consentCheck = new CheckBox("consentcheck", new Model<>(preview.isConsentChecked()));
        consentCheck.setRequired(!isProtected);
        consentCheck.add(new IValidator<Boolean>() {

            @Override
            public void validate(IValidatable<Boolean> validatable) {
                if (!Boolean.TRUE.equals(validatable.getValue())) {
                    validatable.error(new ValidationError("You need to check the checkbox that you understand the consequences."));
                }
            }

        });
        consentSection.add(consentCheck);
        consentSection.add(new Label("consenttext", PublishForm.getConsentText()));
        consentSection.setVisible(!isProtected);
        form.add(consentSection);

        Button discardButton = new Button("discard-button") {
            @Override
            public void onSubmit() {
                NanodashSession.get().removePreviewNanopub(previewId);
                PageReference ref = preview.getSourcePageRef();
                Page sourcePage = (ref != null) ? ref.getPage() : null;
                if (sourcePage != null) {
                    setResponsePage(sourcePage);
                } else {
                    throw new RestartResponseException(PublishPage.class, new PageParameters(pageParams));
                }
            }
        };
        discardButton.setDefaultFormProcessing(false);
        form.add(discardButton);

        // Only a nanopublication that carries a template body can be shown as a form. One
        // that merely types a resource as a template — the registration of a template's version-independent IRI, say —
        // has the type but nothing to render (issue #597).
        if (Utils.isNanopubOfClass(signedNp, NTEMPLATE.ASSERTION_TEMPLATE) && Template.hasFullTemplateDefinition(signedNp)) {
            WebMarkupContainer section = new WebMarkupContainer("template-form-preview-section");
            try {
                section.add(new TemplateFormPreview("template-form-preview", signedNp));
            } catch (Exception ex) {
                logger.error("Failed to generate template form preview: {}", ex.getMessage());
                String message = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getName();
                section.add(new Label("template-form-preview", "<p class=\"negative\">Error generating template form preview: " + Strings.escapeMarkup(message) + "</p>").setEscapeModelStrings(false));
            }
            add(section);
        } else {
            add(new WebMarkupContainer("template-form-preview-section").setVisible(false));
        }
    }

    /**
     * Publishes a nanopublication that has been shown as a preview, and forwards to where it is
     * to be seen, as the publish form would have. Shared by this page and the preview inside an
     * inline publish form ({@link com.knowledgepixels.nanodash.component.InlinePreviewPanel}).
     * Returns only if it was not published, having said why on the given component.
     *
     * @param signedNp         the previewed nanopublication
     * @param pageParams       the parameters of the form it was made with
     * @param confirmPageClass the connector's confirmation page, or null
     * @param feedback         where to report a failure
     * @param onPublished      run once it is published, before forwarding; may be null
     */
    public static void publishPreviewed(Nanopub signedNp, PageParameters pageParams,
            Class<? extends WebPage> confirmPageClass, Component feedback, Runnable onPublished) {
        try {
            // The source nanopub being superseded or overridden is named in the page params.
            if (PublishForm.isSourceOutdated(pageParams)) {
                feedback.error("This nanopublication is no longer the latest version, so it cannot be published from preview.");
                return;
            }

            String npUrl = Utils.publishNanopub(signedNp);
            logger.info("Nanopublication published from preview: {}", npUrl);
            Utils.cacheNanopub(signedNp);
            if (onPublished != null) {
                onPublished.run();
            }

            String toRefresh = pageParams.get("refresh-upon-publish").toString("");
            if (!toRefresh.isEmpty()) {
                WicketApplication.get().notifyNanopubPublished(signedNp, toRefresh, 5 * 1000);
            }

            // The redirect target comes with the request, so it is followed only if it is a
            // path here or a web address; otherwise the normal forward below applies.
            if (Utils.isRedirectUrl(pageParams.get("postpub-redirect-url").toString())) {
                String forwardUrl = pageParams.get("postpub-redirect-url").toString();
                if (forwardUrl.contains("?")) {
                    throw new RedirectToUrlException(forwardUrl);
                }
                Set<String> introducedIds = NanopubUtils.getIntroducedIriIds(signedNp);
                String redirectId = introducedIds.size() == 1
                        ? introducedIds.iterator().next()
                        : signedNp.getUri().stringValue();
                String paramString = Utils.getPageParametersAsString(new PageParameters().set("id", redirectId));
                throw new RedirectToUrlException(forwardUrl + "?" + paramString);
            }

            String contextId = NavigationContext.getContextId(pageParams);
            if (contextId == null) contextId = "";
            // Broaden the refresh: also force-refresh the context resource's own
            // data so the page we redirect to reflects the just-published change,
            // not only the specific view query that was acted on. Only for
            // publications that can change the page structure; see #622 and
            // PostPublishRefresh.
            if (!contextId.isEmpty() && !contextId.equals(toRefresh)
                    && AbstractResourceWithProfile.isResourceWithProfile(contextId)
                    && PostPublishRefresh.changesPageStructure(signedNp, contextId)) {
                WicketApplication.get().notifyNanopubPublished(signedNp, contextId, 5 * 1000);
            }
            if (confirmPageClass != null) {
                // Connector flow: show the connector's own confirmation page.
                throw new RestartResponseException(
                        confirmPageClass,
                        new PageParameters(pageParams).set("id", signedNp.getUri().stringValue())
                );
            }
            // Forward to the context resource's page, or home if no context; always throws.
            NavigationContext.redirectAfterPublish(signedNp, pageParams);
        } catch (RestartResponseException | RedirectToUrlException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error("Nanopublication publishing from preview failed: {}", ex.getMessage());
            String message = ex.getClass().getName();
            if (ex.getMessage() != null) {
                message = ex.getMessage();
            }
            feedback.error(message);
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * An unpublished nanopublication, only meaningful inside the session that made it.
     */
    @Override
    protected boolean isIndexable() {
        return false;
    }
}
