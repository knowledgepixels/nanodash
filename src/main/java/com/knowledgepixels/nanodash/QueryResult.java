package com.knowledgepixels.nanodash;

import com.knowledgepixels.nanodash.component.NanodashLink;
import com.knowledgepixels.nanodash.component.QueryResultComponentFactory;
import com.knowledgepixels.nanodash.component.menu.ViewDisplayMenu;
import com.knowledgepixels.nanodash.domain.AbstractResourceWithProfile;
import com.knowledgepixels.nanodash.page.NanodashPage;
import com.knowledgepixels.nanodash.page.PublishPage;
import com.knowledgepixels.nanodash.page.UserPage;
import com.knowledgepixels.nanodash.template.TemplateData;
import org.apache.wicket.Component;
import org.apache.wicket.markup.ComponentTag;
import org.apache.wicket.markup.MarkupStream;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.panel.Panel;
import org.apache.wicket.request.cycle.RequestCycle;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.util.string.Strings;
import org.nanopub.extra.services.ApiResponse;
import org.nanopub.extra.services.QueryRef;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.UnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Abstract base class for displaying query results in different formats.
 */
public abstract class QueryResult extends Panel {

    /**
     * Leaves the description out, for a view rendered without its title row: the paragraph
     * explains a titled view, and on its own above bare results it reads as content.
     */
    protected void hideDescription() {
        descriptionLabel.setVisible(false);
    }

    /**
     * A view-level action, shown as a top entry of the view's dropdown menu.
     *
     * @param label     the menu entry's text
     * @param pageClass the page the entry links to
     * @param params    the parameters passed to that page
     */
    public record MenuAction(String label, Class<? extends NanodashPage> pageClass, PageParameters params) implements Serializable {
    }

    /**
     * The note shown where a view has no results to show.
     */
    protected static final String NOTHING_FOUND_NOTE = "(nothing found)";

    protected final List<MenuAction> menuActions = new ArrayList<>();
    protected String contextId;
    protected String partId;
    protected String postPublishTab;
    // The ref (root definition) this view is pinned to (?root=), used to scope per-entry
    // action visibility to the claimant being viewed. Null = the resource's representative
    // ref. See docs/space-ref-identity.md.
    protected String refRoot;
    protected boolean finalized = false;
    protected final QueryRef queryRef;
    protected final ViewDisplay viewDisplay;
    protected final ApiResponse response;
    protected AbstractResourceWithProfile resourceWithProfile;
    protected AbstractResourceWithProfile pageResource;
    protected boolean showViewDisplayMenu = true;
    protected final GrlcQuery grlcQuery;

    /**
     * The view's description, shown below its title. See {@link #hideDescription()}.
     */
    private final Label descriptionLabel;

    /**
     * Constructor for QueryResult.
     *
     * @param markupId    the markup ID
     * @param queryRef    the query reference
     * @param response    the API response
     * @param viewDisplay the view display
     */
    public QueryResult(String markupId, QueryRef queryRef, ApiResponse response, ViewDisplay viewDisplay) {
        super(markupId);
        this.queryRef = queryRef;
        this.viewDisplay = viewDisplay;
        this.response = response;
        this.grlcQuery = GrlcQuery.get(queryRef);

        // Every view carries an id in the rendered page, so that it can be replaced on its
        // own over Ajax — which is how "refresh now" updates one view without re-rendering
        // the page. Without it the replacement would be written under an id the browser has
        // never seen, leaving the old markup (and its now-removed links) in place.
        setOutputMarkupId(true);

        // The spinner shown beside the title while this view's results are being brought up
        // to date; hidden until someone turns it on (see RefreshingResultPanel). It lives in
        // the title row, right after the title, where the row's own layout keeps it clear of
        // everything — see the .refresh-spinner rules in style.css.
        //
        // When the results are older than a refresh that failed, the same spot holds a short
        // note saying so instead (issue #889). Results from the cache look current otherwise,
        // and the query may keep failing for a while.
        refreshFailed = response != null && ApiCache.lastAttemptFailed(queryRef);
        refreshIndicator = new WebMarkupContainer("refresh-indicator") {

            @Override
            protected void onConfigure() {
                super.onConfigure();
                setVisible(refreshing || refreshFailed);
            }

            @Override
            protected void onComponentTag(ComponentTag tag) {
                super.onComponentTag(tag);
                if (!refreshing) {
                    tag.put("class", "refresh-failed");
                    tag.put("title", "The query failed when it was last run. These results are from an earlier run.");
                }
            }

            @Override
            public void onComponentTagBody(MarkupStream markupStream, ComponentTag openTag) {
                if (refreshing) {
                    super.onComponentTagBody(markupStream, openTag);
                } else {
                    replaceComponentTagBody(markupStream, openTag, REFRESH_FAILED_NOTE);
                }
            }

        };
        refreshIndicator.setOutputMarkupPlaceholderTag(true);
        add(refreshIndicator);

        // The view's explaining paragraph, below its title (issue #735). Every view kind
        // shows it the same way, so it is added here rather than in each of them; a view
        // that declares none, and one rendered without its title row, show nothing (see
        // hideDescription).
        String description = viewDisplay == null ? null : viewDisplay.getDescription();
        // Markup is allowed and was sanitized when the view was read, as elsewhere.
        descriptionLabel = new Label("description", description);
        descriptionLabel.setEscapeModelStrings(false);
        descriptionLabel.setVisible(description != null && !description.isBlank());
        add(descriptionLabel);
    }

