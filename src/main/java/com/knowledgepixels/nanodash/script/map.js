/* Drawing for map views (issue #971). The server has already turned the view's query
   result into a list of pins; everything here is about getting them onto a map. */

/* The maps drawn so far, so that the ones whose view has since been replaced can be shut
   down: Leaflet listens on the window and the document, which would otherwise pile up one
   dead listener per view refresh. Kept if it is already there, because this script is
   asked for both by a view and by the placeholder that waits in its place. */
var mapInstances = mapInstances || [];

/* How far in a map opens at most. A result with a single pin, or several on one spot,
   has no extent to fit the view to, and street level says nothing about where on Earth
   that spot is. */
var MAP_FIT_MAX_ZOOM = 9;

/* How far in a reader can go: as far as the common tile servers have tiles for. */
var MAP_MAX_ZOOM = 19;

/* How long a box that never got drawn keeps claiming to be loading. */
var MAP_ENGINE_WAIT_MS = 15000;

/* A link is followed only where it is one this page could have made: a path on this site
   or a web address. Everything else — and what an IRI out of published data may look like
   is not for this script to guess — is shown as text. */
function mapSafeUrl(url) {
  return typeof url === "string" && /^(\/(?!\/)|https?:\/\/)/i.test(url) ? url : null;
}

/* The box a pin opens, built as elements with their text set as text: a string handed to
   Leaflet is written into the popup with innerHTML, so a label coming from published
   nanopublication data would be parsed as markup there. */
function mapPopup(feature) {
  var el = document.createElement("div");
  el.className = "map-view-popup";

  var title = document.createElement("div");
  title.className = "map-view-popup-title";
  var url = mapSafeUrl(feature.url);
  if (url) {
    var link = document.createElement("a");
    link.href = url;
    link.textContent = feature.label;
    title.appendChild(link);
  } else {
    title.textContent = feature.label;
  }
  el.appendChild(title);

  if (feature.desc) {
    var desc = document.createElement("div");
    desc.className = "map-view-popup-desc";
    desc.textContent = feature.desc;
    el.appendChild(desc);
  }

  /* Who says it is there: the nanopublication the position was read from. */
  var npUrl = mapSafeUrl(feature.npUrl);
  if (npUrl) {
    var source = document.createElement("div");
    source.className = "map-view-popup-source";
    var npLink = document.createElement("a");
    npLink.href = npUrl;
    npLink.textContent = "source nanopublication";
    source.appendChild(npLink);
    el.appendChild(source);
  }
  return el;
}

/* A pin is a dot in its type's colour, drawn by the stylesheet rather than as Leaflet's
   marker image — which the library locates by guessing at its own stylesheet's address,
   and gets wrong wherever that address is not a plain file path. One icon per colour,
   shared by its pins. The colour comes from the server's palette; it is checked all the
   same, because it ends up inside a string of markup. */
