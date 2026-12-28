package com.knowledgepixels.nanodash.component;

import com.knowledgepixels.nanodash.ApiCache;
import com.knowledgepixels.nanodash.GrlcQuery;
import com.knowledgepixels.nanodash.View;
import com.knowledgepixels.nanodash.ViewDisplay;
import com.knowledgepixels.nanodash.WicketApplication;
import de.agilecoders.wicket.webjars.request.resource.WebjarsJavaScriptResourceReference;
import org.apache.wicket.Component;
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
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

/**
 * What a network view puts on the page: the graph as JSON inside its container, the colour
 * legend when the query types its nodes, and the empty state when it finds nothing
 * (issue #792). Chiefly a check that the component and its markup still agree, which no
 * amount of compiling would tell us.
 */
class QueryResultNetworkTest {

    private static final QueryRef QUERY_REF = new QueryRef("RAAbCdEfGhIjKlMnOpQrStUvWxYz0123456789-_AbCdE/get-network");

    private WicketTester tester;
    private MockedStatic<GrlcQuery> grlcQueryMockedStatic;
    private MockedStatic<NanodashLink> nanodashLinkMockedStatic;

    @BeforeEach
    void setUp() {
        tester = new WicketTester(new WicketApplication());
        // The query definition and the page an IRI leads to are both looked up over the
        // network; neither is what these tests are about.
        GrlcQuery query = mock(GrlcQuery.class);
        when(query.getLabel()).thenReturn("Get network");
        grlcQueryMockedStatic = mockStatic(GrlcQuery.class);
        grlcQueryMockedStatic.when(() -> GrlcQuery.get(any(QueryRef.class))).thenReturn(query);
        nanodashLinkMockedStatic = mockStatic(NanodashLink.class, CALLS_REAL_METHODS);
        nanodashLinkMockedStatic.when(() -> NanodashLink.getPageUrl(anyString(), any()))
                .thenAnswer(inv -> "/explore?id=" + inv.getArgument(0, String.class));
    }

    @AfterEach
    void tearDown() {
        nanodashLinkMockedStatic.close();
        grlcQueryMockedStatic.close();
        tester.destroy();
    }

    private static ViewDisplay viewDisplay() {
        View view = mock(View.class);
        // The view's menu, which a network view always has for its download, links to the
        // view's source.
        Nanopub nanopub = mock(Nanopub.class);
        when(nanopub.getUri()).thenReturn(SimpleValueFactory.getInstance().createIRI("https://example.org/np/network-view-np"));
        when(view.getNanopub()).thenReturn(nanopub);
        ViewDisplay viewDisplay = mock(ViewDisplay.class);
        when(viewDisplay.getView()).thenReturn(view);
        when(viewDisplay.getTitle()).thenReturn("🕸 Test network");
        when(viewDisplay.getDisplayWidth()).thenReturn(12);
        return viewDisplay;
    }

    private static ApiResponse response(String[] header, String[]... rows) {
        ApiResponse response = new ApiResponse();
        response.setHeader(header);
        for (String[] row : rows) response.add(row);
        return response;
    }

    private String render(ApiResponse response) {
        tester.startComponentInPage(new QueryResultNetwork("comp", QUERY_REF, response, viewDisplay()));
        return tester.getLastResponseAsString();
    }

    @Test
    void graphIsEmbeddedAsJsonInTheContainer() {
        String html = render(response(
                new String[]{"source", "source_label", "target", "target_label"},
                new String[]{"https://example.org/a", "Ay", "https://example.org/b", "Bee"}));

        assertTrue(html.contains("network-view-content"), html);
        assertTrue(html.contains("application/json"), html);
        assertTrue(html.contains("\"nodes\""), html);
        assertTrue(html.contains("\"edges\""), html);
        assertTrue(html.contains("Ay"), html);
        assertTrue(html.contains("/explore?id\\u003dhttps://example.org/a")
                || html.contains("/explore?id=https://example.org/a"), html);
        assertTrue(html.contains("🕸 Test network"), html);
        assertFalse(html.contains("(nothing found)"), html);
    }

    @Test
    void typedNodesGetALegend() {
        String html = render(response(
                new String[]{"source", "source_type", "target", "target_type"},
                new String[]{"https://example.org/s", "https://w3id.org/kpxl/gen/terms/Space",
                        "https://example.org/a", "https://w3id.org/kpxl/gen/terms/IndividualAgent"}));

        assertTrue(html.contains("network-view-legend"), html);
        assertTrue(html.contains("network-view-swatch"), html);
        assertTrue(html.contains("Space"), html);
        assertTrue(html.contains("IndividualAgent"), html);
        // The IRI travels with the entry, for the status line to show on hover.
        assertTrue(html.contains("data-iri=\"https://w3id.org/kpxl/gen/terms/Space\""), html);
    }

    @Test
    void legendShowsTheTypeLabelTheQueryGives() {
        String html = render(response(
                new String[]{"source", "source_type", "source_type_label", "target"},
                new String[]{"https://example.org/s", "https://w3id.org/kpxl/gen/terms/Space", "space",
                        "https://example.org/a"}));

        assertTrue(html.contains(">space<"), html);
        assertTrue(html.contains("data-iri=\"https://w3id.org/kpxl/gen/terms/Space\""), html);
    }