    private final WebMarkupContainer refreshIndicator;
    private boolean refreshing = false;
    private boolean refreshFailed;

    /**
     * The note shown beside the title of a view whose results are older than a refresh that
     * failed.
     */
    public static final String REFRESH_FAILED_NOTE = "Couldn't refresh, showing older results";

    /**
     * The query reference this view's results come from.
     *
     * @return the query reference
     */
    public QueryRef getQueryRef() {
        return queryRef;
    }

    /**
     * The results this view is showing. Available to the action-link builder, which runs
     * after the response has arrived, so a view-level action can take a value from the rows
     * (see {@link com.knowledgepixels.nanodash.component.ViewActionMappings}).
     *
     * @return the API response
     */
    public ApiResponse getApiResponse() {
        return response;
    }

    /**
     * The version of the view definition this view display is showing, as the id to hand to
     * {@link View#refreshLatestVersion(String)} when checking for a newer one.
     *
     * @return the shown view's id, or null if this result has no view behind it
     */
    public String getShownViewId() {
        View view = (viewDisplay == null ? null : viewDisplay.getView());
        return view == null ? null : view.getId();
    }

    /**
     * Shows or hides the spinner beside this view's title.
     *
     * @param refreshing true while the view's results are being brought up to date
     */
    public void setRefreshing(boolean refreshing) {
        this.refreshing = refreshing;
    }

    /**
     * Sets whether this view's results are older than a refresh that failed, which puts a
     * short note beside the title while no spinner is showing there.
     *
     * @param refreshFailed true if the latest refresh of these results failed or timed out
     */
    public void setRefreshFailed(boolean refreshFailed) {
        this.refreshFailed = refreshFailed;
    }

    /**
     * The spinner component itself (or the note in its place), so a caller that changes it
     * over Ajax can repaint just that instead of the whole view.
     *
     * @return the refresh indicator
     */
    public Component getRefreshIndicator() {
        return refreshIndicator;
    }

    /**
     * Builds this view again from the current state of the cache, as a component that can
     * take this one's place. Used to refresh a single view where it stands (see the "refresh
     * now" entry of its menu) instead of re-rendering the page around it.
     * <p>
     * With the view's results just marked as outdated, the rebuild comes back as the results
     * that are on screen now plus a spinner, which swaps in the new ones by itself once the
     * query has run.
     *
     * @param markupId the id the replacement must take, i.e. that of the component it replaces
     * @return the replacement component
     */
    public Component rebuild(String markupId) {
        // The part id is only set when it differs from the context; otherwise the view is
        // shown for the context resource itself.
        String id = partId != null ? partId : contextId;
        Component rebuilt = QueryResultComponentFactory.build(markupId, queryRef, viewDisplay,
                resourceWithProfile, id, contextId, refRoot);
        if (rebuilt != null) rebuilt.setOutputMarkupId(true);
        return rebuilt;
    }

