package com.knowledgepixels.nanodash.component;

import com.knowledgepixels.nanodash.GrlcQuery;
import com.knowledgepixels.nanodash.View;
import com.knowledgepixels.nanodash.ViewDisplay;
import com.knowledgepixels.nanodash.WicketApplication;
import org.apache.wicket.util.tester.WicketTester;
import org.eclipse.rdf4j.model.impl.SimpleValueFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.nanopub.Nanopub;
import org.nanopub.extra.services.ApiResponse;
import org.nanopub.extra.services.QueryRef;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

/**
 * What an SVG view puts on the page beside its figures: each one's own way of being taken
 * away as an SVG file (issue #1000). The file itself is made in the browser, from the
 * figure as it stands on the page; the entry in the figure's menu is the server's part.
 */
class QueryResultSvgTest {

    private static final QueryRef QUERY_REF = new QueryRef("RAAbCdEfGhIjKlMnOpQrStUvWxYz0123456789-_AbCdE/get-figures");

    private static final String FIGURE = "<svg viewBox=\"0 0 10 10\"><circle cx=\"5\" cy=\"5\" r=\"4\"></circle></svg>";

    private WicketTester tester;
    private MockedStatic<GrlcQuery> grlcQueryMockedStatic;

    @BeforeEach
    void setUp() {
        tester = new WicketTester(new WicketApplication());
        // The query definition is looked up over the network, and is not what these tests
        // are about.
        GrlcQuery query = mock(GrlcQuery.class);
        when(query.getLabel()).thenReturn("Get figures");
        grlcQueryMockedStatic = mockStatic(GrlcQuery.class);
        grlcQueryMockedStatic.when(() -> GrlcQuery.get(any(QueryRef.class))).thenReturn(query);
    }

    @AfterEach
    void tearDown() {
        grlcQueryMockedStatic.close();
        tester.destroy();
    }

    private static ViewDisplay viewDisplay() {
        View view = mock(View.class);
        when(view.getViewEntryActionList()).thenReturn(List.of());
        // The view's menu, where a single figure's download goes, links to the view's source.
        Nanopub nanopub = mock(Nanopub.class);
        when(nanopub.getUri()).thenReturn(SimpleValueFactory.getInstance().createIRI("https://example.org/np/figures-view-np"));
        when(view.getNanopub()).thenReturn(nanopub);
        ViewDisplay viewDisplay = mock(ViewDisplay.class);
        when(viewDisplay.getView()).thenReturn(view);
        when(viewDisplay.getTitle()).thenReturn("Test figures");
        when(viewDisplay.getDisplayWidth()).thenReturn(12);
        return viewDisplay;
    }

    private String render(String[] header, String[]... rows) {
        ApiResponse response = new ApiResponse();
        response.setHeader(header);
        for (String[] row : rows) response.add(row);
        tester.startComponentInPage(new QueryResultSvg("comp", QUERY_REF, response, viewDisplay()));
        return tester.getLastResponseAsString();
    }

    private static int count(String html, String part) {
        return html.split(java.util.regex.Pattern.quote(part), -1).length - 1;
    }

    /**
     * A view that is one figure offers the download once, for the view as a whole: in the
     * view's menu, which it gets for this even where it has no display of its own, and not
     * a second time in a menu on the figure.
     */
    @Test
    void aSingleFigureIsDownloadedFromTheViewsMenu() {
        String html = render(new String[]{"svg"}, new String[]{FIGURE});

        assertTrue(html.contains("<circle"), html);
        assertEquals(1, count(html, "download as SVG"), html);
        assertTrue(html.contains("class=\"svg-download\""), html);
        // The view's menu is the one that also leads to the view's source.
        assertTrue(html.contains("show view source"), html);
    }

    /**
     * Several rows are several figures, and "the figure" of the view is then none of them:
     * each offers its own download, beside it.
     */
    @Test
    void everyOneOfSeveralFiguresGetsItsOwnDownload() {
        String html = render(new String[]{"title", "svg"},
                new String[]{"First", FIGURE}, new String[]{"Second", FIGURE});

        assertEquals(2, count(html, "download as SVG"), html);
        assertFalse(html.contains("show view source"), html);
    }

    @Test
    void aRowWithoutAFigureOffersNothingToDownload() {
        String html = render(new String[]{"title", "svg"}, new String[]{"Empty", ""});

        assertFalse(html.contains("svg-download"), html);
    }

}
