package com.knowledgepixels.nanodash.component;

import com.knowledgepixels.nanodash.MapFeatures;
import com.knowledgepixels.nanodash.NanodashPreferences;
import com.knowledgepixels.nanodash.QueryResult;
import com.knowledgepixels.nanodash.ViewDisplay;
import com.knowledgepixels.nanodash.WicketApplication;
import de.agilecoders.wicket.webjars.request.resource.WebjarsCssResourceReference;
import de.agilecoders.wicket.webjars.request.resource.WebjarsJavaScriptResourceReference;
import org.apache.wicket.AttributeModifier;
import org.apache.wicket.Component;
import org.apache.wicket.behavior.AttributeAppender;
import org.apache.wicket.behavior.Behavior;
import org.apache.wicket.markup.head.CssHeaderItem;
import org.apache.wicket.markup.head.IHeaderResponse;
import org.apache.wicket.markup.head.JavaScriptHeaderItem;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.model.LoadableDetachableModel;
import org.apache.wicket.request.resource.JavaScriptResourceReference;
import org.nanopub.extra.services.ApiResponse;
import org.nanopub.extra.services.QueryRef;

import java.util.List;

/**
 * Component for displaying query results as pins on a geographical map (gen:MapView,
 * issue #971). The query returns one row per thing to show — {@code feature} its IRI,
 * with the usual {@code _label} companion, {@code lat} and {@code lon} its position in
 * decimal degrees, an optional {@code feature_desc}, optional {@code feature_type}
 * columns grouping the pins by colour, and an optional {@code np} naming the source
 * nanopublication — and {@link MapFeatures} turns those rows into the list of pins the
 * browser draws.
 *
 * <p>The pins travel to the page as JSON in a script block rather than as markup, for
 * the reasons a network's graph does: every name stays data, so nothing query-derived
 * is ever parsed as markup.
 *
 * <p>The map itself is drawn by Leaflet on tiles the visitor's browser loads from the
 * tile server the instance is configured with ({@link NanodashPreferences#getMapTileUrl()}).
 * That is the one request a Nanodash page makes to a third party on a reader's behalf,
 * which is why it can be pointed elsewhere or switched off.
 *
 * <p>Per-row entry actions are not offered here, as they are not for a network; the
 * view's result-level actions work as for any other view type.
 */
public class QueryResultMap extends QueryResult {

    // Loaded with the component, not with every page: a page without a map pays for none
    // of it. Leaflet's stylesheet is needed as it is — it is what positions the tiles —
    // and at 14 KB is not worth replacing. Of the clustering plugin's two stylesheets only
    // the one with the animations is loaded; the other one colours the cluster bubbles
    // green, yellow and orange by size, which would read as a third legend next to the
    // pins' own colours, so the bubbles are styled in style.css instead.
    private static final WebjarsCssResourceReference LEAFLET_CSS =
            new WebjarsCssResourceReference("leaflet/current/dist/leaflet.css");
    private static final WebjarsCssResourceReference CLUSTER_CSS =
            new WebjarsCssResourceReference("leaflet.markercluster/current/dist/MarkerCluster.css");
    private static final WebjarsJavaScriptResourceReference LEAFLET_JS =
            new WebjarsJavaScriptResourceReference("leaflet/current/dist/leaflet.js");
    private static final WebjarsJavaScriptResourceReference CLUSTER_JS =
            new WebjarsJavaScriptResourceReference("leaflet.markercluster/current/dist/leaflet.markercluster.js");
    private static final JavaScriptResourceReference MAP_JS =
            new JavaScriptResourceReference(WicketApplication.class, "script/map.js");

    private final LoadableDetachableModel<MapFeatures.Features> featuresModel;

    /**
     * Constructor for QueryResultMap.
     *
     * @param markupId    the markup ID
     * @param queryRef    the query reference
     * @param response    the API response
     * @param viewDisplay the view display
     */
    QueryResultMap(String markupId, QueryRef queryRef, ApiResponse response, ViewDisplay viewDisplay) {
        super(markupId, queryRef, response, viewDisplay);

        String label = grlcQuery.getLabel();
        if (viewDisplay.getTitle() != null) {
            label = viewDisplay.getTitle();
        }
        add(new Label("label", label).setVisible(label != null && !label.isEmpty()));
        setOutputMarkupId(true);

        // Built when the page renders, not here: the page a pin leads to depends on the
        // navigation context, which is only known once this component is on a page.
        featuresModel = new LoadableDetachableModel<>() {
            @Override
            protected MapFeatures.Features load() {
                return MapFeatures.build(QueryResultMap.this.response,
                        QueryResultMap.this::featureUrl, NanodashLink::getKnownLabel, tiles());
            }
        };

        populateComponent();
    }