    @Override
    protected void onBeforeRender() {
        if (!finalized) {
            // View-level actions used to render as a button strip in the header here;
            // they now live as the top entries of the view's dropdown menu instead.
            add(new Label("buttons").setVisible(false));
            if (showViewDisplayMenu) {
                boolean svgDownload = offersSvgDownload();
                if (viewDisplay.getNanopubId() != null || !menuActions.isEmpty() || svgDownload) {
                    add(new ViewDisplayMenu("np", viewDisplay, queryRef, pageResource, menuActions, svgDownload));
                } else {
                    add(new Label("np").setVisible(false));
                }
            }
            finalized = true;
        }
        super.onBeforeRender();
    }

    /**
     * Whether this view, as a whole, is one figure that can be taken away as an SVG file,
     * which puts "download as SVG" in its menu — and gives it a menu where it would
     * otherwise have none, as on the full-screen page, where a view has no display.
     *
     * @return true if the view's menu should offer the download
     */
    protected boolean offersSvgDownload() {
        return false;
    }

    /**
     * The view-level actions to render as top entries of the view's dropdown menu.
     *
     * @return the collected view-level menu actions
     */
    public List<MenuAction> getMenuActions() {
        return menuActions;
    }

    /**
     * Set the resource with profile for this component.
     *
     * @param resourceWithProfile The resource with profile to set.
     */
    public void setResourceWithProfile(AbstractResourceWithProfile resourceWithProfile) {
        this.resourceWithProfile = resourceWithProfile;
    }

    public void setPageResource(AbstractResourceWithProfile pageResource) {
        this.pageResource = pageResource;
    }

    /**
     * Set the context ID for this component.
     *
     * @param contextId The context ID to set.
     */
    public void setContextId(String contextId) {
        this.contextId = contextId;
    }

    /**
     * Set the part ID when this view is shown on a part page (e.g. paper collection).
     * Used for redirect-after-publish to return to the part page.
     *
     * @param partId The part ID to set, or null when on the main context page.
     */
    public void setPartId(String partId) {
        this.partId = partId;
    }

    /**
     * Set the tab to return to after publishing one of this view's action
     * buttons (e.g. {@code "about"} so a space's About-tab views send the user
     * back to About instead of the default Content tab). Null leaves the
     * post-publish redirect on its default tab.
     *
     * @param postPublishTab the tab name, or null for the default
     */
    public void setPostPublishTab(String postPublishTab) {
        this.postPublishTab = postPublishTab;
    }

    /**
     * Set the ref (root definition) this view is pinned to, so per-entry action visibility
     * is gated against that claimant's authority rather than the resource's representative
     * ref. Null = representative ref. See docs/space-ref-identity.md.
     *
     * @param refRoot the ref's root nanopub, or null
     */
    public void setRefRoot(String refRoot) {
        this.refRoot = refRoot;
    }

    /**
     * @return the tab to return to after publishing via an action button, or null for the default
     */
    public String getPostPublishTab() {
        return postPublishTab;
    }

    // A view-level action button; collected here and rendered as a top entry of the
    // view's dropdown menu (see ViewDisplayMenu).
    public void addButton(String label, Class<? extends NanodashPage> pageClass, PageParameters parameters) {
        if (parameters == null) {
            parameters = new PageParameters();
        }
        if (contextId != null) {
            parameters.set("context", contextId);
        }
        menuActions.add(new MenuAction(label, pageClass, parameters));
    }

    /**
     * The navigation context to stamp on links in result cells: this view's context
     * resource if bound to one, else the page's navigation context. Only usable at
     * render time (needs the page). Visible to the view types that build their links
     * as URLs rather than components (see the network view).
     *
     * @return the context id, or null if neither is set
     */
    protected String renderContextId() {
        if (contextId != null) return contextId;
        if (getPage() instanceof NanodashPage nanodashPage) return nanodashPage.getContextId();
        return null;
    }

