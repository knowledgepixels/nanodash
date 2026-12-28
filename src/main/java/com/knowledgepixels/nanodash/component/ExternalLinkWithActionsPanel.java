package com.knowledgepixels.nanodash.component;

import com.knowledgepixels.nanodash.Utils;
import com.knowledgepixels.nanodash.component.menu.BaseDisplayMenu;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.link.ExternalLink;
import org.apache.wicket.markup.html.panel.Panel;
import org.apache.wicket.model.IModel;
import org.eclipse.rdf4j.model.IRI;

/**
 * External link with Actions Panel that allows to copy the link and explore it through the Nanodash ExplorePage.
 */
public class ExternalLinkWithActionsPanel extends Panel {

    /**
     * Length beyond which the link's label is cropped. The link itself keeps the whole URI:
     * an auto-escaped IRI -- an AIDA sentence, say -- can run to several hundred characters,
     * and spelling all of it out crowds out everything else on the page.
     */
    private static final int MAX_LABEL_LENGTH = 120;

    private final IModel<String> urlModel;
    private IModel<String> labelModel;
    private IRI sourceNanopub;
    private BaseDisplayMenu customMenu;

    public ExternalLinkWithActionsPanel(String id, IModel<String> urlModel) {
        super(id);
        this.urlModel = urlModel;
    }

    public ExternalLinkWithActionsPanel(String id, IModel<String> urlModel, IModel<String> labelModel) {
        this(id, urlModel);
        this.labelModel = labelModel;
    }

    public ExternalLinkWithActionsPanel(String id, IModel<String> urlModel, IModel<String> labelModel, IRI sourceNanopub) {
        this(id, urlModel, labelModel);
        this.sourceNanopub = sourceNanopub;
    }

    public ExternalLinkWithActionsPanel(String id, IModel<String> urlModel, IModel<String> labelModel, BaseDisplayMenu customMenu) {
        this(id, urlModel, labelModel);
        this.customMenu = customMenu;
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();

        // Cropped for the label only: the href keeps the full URI, as does what "copy" copies.
        IModel<String> croppedUrlModel = () -> {
            String url = urlModel.getObject();
            if (url == null || url.length() <= MAX_LABEL_LENGTH) return url;
            return url.substring(0, MAX_LABEL_LENGTH) + "...";
        };
        // The value can come straight from a request parameter, so it is the href only if it
        // is a URI in one of the allowed schemes, and not, say, a "javascript:" address.
        IModel<String> hrefModel = () -> Utils.isUriValue(urlModel.getObject()) ? urlModel.getObject() : "";
        ExternalLink externalLink = new ExternalLink("externalLink", hrefModel, croppedUrlModel);
        add(externalLink);

        // The "copy link" action is the single entry of a borderless dropdown menu
        // (the .link-copy-menu chevron), not an icon button.
        AjaxLink<Void> copyLinkButton = new AjaxLink<>("copyLinkButton") {
            @Override
            public void onClick(AjaxRequestTarget target) {
                // Written as a string literal with everything escaped that could end it: the
                // value can come straight from a request parameter.
                target.appendJavaScript(
                        "navigator.clipboard.writeText(" + Utils.toJsString(urlModel.getObject()) + ")" +
                        ".then(function() { showToast('Link copied to clipboard!'); })" +
                        ".catch(function(err) { console.error('Copy failed:', err); });"
                );
            }
        };
        add(copyLinkButton);

        // The "explore" action is now reachable via the resource's Explore tab,
        // so this panel no longer shows an explore button or an explore menu.
        // A custom menu (e.g. the space admin actions) is still shown when given.
        add(new Label("exploreButton", "").setVisible(false));
        if (customMenu != null) {
            add(customMenu);
        } else {
            add(new Label("np", "").setVisible(false));
        }
    }

    @Override
    protected void onDetach() {
        super.onDetach();
        urlModel.detach();
        if (labelModel != null) {
            labelModel.detach();
        }
    }

}
