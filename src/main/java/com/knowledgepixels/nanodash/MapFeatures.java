package com.knowledgepixels.nanodash;

import com.google.gson.Gson;
import org.nanopub.extra.services.ApiResponse;
import org.nanopub.extra.services.ApiResponseEntry;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;
import java.util.regex.Pattern;

/**
 * Turns a map view's query result into the pins its browser-side renderer puts on a map
 * (issue #971). The query returns one row per thing to show, with where it is; this is
 * where those rows become a list of features.
 *
 * <p>Kept free of Wicket so that the whole translation can be tested without a page, as
 * {@link NetworkGraph} is. What the class cannot know on its own — which page an IRI
 * leads to, and which tiles the instance draws its maps on — is handed in.
 *
 * <p>The result is serialized with Gson, whose HTML-safe escaping is what makes it safe
 * to embed in a {@code <script>} block. Nothing here produces markup: the renderer puts
 * every name and description on the page as text.
 */
public class MapFeatures {

    /**
     * The most pins a single map view draws. Each one is an element on the page, and a
     * result past this size is better aggregated in the query than rendered, so the view
     * says it was cut short.
     */
    public static final int MAX_FEATURES = 2000;

    /**
     * What the legend calls the types that got no colour of their own.
     */
    static final String OTHER_LABEL = "other";

    private static final Pattern DECIMAL = Pattern.compile("[+-]?(\\d+(\\.\\d*)?|\\.\\d+)([eE][+-]?\\d+)?");

    private MapFeatures() {
    }

    /**
     * The background a map is drawn on: where its tiles come from, and whom to credit.
     *
     * @param url         the tile URL template, with {@code {z}}, {@code {x}} and
     *                    {@code {y}} (and optionally {@code {s}}) placeholders
     * @param attribution the credit line the tile provider asks for, as HTML, or null
     */
    public record Tiles(String url, String attribution) {
    }

    /**
     * The pins of a map view: the JSON its renderer reads, plus what the view needs to
     * say about it.
     *
     * @param json      the features and the tile settings as JSON, ready to embed in a
     *                  script block
     * @param count     the number of pins drawn
     * @param skipped   the number of rows passed over for having no usable position
     * @param truncated whether the result was cut short at {@link #MAX_FEATURES}
     * @param legend    the feature types and their colours, in assignment order, closed by
     *                  an entry for all further types where there are more types than
     *                  colours; empty when the query declares no types
     */
    public record Features(String json, int count, int skipped, boolean truncated,
                           List<LegendEntry> legend) {

        /**
         * Whether there is anything to draw.
         *
         * @return true if there are no pins
         */
        public boolean isEmpty() {
            return count == 0;
        }
    }

    /**
     * One entry of the colour legend shown under a map.
     *
     * @param type  the feature type's IRI, as the query reported it, or null for the entry
     *              standing for all the types that got no colour of their own
     * @param label what to call it: the query's {@code feature_type_label} where it gives
     *              one, and the short name of the IRI otherwise
     * @param color the colour its pins are drawn in
     */
    public record LegendEntry(String type, String label, String color) {
    }

    // The shapes below are serialized straight to JSON, so their field names are the
    // renderer's contract.
    private record Feature(String id, String label, String desc, String color, double lat,
                           double lon, String url, String npUrl) {
    }

    private record MapData(List<Feature> features, Tiles tiles) {
    }