    /**
     * The resource part to stamp on links in result cells, next to
     * {@link #renderContextId()}: the part this view is bound to, else the part the page
     * was reached under. A part only travels together with its own context (issue #697),
     * so it is dropped when the links carry a different one. Only usable at render time.
     *
     * @return the part id, or null if none applies
     */
    private String renderPartId() {
        if (partId != null) return partId;
        if (getPage() instanceof NanodashPage nanodashPage
                && Objects.equals(renderContextId(), nanodashPage.getIncomingContextId())) {
            return nanodashPage.getPartId();
        }
        return null;
    }

    /**
     * The label to carry along with {@link #renderPartId()}, so the target page's
     * back-link can name the part. Only known where the page is the part's own.
     *
     * @return the part label, or null if none is known
     */
    private String renderPartLabel() {
        if (getPage() instanceof NanodashPage nanodashPage
                && Objects.equals(renderPartId(), nanodashPage.getPartId())) {
            return nanodashPage.getPartLabel();
        }
        return null;
    }

    /**
     * A page reference for a result row's own resource part, reached from this view: the
     * part page of the given IRI under this view's navigation context, carrying the given
     * label as the page title where the part declares none, plus the part this page was
     * reached under so the target's back-link can name it (issue #697). Only usable at
     * render time (needs the page).
     *
     * @param partId the row's resource IRI
     * @param label  the label to show for it, or null to fall back to its short name
     * @return the page reference, or null when no navigation context is known (a part
     * page cannot resolve a part without its maintaining resource)
     */
    protected NanodashPageRef partPageRef(String partId, String label) {
        String ctx = renderContextId();
        NanodashPageRef ref = NavigationContext.getPartPageRef(partId, label, ctx);
        if (ref == null) return null;
        NavigationContext.withPart(ref.getParameters(), renderPartId(), renderPartLabel(), ctx);
        return ref;
    }

    /**
     * The navigation parameters to append to a hand-built app-internal link in a result
     * cell: the {@code &context=...} suffix, plus the resource part the page was reached
     * under where that applies (issue #697). Empty string when no context is set. Only
     * usable at render time (needs the page).
     *
     * @param url the link the parameters are appended to, or null if not known yet
     * @return the URL parameter suffix, possibly empty
     */
    protected String linkNavParams(String url) {
        // Not for a crawler: these say where the visitor came from, and adding them makes
        // one target page a different URL per route, which is a crawl of the cross-product
        // (issue #804). A link that needs its context to resolve at all -- a resource part,
        // which cannot be found without its maintaining resource -- is not built here but
        // through NavigationContext.getPartPageRef, and keeps it.
        if (CrawlerRequest.isCrawler()) return "";
        String ctx = renderContextId();
        if (ctx == null) return "";
        StringBuilder params = new StringBuilder("&context=").append(Utils.urlEncode(ctx));
        String part = renderPartId();
        // Not on a link to the part itself, nor on one up to the resource maintaining
        // it: the part is then either the destination or behind the user.
        if (part != null && !namesResource(url, part) && !namesResource(url, ctx)) {
            params.append("&part=").append(Utils.urlEncode(part));
            String partLabel = renderPartLabel();
            if (partLabel != null && !partLabel.isBlank()) {
                params.append("&part-label=").append(Utils.urlEncode(partLabel));
            }
        }
        return params.toString();
    }

    /**
     * The URL for a result row's agent cell: the person's part page under this view's
     * navigation context where that context shows something about people, else their own
     * page. Carries the name the row already resolved, so the part page is titled with it
     * rather than with the bare ORCID number.
     * <p>
     * A cell naming a person is built as a plain {@code href} rather than through
     * {@link NanodashLink}, so neither its routing nor the navigation-parameter behaviors
     * reach it. That is why a space's own listings -- its organizers, its programme
     * committee -- led to the general profile while the same person clicked in an ordinary
     * IRI cell led to their page in that space (issue #822).
     *
     * @param agentIri the person's IRI
     * @param label    the name shown for them, or null if none was resolved
     * @return the cell link's URL, navigation parameters included
     */
    protected String agentCellUrl(String agentIri, String label) {
        if (NanodashLink.leadsToAgentPartPage(agentIri, renderContextId())) {
            NanodashPageRef partRef = partPageRef(agentIri, label);
            if (partRef != null) {
                return RequestCycle.get().urlFor(partRef.getPageClass(), partRef.getParameters()).toString();
            }
        }
        String url = UserPage.MOUNT_PATH + "?id=" + Utils.urlEncode(agentIri);
        return url + linkNavParams(url);
    }