    /**
     * The diagram can be taken away as an SVG file (issue #1000). The entry is all the
     * server contributes — the file is made in the browser, from the layout on screen — and
     * it is there even for a view shown without a display of its own, as on the full-screen
     * page, which would otherwise have no menu to put it in.
     */
    @Test
    void theDiagramCanBeDownloadedAsSvg() {
        String html = render(response(
                new String[]{"source", "target"},
                new String[]{"https://example.org/a", "https://example.org/b"}));

        assertTrue(html.contains("class=\"svg-download\""), html);
        assertTrue(html.contains("download as SVG"), html);
    }

    @Test
    void untypedNodesGetNoLegend() {
        String html = render(response(
                new String[]{"source", "target"},
                new String[]{"https://example.org/a", "https://example.org/b"}));

        assertFalse(html.contains("network-view-swatch"), html);
    }

    @Test
    void nothingFoundShowsTheEmptyStateAndNoCanvas() {
        String html = render(response(new String[]{"source", "target"}));

        assertTrue(html.contains("(nothing found)"), html);
        assertFalse(html.contains("network-view-content"), html);
        // No diagram, so nothing to download either.
        assertFalse(html.contains("svg-download"), html);
    }

    /**
     * The layout engine is referenced by a path inside its webjar, which nothing would
     * check at compile time: a wrong one serves a 404 and draws no network at all. The
     * reference resolves "current" to the version actually on the classpath, so this also
     * fails if the dependency is dropped or moved. Only the script is loaded; the library's
     * stylesheet is replaced by one rule in style.css.
     */
    @Test
    void theLayoutEngineIsOnTheClasspathWhereTheComponentLooksForIt() {
        for (String path : List.of("vis-network/current/dist/vis-network.min.js")) {
            String resolved = new WebjarsJavaScriptResourceReference(path).getName();
            assertFalse(resolved.contains("current"), "version not resolved: " + resolved);
            // The reference resolves to a servable path ("/webjars/..."); on the classpath
            // the webjar serves that from under META-INF/resources.
            assertNotNull(QueryResultNetwork.class.getClassLoader()
                            .getResource("META-INF/resources" + resolved),
                    "not on the classpath: " + resolved);
        }
    }

    /**
     * The layout engine is the largest request a page carrying a network view makes, and on
     * a cold cache the view that asks for it is not built until its query has returned —
     * which put the download after the waiting instead of inside it (issue #823). The
     * placeholder waiting in the view's place asks for it, so the page has the engine on its
     * way while the query runs.
     */
    @Test
    void theEngineIsAskedForWhileTheQueryIsStillRunning() {
        try (MockedStatic<ApiCache> apiCache = mockStatic(ApiCache.class)) {
            // Nothing cached and nothing stale: what goes on the page is the lazily loading
            // placeholder, and it is the one that has to ask for the scripts.
            Component waiting = QueryResultNetworkBuilder.create("comp", QUERY_REF, viewDisplay()).build();
            assertInstanceOf(ApiResultComponent.class, waiting);
            assertEquals(1, waiting.getBehaviors(QueryResultNetwork.Resources.class).size(),
                    "the placeholder does not ask for the layout engine");
            tester.startComponentInPage(waiting);
            String html = tester.getLastResponseAsString();
            assertTrue(html.contains("refresh-spinner"), html);
            assertFalse(html.contains("network-view-content"), html);

            // A view that is on the page already renders the scripts in its own head
            // contribution, so nothing is added for it here.
            apiCache.when(() -> ApiCache.retrieveResponseAsync(any(QueryRef.class))).thenReturn(response(
                    new String[]{"source", "target"},
                    new String[]{"https://example.org/a", "https://example.org/b"}));
            Component view = QueryResultNetworkBuilder.create("comp", QUERY_REF, viewDisplay()).build();
            assertInstanceOf(QueryResultNetwork.class, view);
            assertTrue(view.getBehaviors(QueryResultNetwork.Resources.class).isEmpty(), "asked for twice");
        }
    }

    /**
     * The counterpart of the escaping test in NetworkGraphTest, one level up: what reaches
     * the page must not be able to close the script block it sits in.
     */
    @Test
    void aLabelLookingLikeMarkupDoesNotCloseTheScriptBlock() {
        String html = render(response(
                new String[]{"source", "source_label", "target"},
                new String[]{"https://example.org/a", "</script><img src=x onerror=alert(1)>",
                        "https://example.org/b"}));

        // One script block opened for the graph data, one closing tag for it.
        int opened = countOccurrences(html, "<script type=\"application/json\"");
        assertTrue(opened == 1, "expected one data block, found " + opened);
        assertFalse(html.contains("onerror=alert(1)"), html);
    }

    private static int countOccurrences(String haystack, String needle) {
        int count = 0;
        for (int i = haystack.indexOf(needle); i >= 0; i = haystack.indexOf(needle, i + 1)) count++;
        return count;
    }

    @Test
    void truncatedResultSaysSo() {
        List<String[]> rows = new java.util.ArrayList<>();
        for (int i = 0; i <= com.knowledgepixels.nanodash.NetworkGraph.MAX_EDGES; i++) {
            rows.add(new String[]{"https://example.org/n" + i, "https://example.org/n" + (i + 1)});
        }
        String html = render(response(new String[]{"source", "target"}, rows.toArray(new String[0][])));

        assertTrue(html.contains("only the first"), html);
    }

}