    @Override
    protected void populateComponent() {
        // Nothing to show means no map either, rather than an empty one of the world.
        WebMarkupContainer container = new WebMarkupContainer("map-container") {
            @Override
            protected void onConfigure() {
                super.onConfigure();
                setVisible(!featuresModel.getObject().isEmpty());
            }
        };
        container.setOutputMarkupId(true);
        container.add(new AttributeAppender("class", " map-view-content"));
        // The pins as data, read by script/map.js from inside the container. Not escaped
        // as markup, because Gson has already escaped it as JSON — which is what keeps a
        // label carrying "</script>" from closing this block.
        container.add(new Label("map-data", new LoadableDetachableModel<String>() {
            @Override
            protected String load() {
                return featuresModel.getObject().json();
            }
        }).setEscapeModelStrings(false));
        add(container);

        add(new Label("no-records", emptyNote()) {
            @Override
            protected void onConfigure() {
                super.onConfigure();
                setVisible(featuresModel.getObject().isEmpty());
            }
        });

        // The colours only mean something if the reader is told what they stand for.
        WebMarkupContainer legendRow = new WebMarkupContainer("legend-row") {
            @Override
            protected void onConfigure() {
                super.onConfigure();
                setVisible(!featuresModel.getObject().legend().isEmpty());
            }
        };
        legendRow.add(new ListView<MapFeatures.LegendEntry>("legend", new LoadableDetachableModel<List<MapFeatures.LegendEntry>>() {
            @Override
            protected List<MapFeatures.LegendEntry> load() {
                return featuresModel.getObject().legend();
            }
        }) {
            @Override
            protected void populateItem(ListItem<MapFeatures.LegendEntry> item) {
                MapFeatures.LegendEntry entry = item.getModelObject();
                WebMarkupContainer legendEntry = new WebMarkupContainer("entry");
                // A map has no status line to name the type in, so its IRI is what the
                // browser shows for the entry on hover.
                if (entry.type() != null) legendEntry.add(AttributeModifier.replace("title", entry.type()));
                WebMarkupContainer swatch = new WebMarkupContainer("swatch");
                swatch.add(new AttributeAppender("style", "background-color: " + entry.color()));
                legendEntry.add(swatch);
                legendEntry.add(new Label("type", entry.label()));
                item.add(legendEntry);
            }
        });
        add(legendRow);

        add(new Label("truncation-note", "(only the first " + MapFeatures.MAX_FEATURES + " places are shown)") {
            @Override
            protected void onConfigure() {
                super.onConfigure();
                setVisible(featuresModel.getObject().truncated());
            }
        });

        // A row that could not be placed is said to be missing, so that a map showing
        // fewer things than the result has rows does not look like it shows them all.
        add(new Label("skipped-note", new LoadableDetachableModel<String>() {
            @Override
            protected String load() {
                int skipped = featuresModel.getObject().skipped();
                return "(" + skipped + (skipped == 1 ? " entry" : " entries")
                        + " without a usable position " + (skipped == 1 ? "is" : "are") + " not shown)";
            }
        }) {
            @Override
            protected void onConfigure() {
                super.onConfigure();
                // Only next to a map: with nothing to show at all, "nothing found" says it.
                MapFeatures.Features features = featuresModel.getObject();
                setVisible(features.skipped() > 0 && !features.isEmpty());
            }
        });
    }

    /**
     * The page a pin's box links to: the IRI's own page under this view's navigation
     * context, so the destination's back-link leads back here.
     */
    private String featureUrl(String iri) {
        String url = NanodashLink.getPageUrl(iri, renderContextId());
        // Only an app-internal link takes the navigation parameters; an external resource
        // is linked as itself.
        return url.startsWith("/") ? url + linkNavParams(url) : url;
    }

    // The background the instance draws its maps on, or null where it is switched off.
    private static MapFeatures.Tiles tiles() {
        NanodashPreferences prefs = NanodashPreferences.get();
        String url = prefs.getMapTileUrl();
        return url == null ? null : new MapFeatures.Tiles(url, prefs.getMapTileAttribution());
    }

    @Override
    public void renderHead(IHeaderResponse response) {
        super.renderHead(response);
        renderResources(response);
    }

    private static void renderResources(IHeaderResponse response) {
        response.render(CssHeaderItem.forReference(LEAFLET_CSS));
        response.render(CssHeaderItem.forReference(CLUSTER_CSS));
        // In this order: the plugin extends the engine, and the drawing script uses both.
        response.render(JavaScriptHeaderItem.forReference(LEAFLET_JS));
        response.render(JavaScriptHeaderItem.forReference(CLUSTER_JS));
        response.render(JavaScriptHeaderItem.forReference(MAP_JS));
    }

    /**
     * Asks for the map view's scripts and stylesheets from a component that is not the
     * view itself: the placeholder that waits in the view's place while its query runs,
     * so that the two overlap, as {@link QueryResultNetwork.Resources} does for a network.
     */
    static class Resources extends Behavior {

        @Override
        public void renderHead(Component component, IHeaderResponse response) {
            super.renderHead(component, response);
            renderResources(response);
        }

    }

    @Override
    protected void onDetach() {
        featuresModel.detach();
        super.onDetach();
    }

}