    /**
     * Whether the given app-internal link points at the given resource, i.e. carries it
     * as its {@code id}. The sanitizer writes "=" as "&#61;", so both spellings count.
     *
     * @param url        the link to check, or null
     * @param resourceId the resource id to look for
     * @return true if the link's id is that resource
     */
    static boolean namesResource(String url, String resourceId) {
        if (url == null) return false;
        String encoded = Utils.urlEncode(resourceId);
        return url.contains("id=" + encoded) || url.contains("id&#61;" + encoded);
    }

    private static final Pattern INTERNAL_HREF_PATTERN = Pattern.compile("href=\"(/[^\"]*)\"");

    /**
     * Appends the navigation context, and the resource part where one applies, to
     * app-internal links ({@code href="/..."}) inside sanitized result-cell HTML, so
     * ready-made links coming from the query data itself (e.g. template or query links
     * emitted by the SPARQL) also lead back to where the user came from. Links already
     * carrying a context are left alone.
     *
     * @param sanitizedHtml the sanitized cell HTML, or null
     * @return the HTML with context-enriched internal links
     */
    protected String withNavParamsInHtmlLinks(String sanitizedHtml) {
        if (renderContextId() == null || sanitizedHtml == null) return sanitizedHtml;
        return withNavParamsInHtmlLinks(sanitizedHtml, this::linkNavParams);
    }