    /**
     * Builds the pins of a map view's query result.
     *
     * @param response   the query result, one row per feature and position
     * @param pageUrl    the page an IRI leads to, or null for an IRI that leads nowhere
     * @param knownLabel a label Nanodash already knows for an IRI, consulted where the
     *                   query supplies none, or null to go straight to the short name
     * @param tiles      the background to draw the map on, or null for none
     * @return the built features
     */
    public static Features build(ApiResponse response, UnaryOperator<String> pageUrl,
                                 UnaryOperator<String> knownLabel, Tiles tiles) {
        List<Feature> features = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        Map<String, String> colorByType = new LinkedHashMap<>();
        Map<String, String> labelByType = new LinkedHashMap<>();
        // A feature reported in several rows — at several positions, or once per
        // nanopublication — is named by the first row that names it, as a network's
        // nodes are.
        Map<String, String> labelByFeature = new LinkedHashMap<>();
        int skipped = 0;
        boolean truncated = false;
        boolean overflow = false;

        for (ApiResponseEntry row : response.getData()) {
            String id = trimmed(row.get("feature"));
            Double lat = coordinate(row.get("lat"), 90);
            Double lon = coordinate(row.get("lon"), 180);
            // A pin needs something to stand for and somewhere to stand. A row lacking
            // either is counted rather than dropped in silence, so that a map with fewer
            // pins than the table next to it has rows can say why.
            if (id == null || lat == null || lon == null) {
                skipped++;
                continue;
            }
            // One pin per feature and position, however many rows report it.
            if (!seen.add(id + "\u0000" + lat + "\u0000" + lon)) continue;
            if (features.size() >= MAX_FEATURES) {
                truncated = true;
                break;
            }

            String label = trimmed(row.get("feature_label"));
            if (label != null) labelByFeature.putIfAbsent(id, label);
            String type = trimmed(row.get("feature_type"));
            String typeLabel = trimmed(row.get("feature_type_label"));
            // The first row that names a type decides what the legend calls it.
            if (type != null && typeLabel != null) labelByType.putIfAbsent(type, typeLabel);
            String color = NetworkGraph.UNTYPED_COLOR;
            if (type != null) {
                color = colorByType.get(type);
                if (color == null && colorByType.size() < NetworkGraph.PALETTE.length) {
                    // The same colours, in the same order, as a network view gives its
                    // node types: the two views of one result then agree.
                    color = NetworkGraph.PALETTE[colorByType.size()];
                    colorByType.put(type, color);
                }
                if (color == null) {
                    // More types than colours that can be told apart. Handing the colours
                    // out a second time would make the legend say two things at once, so
                    // the types that come too late share the neutral one, under one name.
                    color = NetworkGraph.UNTYPED_COLOR;
                    overflow = true;
                }
            }
            String npId = trimmed(row.get("np"));
            features.add(new Feature(id, label, trimmed(row.get("feature_desc")), color, lat, lon,
                    pageUrl == null ? null : pageUrl.apply(id),
                    npId == null || pageUrl == null ? null : pageUrl.apply(npId)));
        }

        List<Feature> named = new ArrayList<>(features.size());
        for (Feature f : features) {
            // A query that names its features decides what they are called. Where it does
            // not, the IRI may still be one Nanodash can name, and failing that its short
            // name is at least shorter than the IRI.
            String label = labelByFeature.get(f.id());
            if (label == null && knownLabel != null) label = trimmed(knownLabel.apply(f.id()));
            if (label == null) label = Utils.getShortNameFromURI(f.id());
            named.add(new Feature(f.id(), label, f.desc(), f.color(), f.lat(), f.lon(), f.url(), f.npUrl()));
        }

        List<LegendEntry> legend = new ArrayList<>(colorByType.size());
        colorByType.forEach((type, color) -> legend.add(new LegendEntry(type,
                labelByType.getOrDefault(type, Utils.getShortNameFromURI(type)), color)));
        if (overflow) legend.add(new LegendEntry(null, OTHER_LABEL, NetworkGraph.UNTYPED_COLOR));

        String json = new Gson().toJson(new MapData(named, tiles));
        return new Features(json, named.size(), skipped, truncated, legend);
    }

    // A latitude or longitude in decimal degrees, or null for a cell that is not one:
    // empty, not a number, or outside the range the axis has. Rejected rather than
    // clamped — a value of 200 is a mistake in the data, not a place.
    private static Double coordinate(String value, double limit) {
        String s = trimmed(value);
        // The lexical forms of xsd:decimal and xsd:double only — an exponent included, since
        // that is how a SPARQL endpoint writes a computed double. What Double.parseDouble
        // would also take — "NaN", hexadecimal floats, a trailing "f" — is not a position.
        if (s == null || !DECIMAL.matcher(s).matches()) return null;
        try {
            double d = Double.parseDouble(s);
            if (Double.isNaN(d) || d < -limit || d > limit) return null;
            return d;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static String trimmed(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

}
