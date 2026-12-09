package com.knowledgepixels.nanodash;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import org.nanopub.extra.services.ApiResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Turning the rows of a map view's query — one per thing and position — into the pins
 * its renderer draws (issue #971).
 */
class MapFeaturesTest {

    private static final UnaryOperator<String> PAGE_URL = iri -> "/explore?id=" + iri;
    private static final MapFeatures.Tiles TILES =
            new MapFeatures.Tiles("https://tiles.example.org/{z}/{x}/{y}.png", "&copy; <a href=\"https://example.org\">Example</a>");

    private static ApiResponse response(String[] header, String[]... rows) {
        ApiResponse response = new ApiResponse();
        response.setHeader(header);
        for (String[] row : rows) response.add(row);
        return response;
    }

    private static MapFeatures.Features build(ApiResponse response) {
        return MapFeatures.build(response, PAGE_URL, null, TILES);
    }

    private static JsonObject dataOf(MapFeatures.Features features) {
        return JsonParser.parseString(features.json()).getAsJsonObject();
    }

    private static JsonArray pins(MapFeatures.Features features) {
        return dataOf(features).getAsJsonArray("features");
    }

    private static JsonObject pin(MapFeatures.Features features, int index) {
        return pins(features).get(index).getAsJsonObject();
    }

    @Test
    void aRowBecomesAPin() {
        MapFeatures.Features features = build(response(
                new String[]{"feature", "feature_label", "feature_desc", "lat", "lon", "np"},
                new String[]{"https://example.org/s1", "Sample one", "Taken at the shore", "-63.84", "-57.88",
                        "https://w3id.org/np/RA123"}));

        assertEquals(1, features.count());
        assertFalse(features.isEmpty());
        assertFalse(features.truncated());
        assertEquals(0, features.skipped());
        JsonObject pin = pin(features, 0);
        assertEquals("https://example.org/s1", pin.get("id").getAsString());
        assertEquals("Sample one", pin.get("label").getAsString());
        assertEquals("Taken at the shore", pin.get("desc").getAsString());
        assertEquals(-63.84, pin.get("lat").getAsDouble());
        assertEquals(-57.88, pin.get("lon").getAsDouble());
        assertEquals("/explore?id=https://example.org/s1", pin.get("url").getAsString());
        assertEquals("/explore?id=https://w3id.org/np/RA123", pin.get("npUrl").getAsString());
    }

    @Test
    void anEmptyResultIsEmpty() {
        MapFeatures.Features features = build(response(new String[]{"feature", "lat", "lon"}));

        assertTrue(features.isEmpty());
        assertEquals(0, pins(features).size());
        assertTrue(features.legend().isEmpty());
    }

    // A row that cannot be placed is counted, so the view can say that something is missing
    // rather than show a map that looks complete.
    @Test
    void rowsWithoutAUsablePositionAreSkippedAndCounted() {
        MapFeatures.Features features = build(response(
                new String[]{"feature", "lat", "lon"},
                new String[]{"https://example.org/ok", "52.1", "4.3"},
                new String[]{"https://example.org/no-lat", "", "4.3"},
                new String[]{"https://example.org/no-lon", "52.1", null},
                new String[]{"https://example.org/words", "north", "4.3"},
                new String[]{"https://example.org/too-far-north", "90.5", "4.3"},
                new String[]{"https://example.org/too-far-east", "52.1", "180.1"},
                new String[]{"https://example.org/nan", "NaN", "4.3"},
                new String[]{"https://example.org/hex", "0x1p3", "4.3"},
                new String[]{"https://example.org/infinite", "Infinity", "4.3"},
                new String[]{"", "52.1", "4.3"}));

        assertEquals(1, features.count());
        assertEquals(9, features.skipped());
        assertEquals("https://example.org/ok", pin(features, 0).get("id").getAsString());
    }

    // The poles and the date line are places.
    @Test
    void theEdgesOfTheRangesAreAccepted() {
        MapFeatures.Features features = build(response(
                new String[]{"feature", "lat", "lon"},
                new String[]{"https://example.org/a", "90", "180"},
                new String[]{"https://example.org/b", "-90", "-180"},
                new String[]{"https://example.org/c", "+12.5", " .5 "},
                new String[]{"https://example.org/d", "0", "0"},
                // How an endpoint writes a double it has computed.
                new String[]{"https://example.org/e", "5.21E1", "-4.5e-1"}));

        assertEquals(5, features.count());
        assertEquals(52.1, pin(features, 4).get("lat").getAsDouble());
        assertEquals(-0.45, pin(features, 4).get("lon").getAsDouble());
        assertEquals(0, features.skipped());
        assertEquals(0.5, pin(features, 2).get("lon").getAsDouble());
    }

    @Test
    void theSameFeatureAtTheSamePlaceIsOnePin() {
        MapFeatures.Features features = build(response(
                new String[]{"feature", "lat", "lon", "np"},
                new String[]{"https://example.org/s1", "52.1", "4.3", "https://w3id.org/np/RA1"},
                new String[]{"https://example.org/s1", "52.1", "4.3", "https://w3id.org/np/RA2"}));

        assertEquals(1, features.count());
        // Not a row that could not be placed.
        assertEquals(0, features.skipped());
        assertEquals("/explore?id=https://w3id.org/np/RA1", pin(features, 0).get("npUrl").getAsString());
    }

    // A thing recorded in two places is in two places; and two things in one place are two.
    @Test
    void positionsAndFeaturesAreBothKeptApart() {
        MapFeatures.Features features = build(response(
                new String[]{"feature", "feature_label", "lat", "lon"},
                new String[]{"https://example.org/s1", "One", "52.1", "4.3"},
                new String[]{"https://example.org/s1", "", "10", "20"},
                new String[]{"https://example.org/s2", "Two", "52.1", "4.3"}));

        assertEquals(3, features.count());
        // The second pin of the first feature is named by the row that named it.
        assertEquals("One", pin(features, 1).get("label").getAsString());
    }

    @Test
    void anUnnamedFeatureFallsBackToWhatNanodashKnowsAndThenToItsShortName() {
        ApiResponse response = response(
                new String[]{"feature", "lat", "lon"},
                new String[]{"https://example.org/known", "1", "1"},
                new String[]{"https://example.org/things#unknown", "2", "2"});
        UnaryOperator<String> known = iri -> iri.endsWith("/known") ? "A known thing" : null;

        MapFeatures.Features features = MapFeatures.build(response, PAGE_URL, known, TILES);

        assertEquals("A known thing", pin(features, 0).get("label").getAsString());
        assertEquals("unknown", pin(features, 1).get("label").getAsString());
    }

    @Test
    void typesGetColoursAndALegend() {
        MapFeatures.Features features = build(response(
                new String[]{"feature", "lat", "lon", "feature_type", "feature_type_label"},
                new String[]{"https://example.org/a", "1", "1", "https://example.org/Sample", "sample"},
                new String[]{"https://example.org/b", "2", "2", "https://example.org/Strain", ""},
                new String[]{"https://example.org/c", "3", "3", "https://example.org/Sample", "specimen"},
                new String[]{"https://example.org/d", "4", "4", "", ""}));

        assertEquals(2, features.legend().size());
        assertEquals("https://example.org/Sample", features.legend().get(0).type());
        // The first row that names a type decides what it is called.
        assertEquals("sample", features.legend().get(0).label());
        assertEquals("Strain", features.legend().get(1).label());
        assertNotEquals(features.legend().get(0).color(), features.legend().get(1).color());

        assertEquals(features.legend().get(0).color(), pin(features, 0).get("color").getAsString());
        assertEquals(features.legend().get(0).color(), pin(features, 2).get("color").getAsString());
        assertEquals(features.legend().get(1).color(), pin(features, 1).get("color").getAsString());
        // An untyped pin is drawn, in a colour of no type's.
        String untyped = pin(features, 3).get("color").getAsString();
        assertNotEquals(features.legend().get(0).color(), untyped);
        assertNotEquals(features.legend().get(1).color(), untyped);
    }

    // A colour handed out twice would make the legend say two things at once. The types that
    // come after the colours have run out share the neutral one, and the legend says so.
    @Test
    void typesBeyondThePaletteShareOneNeutralEntry() {
        int colours = NetworkGraph.PALETTE.length;
        List<String[]> rows = new ArrayList<>();
        for (int i = 0; i < colours + 3; i++) {
            rows.add(new String[]{"https://example.org/f" + i, "10", String.valueOf(i), "https://example.org/T" + i});
        }
        // A type that got a colour keeps it, however late it comes back.
        rows.add(new String[]{"https://example.org/late", "11", "11", "https://example.org/T0"});
        MapFeatures.Features features = build(response(new String[]{"feature", "lat", "lon", "feature_type"},
                rows.toArray(new String[0][])));

        assertEquals(colours + 1, features.legend().size());
        MapFeatures.LegendEntry other = features.legend().get(colours);
        assertEquals(MapFeatures.OTHER_LABEL, other.label());
        assertEquals(null, other.type());
        assertEquals(colours, features.legend().stream().limit(colours).map(MapFeatures.LegendEntry::color).distinct().count());
        assertEquals(other.color(), pin(features, colours).get("color").getAsString());
        assertEquals(other.color(), pin(features, colours + 2).get("color").getAsString());
        assertEquals(features.legend().get(0).color(), pin(features, colours + 3).get("color").getAsString());
    }

    @Test
    void exactlyAsManyTypesAsColoursNeedNoOtherEntry() {
        int colours = NetworkGraph.PALETTE.length;
        List<String[]> rows = new ArrayList<>();
        for (int i = 0; i < colours; i++) {
            rows.add(new String[]{"https://example.org/f" + i, "10", String.valueOf(i), "https://example.org/T" + i});
        }
        MapFeatures.Features features = build(response(new String[]{"feature", "lat", "lon", "feature_type"},
                rows.toArray(new String[0][])));

        assertEquals(colours, features.legend().size());
    }

    @Test
    void aLargeResultIsCutShortAndSaysSo() {
        List<String[]> rows = new ArrayList<>();
        for (int i = 0; i <= MapFeatures.MAX_FEATURES; i++) {
            rows.add(new String[]{"https://example.org/f" + i, "10", String.valueOf(i / 100.0)});
        }
        MapFeatures.Features features = build(response(new String[]{"feature", "lat", "lon"},
                rows.toArray(new String[0][])));

        assertTrue(features.truncated());
        assertEquals(MapFeatures.MAX_FEATURES, features.count());
    }

    // Exactly the limit is not a truncation, and neither are repeats of pins already drawn.
    @Test
    void aResultAtTheLimitIsNotCalledTruncated() {
        List<String[]> rows = new ArrayList<>();
        for (int i = 0; i < MapFeatures.MAX_FEATURES; i++) {
            rows.add(new String[]{"https://example.org/f" + i, "10", String.valueOf(i / 100.0)});
        }
        rows.add(new String[]{"https://example.org/f0", "10", "0.0"});
        MapFeatures.Features features = build(response(new String[]{"feature", "lat", "lon"},
                rows.toArray(new String[0][])));

        assertFalse(features.truncated());
        assertEquals(MapFeatures.MAX_FEATURES, features.count());
    }

    @Test
    void theTilesTravelWithThePins() {
        MapFeatures.Features features = build(response(
                new String[]{"feature", "lat", "lon"},
                new String[]{"https://example.org/a", "1", "1"}));

        JsonObject tiles = dataOf(features).getAsJsonObject("tiles");
        assertEquals("https://tiles.example.org/{z}/{x}/{y}.png", tiles.get("url").getAsString());
        assertEquals("&copy; <a href=\"https://example.org\">Example</a>", tiles.get("attribution").getAsString());
    }

    @Test
    void noTilesMeansNoneAreNamed() {
        MapFeatures.Features features = MapFeatures.build(response(
                new String[]{"feature", "lat", "lon"},
                new String[]{"https://example.org/a", "1", "1"}), PAGE_URL, null, null);

        assertFalse(dataOf(features).has("tiles"));
    }

    // The JSON is embedded in a script block, so nothing in it may be able to close one —
    // neither a label from the network nor the operator's attribution markup.
    @Test
    void nothingInTheJsonCanCloseAScriptBlock() {
        MapFeatures.Features features = build(response(
                new String[]{"feature", "feature_label", "feature_desc", "lat", "lon"},
                new String[]{"https://example.org/a", "</script><img src=x onerror=alert(1)>",
                        "<!-- </script>", "1", "1"}));

        assertFalse(features.json().contains("<"), features.json());
        assertFalse(features.json().contains(">"), features.json());
        assertEquals("</script><img src=x onerror=alert(1)>", pin(features, 0).get("label").getAsString());
    }

    @Test
    void withoutAPageResolverPinsLeadNowhere() {
        MapFeatures.Features features = MapFeatures.build(response(
                new String[]{"feature", "lat", "lon", "np"},
                new String[]{"https://example.org/a", "1", "1", "https://w3id.org/np/RA1"}), null, null, null);

        assertFalse(pin(features, 0).has("url"));
        assertFalse(pin(features, 0).has("npUrl"));
    }

}