function mapIcon(icons, color) {
  if (!/^#[0-9a-f]{6}$/i.test(color || "")) color = "#8c8c8c";
  if (!icons[color]) {
    icons[color] = L.divIcon({
      className: "map-view-pin-icon",
      html: '<span class="map-view-pin" style="background-color: ' + color + '"></span>',
      iconSize: [16, 16],
      iconAnchor: [8, 8],
      popupAnchor: [0, -8]
    });
  }
  return icons[color];
}

/* Pins too close to tell apart are gathered into one bubble saying how many they are.
   Deliberately in one neutral colour: the plugin's own green-to-orange scale would read
   as a second legend next to the one for the pins. */
function mapClusterIcon(cluster) {
  var count = cluster.getChildCount();
  var size = count < 10 ? 28 : (count < 100 ? 34 : 40);
  return L.divIcon({
    className: "map-view-cluster",
    html: "<span>" + count + "</span>",
    iconSize: [size, size]
  });
}

/* Shuts down the maps whose container has left the page. */
function pruneMaps() {
  mapInstances = mapInstances.filter(function (entry) {
    if (entry.el.isConnected) return true;
    try {
      if (entry.observer) entry.observer.disconnect();
      entry.map.remove();
    } catch (e) {
      /* A half-torn-down instance is not worth a page error. */
    }
    return false;
  });
}

/* One container. A failure is left in the console rather than taking the rest of the
   page's views down with it. */
function initMap(container) {
  if (typeof L === "undefined" || !L.map) return;
  var dataEl = container.querySelector("script.map-view-data");
  if (!dataEl) return;
  var data;
  try {
    data = JSON.parse(dataEl.textContent);
  } catch (e) {
    console.error("map view: could not read its features", e);
    return;
  }
  if (!data || !data.features || !data.features.length) return;

  /* Claimed before anything is drawn, so a second pass leaves this container alone. */
  container.setAttribute("data-map-ready", "1");
  try {
    drawMap(container, data);
  } catch (e) {
    console.error("map view: could not draw", e);
  }
  var spinner = container.querySelector(".refresh-spinner");
  if (spinner && spinner.parentNode) spinner.parentNode.removeChild(spinner);
}

function drawMap(container, data) {
  var map = L.map(container, {
    /* A map that zooms under a wheel that was only scrolling the page past it is a trap;
       the wheel is the map's once the reader has clicked into it, see below. */
    scrollWheelZoom: false,
    worldCopyJump: true,
    minZoom: 1,
    /* Whole zoom levels only, which is the library's default and deliberately left alone:
       between two levels the tiles are scaled to a fraction of a pixel, and the browser
       draws their edges as a grid of thin white lines. The price is that a result spread
       over continents opens a whole step further out than it strictly needs. */
    /* Set here and not left to the tiles, because a map without tiles has none to ask,
       and the clustering needs to know where zooming ends. */
    maxZoom: MAP_MAX_ZOOM
  });
  /* The library's credit, without the emblem its default prefix carries. */
  map.attributionControl.setPrefix('<a href="https://leafletjs.com">Leaflet</a>');

  var tiles = data.tiles;
  if (tiles && tiles.url) {
    /* The attribution is the instance operator's own markup, not data from the network. */
    L.tileLayer(tiles.url, {attribution: tiles.attribution || "", maxZoom: MAP_MAX_ZOOM}).addTo(map);
  }

  var clustered = typeof L.markerClusterGroup === "function";
  var group = clustered
      ? L.markerClusterGroup({
        showCoverageOnHover: false,
        maxClusterRadius: 40,
        iconCreateFunction: mapClusterIcon
      })
      : L.featureGroup();

  var icons = {};
  var points = [];
  var markers = [];
  data.features.forEach(function (feature) {
    if (typeof feature.lat !== "number" || typeof feature.lon !== "number") return;
    var marker = L.marker([feature.lat, feature.lon], {
      icon: mapIcon(icons, feature.color),
      /* Both are set as attribute values, not as markup: the name on hover, and the name
         a screen reader gives the pin. */
      title: feature.label || "",
      alt: feature.label || "",
      keyboard: true
    });
    /* Built when the box is opened, not for every pin up front. */
    marker.bindPopup(function () {
      return mapPopup(feature);
    }, {maxWidth: 320});
    markers.push(marker);
    points.push([feature.lat, feature.lon]);
  });
  if (!points.length) return;

  var bounds = L.latLngBounds(points);

  function fit() {
    map.fitBounds(bounds, {padding: [30, 30], maxZoom: MAP_FIT_MAX_ZOOM});
  }

  /* A view has to be set before the pins go on. A container that has no size yet — a view
     in a part of the page that is not shown — has nothing to fit one to, so it gets the
     whole world for now and its real framing when it is first given room. */
  var fitted = container.clientWidth > 0 && container.clientHeight > 0;
  if (fitted) {
    fit();
  } else {
    map.setView([20, 0], 1);
  }

  if (clustered) {
    group.addLayers(markers);
  } else {
    markers.forEach(function (marker) {
      group.addLayer(marker);
    });
  }
  group.addTo(map);

  /* The box is resizable at its bottom edge and may be laid out after this has run;
     either way Leaflet has to be told, or it keeps drawing for the size it first saw. */
  var observer = null;
  if (window.ResizeObserver) {
    observer = new ResizeObserver(function () {
      if (!container.isConnected) return;
      map.invalidateSize();
      if (!fitted && container.clientWidth > 0 && container.clientHeight > 0) {
        fitted = true;
        fit();
      }
    });
    observer.observe(container);
  }

  /* The wheel zooms once the reader has clicked into the map, and goes back to scrolling
     the page when the pointer leaves it. */
  container.addEventListener("click", function () {
    map.scrollWheelZoom.enable();
  });
  container.addEventListener("mouseleave", function () {
    map.scrollWheelZoom.disable();
  });

  mapInstances.push({el: container, map: map, observer: observer});
}

/* Idempotent, because it runs again after every Wicket AJAX call: a map that is already
   drawn is left alone, since re-initializing it would throw the reader's framing away. */
function initMaps() {
  pruneMaps();
  var containers = document.querySelectorAll(".map-view-content:not([data-map-ready])");
  for (var i = 0; i < containers.length; i++) {
    initMap(containers[i]);
  }
}

/* Draws a view arriving in an AJAX response. Installed even when this script is evaluated
   before Wicket's own has been, which it can be: it is loaded with the placeholder a
   lazily loaded view shows, and a later AJAX contribution of the same script is skipped
   by its src rather than evaluated again. */
function hookMapAjax() {
  if (window.mapAjaxHooked) return true;
  if (typeof Wicket === "undefined" || !Wicket.Event) return false;
  window.mapAjaxHooked = true;
  Wicket.Event.subscribe("/ajax/call/complete", function () {
    initMaps();
  });
  return true;
}

/* A box the drawing never reached stops claiming to be loading: an engine that 404s or is
   blocked would otherwise leave the spinner turning at a reader for nothing. Armed once. */
function watchForMissingMapEngine() {
  if (window.mapEngineWatched) return;
  window.mapEngineWatched = true;
  setTimeout(function () {
    var left = document.querySelectorAll(".map-view-content .refresh-spinner");
    for (var i = 0; i < left.length; i++) {
      left[i].parentNode.removeChild(left[i]);
    }
  }, MAP_ENGINE_WAIT_MS);
}

function startMaps() {
  initMaps();
  watchForMissingMapEngine();
  if (!hookMapAjax()) {
    document.addEventListener("DOMContentLoaded", hookMapAjax);
    window.addEventListener("load", hookMapAjax);
  }
}

/* A view is usually loaded lazily, which means this script arrives in an AJAX response,
   long after DOMContentLoaded has fired. The deferred second pass covers the case where
   the script is evaluated before the markup it belongs to has been put in place. */
if (document.readyState === "loading") {
  document.addEventListener("DOMContentLoaded", startMaps);
} else {
  startMaps();
  setTimeout(initMaps, 0);
}
