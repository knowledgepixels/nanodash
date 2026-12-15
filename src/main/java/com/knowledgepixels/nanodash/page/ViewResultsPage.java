package com.knowledgepixels.nanodash.page;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.knowledgepixels.nanodash.MagicQueryParams;
import com.knowledgepixels.nanodash.View;
import com.knowledgepixels.nanodash.ViewDisplay;
import com.knowledgepixels.nanodash.component.QueryFormPanel;
import com.knowledgepixels.nanodash.component.QueryResultComponentFactory;
import com.knowledgepixels.nanodash.component.QueryResultTableBuilder;
import com.knowledgepixels.nanodash.component.QueryResultThreadBuilder;
import com.knowledgepixels.nanodash.component.TitleBar;
import com.knowledgepixels.nanodash.vocabulary.KPXL_TERMS;
import org.apache.wicket.Component;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.request.mapper.parameter.INamedParameters.NamedPair;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.util.string.Strings;
import org.nanopub.extra.services.QueryRef;
import org.nanopub.extra.services.QueryTemplate;

/**
 * Standalone page showing the full results of a view's query, rendered according to
 * the view's display type. This is where the form of a query-form view
 * ({@code gen:QueryFormView}) leads on submit; the form is repeated at the top with
 * the submitted values, so the search can be refined. Parameters: {@code view} (the
 * view id), {@code queryparam_<name>} for the query parameter values, and for a thread
 * view optionally {@link #THREAD_ROOT_PARAM}.
 */
public class ViewResultsPage extends NanodashPage {

    /**
     * The mount path for this page.
     */
    public static final String MOUNT_PATH = "/view-results";

    /**
     * For a thread view, the response to show the thread from, with what hangs below it,
     * rather than every thread the query answers with: where "continue this thread" leads.
     */
    public static final String THREAD_ROOT_PARAM = "thread-root";

    /**
     * {@inheritDoc}
     */
    @Override
    public String getMountPath() {
        return MOUNT_PATH;
    }

    /**
     * Constructor for the ViewResultsPage.
     *
     * @param parameters Page parameters containing the view id and the query parameter values.
     */
    public ViewResultsPage(final PageParameters parameters) {
        super(parameters);
        add(new Label("pagetitle", "View Results" + titleSuffix()));

        add(new TitleBar("titlebar", this));

        String viewId = parameters.get("view").toString();
        View view = (viewId == null ? null : View.get(viewId));
        if (view == null || view.getQuery() == null) {
            // Query-less (header) views have no full-screen results to show.
            add(new Label("queryform").setVisible(false));
            add(new Label("results", "<span class=\"negative\">View not found: " + Strings.escapeMarkup(String.valueOf(viewId)) + "</span>").setEscapeModelStrings(false));
            return;
        }

        Multimap<String, String> queryParams = ArrayListMultimap.create();
        for (NamedPair param : parameters.getAllNamed()) {
            if (!param.getKey().startsWith("queryparam_")) continue;
            queryParams.put(param.getKey().replaceFirst("queryparam_", ""), param.getValue());
        }

        boolean queryForm = view.hasQueryForm();
        if (queryForm) {
            // The parameters the page the search started from filled in itself (such as
            // the space whose terms are searched) stay fixed, as they were in the form on
            // that page; only the ones the user filled in are fields again.
            Multimap<String, String> fixedParams = QueryFormPanel.filledByResourcePage(queryParams, view.getQueryField());
            add(new QueryFormPanel("queryform", new ViewDisplay(view).withDisplayWidth(12), fixedParams, queryParams, null));
        } else {
            // A regular view shown full-screen needs no separate query part: its
            // parameters are fixed (carried in the URL by the full-screen link), so
            // the result panel below is shown alone, with its own title row.
            add(new Label("queryform").setVisible(false));
        }

        for (String p : view.getQuery().getPlaceholdersList()) {
            if (QueryTemplate.isOptionalPlaceholder(p)) continue;
            if (MagicQueryParams.isMagic(p)) continue;
            if (!queryParams.containsKey(QueryTemplate.getParamName(p))) {
                add(new Label("results", queryForm
                        ? "Fill in the form above to see the results."
                        : "Query parameters are missing for this view."));
                return;
            }
        }

        // With a query form above (which shows the view's icon+title), the results
        // render without their own title row. The navigation context (the resource the
        // search started from) doubles as the id, so view-level actions pre-fill their
        // target field with it, as they do on the resource's own page.
        ViewDisplay resultsDisplay = new ViewDisplay(view).withDisplayWidth(12);
        if (queryForm) resultsDisplay.withTitle("");
        QueryRef queryRef = new QueryRef(view.getQuery().getQueryId(), queryParams);
        String contextId = getContextId();
        String threadRoot = parameters.get(THREAD_ROOT_PARAM).toOptionalString();
        Component results;
        if (threadRoot != null && !threadRoot.isBlank() && KPXL_TERMS.THREAD_VIEW.equals(view.getViewType())) {
            results = QueryResultThreadBuilder.create("results", queryRef, resultsDisplay)
                    .id(contextId)
                    .contextId(contextId)
                    .focus(threadRoot)
                    .build();
        } else {
            results = QueryResultComponentFactory.build("results", queryRef, resultsDisplay, null, contextId, contextId, null);
        }
        if (results == null) {
            // No (or unrecognized) display type on the view: fall back to the plain result table.
            results = QueryResultTableBuilder.create("results", queryRef, resultsDisplay).plain(true).build();
        }
        add(results);
    }

    /**
     * {@inheritDoc}
     * <p>
     * One view's results on their own, shown in place on the page the view belongs to.
     */
    @Override
    protected boolean isIndexable() {
        return false;
    }
}
