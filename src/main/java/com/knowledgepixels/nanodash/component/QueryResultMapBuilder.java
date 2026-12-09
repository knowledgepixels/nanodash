package com.knowledgepixels.nanodash.component;

import com.knowledgepixels.nanodash.ApiCache;
import com.knowledgepixels.nanodash.MagicQueryParams;
import com.knowledgepixels.nanodash.ViewDisplay;
import com.knowledgepixels.nanodash.domain.AbstractResourceWithProfile;
import org.apache.wicket.Component;
import org.apache.wicket.behavior.AttributeAppender;
import org.nanopub.extra.services.ApiResponse;
import org.nanopub.extra.services.QueryRef;

import java.io.Serializable;

/**
 * Builder class for creating QueryResultMap components.
 */
public class QueryResultMapBuilder implements Serializable {

    private String markupId;
    private ViewDisplay viewDisplay;
    private String contextId = null;
    private QueryRef queryRef;
    private String id = null;
    private AbstractResourceWithProfile pageResource = null;
    private String refRoot = null;

    private QueryResultMapBuilder(String markupId, QueryRef queryRef, ViewDisplay viewDisplay) {
        this.markupId = markupId;
        // Bind session-derived "magic" query parameters here on the request thread
        // (ApiCache fetches on background threads where the session is absent).
        this.queryRef = MagicQueryParams.augment(queryRef);
        this.viewDisplay = viewDisplay;
    }

    /**
     * Creates a new QueryResultMapBuilder instance.
     *
     * @param markupId    the markup ID for the component
     * @param queryRef    the query reference
     * @param viewDisplay the view display
     * @return a new QueryResultMapBuilder instance
     */
    public static QueryResultMapBuilder create(String markupId, QueryRef queryRef, ViewDisplay viewDisplay) {
        return new QueryResultMapBuilder(markupId, queryRef, viewDisplay);
    }

    /**
     * Sets the context ID for the QueryResultMap.
     *
     * @param contextId the context ID
     * @return the current QueryResultMapBuilder instance
     */
    public QueryResultMapBuilder contextId(String contextId) {
        this.contextId = contextId;
        return this;
    }

    /**
     * Sets the id of the resource this view is shown for.
     *
     * @param id the resource id
     * @return the current QueryResultMapBuilder instance
     */
    public QueryResultMapBuilder id(String id) {
        this.id = id;
        return this;
    }

    /**
     * Sets the resource whose page this view is shown on.
     *
     * @param pageResource the page's resource
     * @return the current QueryResultMapBuilder instance
     */
    public QueryResultMapBuilder pageResource(AbstractResourceWithProfile pageResource) {
        this.pageResource = pageResource;
        return this;
    }

    /**
     * Pins this view to a specific ref (root definition), so action visibility is gated
     * against that claimant's authority rather than the resource's representative ref.
     * Used on {@code ?root=}-pinned pages. Null leaves it on the representative ref.
     *
     * @param refRoot the ref's root nanopub, or null
     * @return the current QueryResultMapBuilder instance
     */
    public QueryResultMapBuilder refRoot(String refRoot) {
        this.refRoot = refRoot;
        return this;
    }

    /**
     * Builds the QueryResultMap component.
     *
     * @return the QueryResultMap component
     */
    public Component build() {
        ApiResponse response = ApiCache.retrieveResponseAsync(queryRef);
        Component comp = ApiResultComponent.create(markupId, queryRef, response, viewDisplay.getTitle(), this::buildMap, viewDisplay.isHideWhenEmpty());
        comp.add(new AttributeAppender("class", " col-" + viewDisplay.getDisplayWidth()));
        // The cold path, as for a network view: with nothing cached, what goes on the page
        // is a placeholder and the view follows in an Ajax response, so the map engine and
        // its stylesheets are asked for here and download while the query is still running.
        if (comp instanceof ApiResultComponent) comp.add(new QueryResultMap.Resources());
        return comp;
    }

    private QueryResultMap buildMap(String markupId, ApiResponse response) {
        QueryResultMap resultMap = new QueryResultMap(markupId, queryRef, response, viewDisplay);
        resultMap.setPageResource(pageResource);
        resultMap.setContextId(contextId);
        ViewActionMappings.addResultActions(resultMap, viewDisplay, queryRef, id, contextId, pageResource, refRoot);
        return resultMap;
    }

}
