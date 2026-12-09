package com.knowledgepixels.nanodash.component;

import com.knowledgepixels.nanodash.ApiCache;
import com.knowledgepixels.nanodash.GrlcQuery;
import com.knowledgepixels.nanodash.MapFeatures;
import com.knowledgepixels.nanodash.View;
import com.knowledgepixels.nanodash.ViewDisplay;
import com.knowledgepixels.nanodash.WicketApplication;
import de.agilecoders.wicket.webjars.request.resource.WebjarsCssResourceReference;
import de.agilecoders.wicket.webjars.request.resource.WebjarsJavaScriptResourceReference;
import org.apache.wicket.Component;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.nanopub.extra.services.ApiResponse;
import org.nanopub.extra.services.QueryRef;
import uk.org.webcompere.systemstubs.environment.EnvironmentVariables;
import uk.org.webcompere.systemstubs.jupiter.SystemStub;
import uk.org.webcompere.systemstubs.jupiter.SystemStubsExtension;

import java.util.ArrayList;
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
 * What a map view puts on the page: the pins as JSON inside its container, the colour
 * legend when the query types its features, the notes about what is not shown, and the
 * empty state when there is nothing to place (issue #971). Chiefly a check that the
 * component and its markup still agree, which no amount of compiling would tell us.
 */
@ExtendWith(SystemStubsExtension.class)
class QueryResultMapTest {

    private static final QueryRef QUERY_REF = new QueryRef("RAAbCdEfGhIjKlMnOpQrStUvWxYz0123456789-_AbCdE/get-places");

    @SystemStub
    private final EnvironmentVariables envVars = new EnvironmentVariables();

    private WicketTester tester;
    private MockedStatic<GrlcQuery> grlcQueryMockedStatic;
    private MockedStatic<NanodashLink> nanodashLinkMockedStatic;

    @BeforeEach
    void setUp() {
        tester = new WicketTester(new WicketApplication());
        // The query definition and the page an IRI leads to are both looked up over the
        // network; neither is what these tests are about.
        GrlcQuery query = mock(GrlcQuery.class);
        when(query.getLabel()).thenReturn("Get places");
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
        ViewDisplay viewDisplay = mock(ViewDisplay.class);
        when(viewDisplay.getView()).thenReturn(view);
        when(viewDisplay.getTitle()).thenReturn("🗺 Test map");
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
        tester.startComponentInPage(new QueryResultMap("comp", QUERY_REF, response, viewDisplay()));
        return tester.getLastResponseAsString();
    }

    @Test
    void pinsAreEmbeddedAsJsonInTheContainer() {
        String html = render(response(
                new String[]{"feature", "feature_label", "lat", "lon"},
                new String[]{"https://example.org/a", "Ay", "52.1", "4.3"}));

        assertTrue(html.contains("map-view-content"), html);
        assertTrue(html.contains("application/json"), html);
        assertTrue(html.contains("\"features\""), html);
        assertTrue(html.contains("Ay"), html);
        assertTrue(html.contains("52.1"), html);
        assertTrue(html.contains("/explore?id\\u003dhttps://example.org/a")
                || html.contains("/explore?id=https://example.org/a"), html);
        assertTrue(html.contains("🗺 Test map"), html);
        assertFalse(html.contains("(nothing found)"), html);
        assertFalse(html.contains("not shown"), html);
    }

    @Test
    void theMapIsDrawnOnOpenStreetMapUnlessToldOtherwise() {
        String[] header = {"feature", "lat", "lon"};
        String[] row = {"https://example.org/a", "52.1", "4.3"};

        String html = render(response(header, row));
        assertTrue(html.contains("tile.openstreetmap.org"), html);
        assertTrue(html.contains("OpenStreetMap"), html);

        envVars.set("NANODASH_MAP_TILE_URL", "https://tiles.example.org/{z}/{x}/{y}.png");
        html = render(response(header, row));
        assertTrue(html.contains("tiles.example.org"), html);
        assertFalse(html.contains("openstreetmap"), html);

        envVars.set("NANODASH_MAP_TILE_URL", "none");
        html = render(response(header, row));
        assertFalse(html.contains("\"tiles\""), html);
        // The pins are still there to be drawn.
        assertTrue(html.contains("\"features\""), html);
    }

    @Test
    void typedFeaturesGetALegend() {
        String html = render(response(
                new String[]{"feature", "lat", "lon", "feature_type", "feature_type_label"},
                new String[]{"https://example.org/a", "1", "1", "https://example.org/Sample", "sample"},
                new String[]{"https://example.org/b", "2", "2", "https://example.org/Strain", ""}));

        assertTrue(html.contains("map-view-legend"), html);
        assertTrue(html.contains("map-view-swatch"), html);
        assertTrue(html.contains(">sample<"), html);
        assertTrue(html.contains(">Strain<"), html);
        assertTrue(html.contains("title=\"https://example.org/Sample\""), html);
    }

    @Test
    void untypedFeaturesGetNoLegend() {
        String html = render(response(
                new String[]{"feature", "lat", "lon"},
                new String[]{"https://example.org/a", "1", "1"}));

        assertFalse(html.contains("map-view-swatch"), html);
    }

    @Test
    void nothingFoundShowsTheEmptyStateAndNoMap() {
        String html = render(response(new String[]{"feature", "lat", "lon"}));

        assertTrue(html.contains("(nothing found)"), html);
        assertFalse(html.contains("map-view-content"), html);
    }

    @Test
    void rowsThatCannotBePlacedAreSaidToBeMissing() {
        String html = render(response(
                new String[]{"feature", "lat", "lon"},
                new String[]{"https://example.org/a", "1", "1"},
                new String[]{"https://example.org/b", "", ""},
                new String[]{"https://example.org/c", "north", "east"}));

        assertTrue(html.contains("(2 entries without a usable position are not shown)"), html);

        html = render(response(
                new String[]{"feature", "lat", "lon"},
                new String[]{"https://example.org/a", "1", "1"},
                new String[]{"https://example.org/b", "", ""}));

        assertTrue(html.contains("(1 entry without a usable position is not shown)"), html);
    }

    // With no pin at all there is no map for the note to stand next to.
    @Test
    void aResultWithNothingPlaceableIsSimplyEmpty() {
        String html = render(response(
                new String[]{"feature", "lat", "lon"},
                new String[]{"https://example.org/b", "", ""}));

        assertTrue(html.contains("(nothing found)"), html);
        assertFalse(html.contains("map-view-content"), html);
        assertFalse(html.contains("not shown"), html);
    }

    @Test
    void truncatedResultSaysSo() {
        List<String[]> rows = new ArrayList<>();
        for (int i = 0; i <= MapFeatures.MAX_FEATURES; i++) {
            rows.add(new String[]{"https://example.org/f" + i, "10", String.valueOf(i / 100.0)});
        }
        String html = render(response(new String[]{"feature", "lat", "lon"}, rows.toArray(new String[0][])));

        assertTrue(html.contains("only the first " + MapFeatures.MAX_FEATURES + " places"), html);
    }

    /**
     * What reaches the page must not be able to close the script block it sits in.
     */
    @Test
    void aLabelLookingLikeMarkupDoesNotCloseTheScriptBlock() {
        String html = render(response(
                new String[]{"feature", "feature_label", "lat", "lon"},
                new String[]{"https://example.org/a", "</script><img src=x onerror=alert(1)>", "1", "1"}));

        int opened = countOccurrences(html, "<script type=\"application/json\"");
        assertEquals(1, opened, "expected one data block");
        assertFalse(html.contains("onerror=alert(1)"), html);
    }

    private static int countOccurrences(String haystack, String needle) {
        int count = 0;
        for (int i = haystack.indexOf(needle); i >= 0; i = haystack.indexOf(needle, i + 1)) count++;
        return count;
    }

    /**
     * The map engine, its plugin and their stylesheets are referenced by paths inside their
     * webjars, which nothing would check at compile time: a wrong one serves a 404 and
     * draws no map at all. The references resolve "current" to the version actually on the
     * classpath, so this also fails if a dependency is dropped or moved.
     */
    @Test
    void theMapEngineIsOnTheClasspathWhereTheComponentLooksForIt() {
        for (String path : List.of("leaflet/current/dist/leaflet.js",
                "leaflet.markercluster/current/dist/leaflet.markercluster.js")) {
            assertOnClasspath(new WebjarsJavaScriptResourceReference(path).getName());
        }
        for (String path : List.of("leaflet/current/dist/leaflet.css",
                "leaflet.markercluster/current/dist/MarkerCluster.css")) {
            assertOnClasspath(new WebjarsCssResourceReference(path).getName());
        }
    }

    private static void assertOnClasspath(String resolved) {
        assertFalse(resolved.contains("current"), "version not resolved: " + resolved);
        assertNotNull(QueryResultMap.class.getClassLoader().getResource("META-INF/resources" + resolved),
                "not on the classpath: " + resolved);
    }

    /**
     * The scripts and stylesheets are asked for by the placeholder that waits in the view's
     * place, so they are on their way while the query runs, and not asked for again by a
     * view that renders them itself.
     */
    @Test
    void theEngineIsAskedForWhileTheQueryIsStillRunning() {
        try (MockedStatic<ApiCache> apiCache = mockStatic(ApiCache.class)) {
            Component waiting = QueryResultMapBuilder.create("comp", QUERY_REF, viewDisplay()).build();
            assertInstanceOf(ApiResultComponent.class, waiting);
            assertEquals(1, waiting.getBehaviors(QueryResultMap.Resources.class).size(),
                    "the placeholder does not ask for the map engine");
            tester.startComponentInPage(waiting);
            String html = tester.getLastResponseAsString();
            assertTrue(html.contains("refresh-spinner"), html);
            assertFalse(html.contains("map-view-content"), html);

            apiCache.when(() -> ApiCache.retrieveResponseAsync(any(QueryRef.class))).thenReturn(response(
                    new String[]{"feature", "lat", "lon"},
                    new String[]{"https://example.org/a", "1", "1"}));
            Component view = QueryResultMapBuilder.create("comp", QUERY_REF, viewDisplay()).build();
            assertInstanceOf(QueryResultMap.class, view);
            assertTrue(view.getBehaviors(QueryResultMap.Resources.class).isEmpty(), "asked for twice");
        }
    }

}
