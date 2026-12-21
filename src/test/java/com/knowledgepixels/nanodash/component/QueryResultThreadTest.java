package com.knowledgepixels.nanodash.component;

import com.knowledgepixels.nanodash.DiscussionThread;
import com.knowledgepixels.nanodash.GrlcQuery;
import com.knowledgepixels.nanodash.View;
import com.knowledgepixels.nanodash.ViewDisplay;
import com.knowledgepixels.nanodash.WicketApplication;
import com.knowledgepixels.nanodash.page.PublishPage;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.eclipse.rdf4j.model.impl.SimpleValueFactory;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.nanopub.Nanopub;
import org.nanopub.extra.services.ApiResponse;
import org.nanopub.extra.services.ApiResponseEntry;
import org.nanopub.extra.services.QueryRef;

import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

/**
 * What a thread view shows when nobody has said anything yet: the actions that start a
 * thread as buttons where the threads would be, as a table or list view shows its
 * view-level actions, and the plain note only when there is no such action to offer.
 */
class QueryResultThreadTest {

    private static final QueryRef QUERY_REF = new QueryRef("RAAbCdEfGhIjKlMnOpQrStUvWxYz0123456789-_AbCdE/get-threads");

    private WicketTester tester;
    private MockedStatic<GrlcQuery> grlcQueryMockedStatic;

    @BeforeEach
    void setUp() {
        tester = new WicketTester(new WicketApplication());
        tester.getSession().setLocale(Locale.ENGLISH);
        // The component takes its fallback title from the query, which would need the
        // network; that is not what these tests are about.
        GrlcQuery query = mock(GrlcQuery.class);
        when(query.getLabel()).thenReturn("Get threads");
        grlcQueryMockedStatic = mockStatic(GrlcQuery.class);
        grlcQueryMockedStatic.when(() -> GrlcQuery.get(any(QueryRef.class))).thenReturn(query);
    }

    @AfterEach
    void tearDown() {
        grlcQueryMockedStatic.close();
        tester.destroy();
    }

    @Test
    void anEmptyViewOffersItsStartActionsAsButtons() {
        String html = render(response(), "➕ start a discussion...");

        assertTrue(html.contains("Nothing here yet:"), html);
        assertTrue(html.contains("➕ start a discussion..."), html);
        assertFalse(html.contains("(nothing found)"), html);
    }

    @Test
    void anEmptyViewWithoutActionsKeepsTheNote() {
        String html = render(response());

        assertTrue(html.contains("(nothing found)"), html);
        assertFalse(html.contains("Nothing here yet:"), html);
    }

    @Test
    void aViewWithThreadsShowsNeitherTheNoteNorTheStartButtons() {
        ApiResponseEntry root = new ApiResponseEntry();
        root.add(DiscussionThread.COL_RESPONSE, "http://example.org/statement");
        root.add(DiscussionThread.COL_RESPONDS_TO, "");
        root.add(DiscussionThread.COL_RELATION, "");
        root.add(DiscussionThread.COL_LABEL, "A first comment");

        String html = render(response(root), "➕ start a discussion...");

        assertTrue(html.contains("A first comment"), html);
        assertFalse(html.contains("(nothing found)"), html);
        assertFalse(html.contains("Nothing here yet:"), html);
    }

    private String render(ApiResponse response, String... actionLabels) {
        QueryResultThread thread = new QueryResultThread("comp", QUERY_REF, response, viewDisplay(), null);
        for (String label : actionLabels) {
            thread.addButton(label, PublishPage.class, new PageParameters());
        }
        thread.populateComponent();
        tester.startComponentInPage(thread);
        return tester.getLastResponseAsString();
    }

    private static ViewDisplay viewDisplay() {
        View view = mock(View.class, withSettings().serializable());
        when(view.getId()).thenReturn("http://example.org/np/discussion-view");
        when(view.getQueryField()).thenReturn("resource");
        when(view.getViewEntryActionList()).thenReturn(List.of());
        // The view's menu, where the same actions stay listed, links to the view's source.
        Nanopub nanopub = mock(Nanopub.class, withSettings().serializable());
        when(nanopub.getUri()).thenReturn(SimpleValueFactory.getInstance().createIRI("http://example.org/np/discussion-view-np"));
        when(view.getNanopub()).thenReturn(nanopub);
        ViewDisplay viewDisplay = mock(ViewDisplay.class, withSettings().serializable());
        when(viewDisplay.getView()).thenReturn(view);
        when(viewDisplay.getTitle()).thenReturn("🧵 Discussions");
        when(viewDisplay.getDisplayWidth()).thenReturn(12);
        return viewDisplay;
    }

    private static ApiResponse response(ApiResponseEntry... rows) {
        ApiResponse response = new ApiResponse();
        response.setHeader(new String[]{DiscussionThread.COL_RESPONSE, DiscussionThread.COL_RESPONDS_TO,
                DiscussionThread.COL_RELATION, DiscussionThread.COL_LABEL, DiscussionThread.COL_DATE});
        for (ApiResponseEntry row : rows) response.add(row);
        return response;
    }

}
