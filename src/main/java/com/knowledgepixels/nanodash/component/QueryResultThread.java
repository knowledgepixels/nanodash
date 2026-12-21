package com.knowledgepixels.nanodash.component;

import org.apache.wicket.Component;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.link.AbstractLink;
import org.apache.wicket.markup.html.link.BookmarkablePageLink;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.markup.repeater.RepeatingView;
import org.apache.wicket.model.Model;
import org.apache.wicket.model.util.ListModel;
import org.nanopub.extra.services.ApiResponse;
import org.nanopub.extra.services.QueryRef;

import com.knowledgepixels.nanodash.DiscussionThread;
import com.knowledgepixels.nanodash.NavigationContext;
import com.knowledgepixels.nanodash.QueryResult;
import com.knowledgepixels.nanodash.View;
import com.knowledgepixels.nanodash.ViewDisplay;
import com.knowledgepixels.nanodash.page.NanodashPage;
import com.knowledgepixels.nanodash.page.ViewResultsPage;

public class QueryResultThread extends QueryResult {

    public static final int MAX_DEPTH = 3;

    public static final int DEFAULT_PAGE_SIZE = 5;

    private final DiscussionThread thread;

    private final String focusId;

    private final boolean focused;

    /**
     * @param markupId    the markup ID
     * @param queryRef    the query that was run
     * @param response    its answer
     * @param viewDisplay the view display
     * @param focusId     the response to show the thread from, with what hangs below it, or
     *                    null for every thread in the answer
     */
    QueryResultThread(String markupId, QueryRef queryRef, ApiResponse response, ViewDisplay viewDisplay,
            String focusId) {
        super(markupId, queryRef, response, viewDisplay);

        DiscussionThread whole = DiscussionThread.of(response);
        this.focusId = focusId;
        this.focused = focusId != null;
        this.thread = focused ? whole.focusOn(focusId) : whole;

        String label = grlcQuery.getLabel();
        if (viewDisplay.getTitle() != null) {
            label = viewDisplay.getTitle();
        }
        add(new Label("label", label).setVisible(label != null && !label.isEmpty()));
        setOutputMarkupId(true);

        Label stats = new Label("stats", thread.getResponseCount() + " contributions · "
                + thread.getPeopleCount() + (thread.getPeopleCount() == 1 ? " person" : " people"));
        stats.setVisible(!thread.isEmpty());
        add(stats);
    }

    /**
     * {@inheritDoc}
     *
     * <p>
     * Called by the builder rather than from the constructor: every card is
     * built here against the page context (the context id, the part, the pinned
     * ref), and those are set on this component after it is constructed.</p>
     */
    @Override
    public void populateComponent() {
        View view = viewDisplay.getView();
        int pageSize = DEFAULT_PAGE_SIZE;
        if (view != null && view.getPageSize() != null) {
            pageSize = view.getPageSize();
        }

        ThreadNodePanel.ThreadContext context = new ThreadNodePanel.ThreadContext(view, queryRef, contextId,
                partId, postPublishTab, refRoot,
                resourceWithProfile != null ? resourceWithProfile : pageResource,
                pageSize, MAX_DEPTH);

        RepeatingView roots = new RepeatingView("roots");
        for (DiscussionThread.Node root : thread.getRoots()) {
            roots.add(new ThreadNodePanel(roots.newChildId(), context, root, 0));
        }
        WebMarkupContainer threadContainer = new WebMarkupContainer("thread-container");
        threadContainer.setOutputMarkupId(true);
        threadContainer.add(upLink(context));
        threadContainer.add(roots);
        // With nothing said yet, the view-level actions (those that start a thread) are
        // promoted from the dropdown menu to visible buttons, as in a table or list view;
        // the note is left for an empty view that offers the viewer no such action.
        boolean emptyActionsShown = thread.isEmpty() && !focused && hasEmptyStateActions();
        threadContainer.add(new Label("no-records", emptyNote()).setVisible(thread.isEmpty() && !emptyActionsShown));
        WebMarkupContainer emptyActions = new WebMarkupContainer("empty-actions");
        emptyActions.setVisible(emptyActionsShown);
        emptyActions.add(new ListView<MenuAction>("actions", new ListModel<>(menuActions)) {
            @Override
            protected void populateItem(ListItem<MenuAction> item) {
                MenuAction action = item.getModelObject();
                AbstractLink link = new BookmarkablePageLink<NanodashPage>("link", action.pageClass(), action.params());
                link.setBody(Model.of(action.label()));
                item.add(link);
            }
        });
        threadContainer.add(emptyActions);
        addOrReplace(threadContainer);
    }

    /**
     * {@inheritDoc}
     *
     * <p>
     * A thread shown from a response further down stays so: the generic rebuild would show
     * every thread in the answer again.</p>
     */
    @Override
    public Component rebuild(String markupId) {
        if (!focused) {
            return super.rebuild(markupId);
        }
        String id = partId != null ? partId : contextId;
        Component rebuilt = QueryResultThreadBuilder.create(markupId, queryRef, viewDisplay)
                .resourceWithProfile(resourceWithProfile)
                .pageResource(resourceWithProfile)
                .id(id)
                .contextId(contextId)
                .refRoot(refRoot)
                .focus(focusId)
                .build();
        rebuilt.setOutputMarkupId(true);
        return rebuilt;
    }

    /**
     * Where a thread shown from a response further down leads back up: to the response as
     * many levels up as a thread view shows, so that the response one came from is at the
     * bottom of what is shown there, as it was before "continue this thread".
     */
    private Component upLink(ThreadNodePanel.ThreadContext context) {
        DiscussionThread.Node focus = focused && !thread.isEmpty() ? thread.getRoots().get(0) : null;
        DiscussionThread.Node up = focus == null ? null : focus.getParent();
        if (up == null || context.getViewId() == null) {
            return new WebMarkupContainer("up-thread").setVisible(false);
        }
        for (int i = 1; i < MAX_DEPTH - 1 && up.getParent() != null; i++) {
            up = up.getParent();
        }
        BookmarkablePageLink<Void> link = new BookmarkablePageLink<>("up-thread", ViewResultsPage.class,
                ThreadNodePanel.threadPageParams(context.getViewId(), queryRef, up.getId()));
        link.add(NavigationContext.pageContextFallback());
        return link;
    }

    /**
     * The thread this view is showing.
     *
     * @return the thread, never null
     */
    public DiscussionThread getThread() {
        return thread;
    }

}