    /**
     * The rewriting behind {@link #withNavParamsInHtmlLinks(String)}, apart from the page
     * it takes the parameters from.
     *
     * @param sanitizedHtml the sanitized cell HTML
     * @param navParams     gives the parameter suffix for a link: empty, or starting with "&amp;"
     * @return the HTML with the suffix appended to its internal links
     */
    static String withNavParamsInHtmlLinks(String sanitizedHtml, UnaryOperator<String> navParams) {
        Matcher m = INTERNAL_HREF_PATTERN.matcher(sanitizedHtml);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String url = m.group(1);
            String replacement = m.group();
            // The sanitizer escapes "=" as "&#61;", so check both spellings.
            if (!url.contains("context=") && !url.contains("context&#61;")) {
                String suffix = navParams.apply(url);
                // Nothing to append for a crawler, whose links carry no navigation
                // parameters at all (issue #804): the link stays as the data has it.
                if (!suffix.isEmpty()) {
                    String separator = url.contains("?") ? "&amp;" : "?";
                    // The suffix starts with "&", which the separator replaces.
                    replacement = "href=\"" + url + separator + suffix.substring(1).replace("&", "&amp;") + "\"";
                }
            }
            m.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    // An "<a ...>" start tag in sanitized cell HTML, with its attribute part.
    private static final Pattern ANCHOR_TAG_PATTERN = Pattern.compile("<a\\b([^>]*)>", Pattern.CASE_INSENSITIVE);
    private static final Pattern HREF_ATTRIBUTE_PATTERN = Pattern.compile("href=\"([^\"]*)\"");

    // The look given to publish links in result content: the small transparent button
    // used for secondary actions elsewhere in the app.
    private static final String PUBLISH_BUTTON_CLASSES = "smallbutton button light";

    /**
     * Prepares raw HTML coming from query data for display in result content: it is
     * sanitized, its app-internal links get the navigation context, and its links to
     * the publish form are turned into buttons.
     *
     * @param rawHtml the raw HTML from the query data, or null
     * @return the sanitized and enriched HTML
     */
    protected String cellHtml(String rawHtml) {
        return withPublishLinksAsButtons(withNavParamsInHtmlLinks(Utils.sanitizeHtml(rawHtml)));
    }

    /**
     * Shows links to the publish form as buttons, so that the actions a view offers
     * stand out from the links to content. Only links that don't bring their own class
     * are styled.
     *
     * @param sanitizedHtml the sanitized cell HTML, or null
     * @return the HTML with publish links marked as buttons
     */
    protected static String withPublishLinksAsButtons(String sanitizedHtml) {
        if (sanitizedHtml == null) return null;
        Matcher m = ANCHOR_TAG_PATTERN.matcher(sanitizedHtml);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String attributes = m.group(1);
            String replacement = m.group();
            Matcher hrefMatcher = HREF_ATTRIBUTE_PATTERN.matcher(attributes);
            if (hrefMatcher.find() && isPublishLink(hrefMatcher.group(1)) && !attributes.contains("class=")) {
                replacement = "<a class=\"" + PUBLISH_BUTTON_CLASSES + "\"" + attributes + ">";
            }
            m.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    /**
     * Whether the given value is a link to the publish form, i.e. the app-internal
     * {@code /publish} path, with or without query parameters. Only the path is
     * checked, so the sanitizer's escaping inside the parameters (it writes "=" as
     * "&#61;") makes no difference.
     *
     * @param value the value to check, or null
     * @return true if the value is a publish link
     */
    public static boolean isPublishLink(String value) {
        if (value == null) return false;
        return value.split("[?#]", 2)[0].equals(PublishPage.MOUNT_PATH);
    }

    /**
     * The content for a publish link that comes as a plain cell value: a button
     * carrying the label from the sibling label column where there is one, and a
     * generic label otherwise.
     *
     * @param url   the publish link
     * @param label the label from the sibling label column, or null
     * @return the HTML for the button
     */
    protected String publishButtonHtml(String url, String label) {
        String text = (label == null || label.isBlank() || label.equals(url)) ? "publish…" : label;
        String inner = Utils.looksLikeHtml(text) ? text : Strings.escapeMarkup(text).toString();
        return cellHtml("<a href=\"" + Strings.escapeMarkup(url) + "\">" + inner + "</a>");
    }

    /**
     * The text of a link to a template from a {@code template_iri} column: the label from
     * the sibling label column where there is one, else the template's own label if it is
     * known here already (nothing is fetched for it), else null, for the caller to fall back
     * on the IRI.
     *
     * @param templateId the template IRI from the cell
     * @param label      the label from the sibling label column, or null
     * @return the label to show, or null if none is known
     */
    protected static String templateLinkLabel(String templateId, String label) {
        if (label != null && !label.isBlank() && !label.equals(templateId)) return label;
        return TemplateData.get().getKnownTemplateLabel(templateId);
    }

    /**
     * Whether all result rows fit on the first page, so no pagination is needed
     * and the filter textfield can be hidden. Also true when the page size is
     * unlimited ({@code < 1}).
     *
     * @return true if all entries fit on the first page
     */
    protected boolean fitsOnFirstPage() {
        int pageSize = viewDisplay.getPageSize();
        return pageSize < 1 || response.getData().size() <= pageSize;
    }

    /**
     * Whether the empty state should point the viewer to the view-level actions:
     * the underlying response (not just a filtered view of it) has no rows, and
     * there is at least one action the viewer is entitled to.
     *
     * @return true if the empty-state call-to-action buttons should show
     */
    protected boolean hasEmptyStateActions() {
        return response.getData().isEmpty() && !menuActions.isEmpty();
    }

    /**
     * Whether this view has nothing at all to put on the page: no rows, and no action to
     * offer in their place. A view display marked {@link ViewDisplay#hiddenWhenEmpty()}
     * leaves the page in that case instead of printing the empty note.
     *
     * @return true if there is neither a row nor an action to show
     */
    public boolean hasNothingToShow() {
        return response != null && response.getData().isEmpty() && !hasEmptyStateActions();
    }

    /**
     * The note to print in place of the results. A view display may override it (see
     * {@link ViewDisplay#withEmptyMessage(String)}), but only for a genuinely empty
     * result: the same note also covers "the filter matched no row", where a message
     * written to speak for the whole page would be a lie.
     *
     * @return the note to show instead of results
     */
    protected String emptyNote() {
        String message = viewDisplay.getEmptyMessage();
        if (message != null && response != null && response.getData().isEmpty()) return message;
        return NOTHING_FOUND_NOTE;
    }

    /**
     * Populate the component with the query results.
     */
    protected abstract void populateComponent();

}
