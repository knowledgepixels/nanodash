# Map views

A **map view** (`gen:MapView`) is a resource-view display type that shows its query
result as pins on a geographical map: one pin per thing and position, coloured by type,
gathered into one where they are too close to tell apart, and each opening a box that
names the thing and links to its page
([#971](https://github.com/knowledgepixels/nanodash/issues/971)).

It is the sibling of a [network view](network-views.md): the query reports rows, and the
drawing is done in the browser, where it can be panned and zoomed.

## View declaration

Exactly like any other view, with `gen:MapView` as the display type:

```turtle
sub:viewVersion a gen:ResourceView, gen:MapView ;
  dct:isVersionOf sub:my-sample-locations-view ;
  rdfs:label "Sample locations map view" ;
  dct:title "🗺 Sample locations" ;
  gen:hasViewQuery <query-np-uri> ;
  gen:hasViewQueryTargetField "resource" ;
  gen:appliesToInstancesOf gen:Space ;
  gen:hasStructuralPosition "5.5.map" .
```

Display/preset attachment, structural position, display width, governed versions and
view-level actions all work as for the other display types.

A Nanodash instance without map-view support does not skip a map view: it shows a red
"Unsupported view type" line where the map would be. So publish the *display* of a map view
only once the instances that show that page have been upgraded; the view and its query can
be published earlier, since a view without a display appears nowhere.

## Query contract

The query returns **one row per thing to show, with where it is**:

```sparql
SELECT ?feature ?feature_label ?feature_desc ?feature_type ?feature_type_label
       ?lat ?lon ?np ?np_label
WHERE { ... }
```

| column | required | meaning |
| --- | --- | --- |
| `feature` | yes | the IRI of the thing the pin stands for; its box links to that IRI's page |
| `lat`, `lon` | yes | where it is: latitude and longitude in decimal degrees (WGS84), as plain numbers — `-63.84`, `5.21E1`. Latitude runs from -90 to 90, longitude from -180 to 180 |
| `feature_label` | no | what the thing is called: the heading of its box and what the pointer shows on the pin. The first non-empty value for a feature wins. A feature the query leaves unnamed falls back to the label Nanodash already knows for that IRI, and then to the short name of the IRI |
| `feature_desc` | no | what else the box says, as text. Line breaks are kept |
| `feature_type` | no | groups the pins by colour, with a legend under the map. Colours are assigned in the order the types are first seen, from the same palette and in the same order as a network view's, so the two views of one result agree. There are eight colours: the types that come after them share a neutral grey and one legend entry, "other" |
| `feature_type_label` | no | what the legend calls the type; without one it uses the short name of the type's IRI. The first row that names a type decides |
| `np` | no | the nanopublication the position was read from, linked from the box as the source |

The names follow GeoJSON, where anything placed on a map is a *feature*, and the house
`_label` convention, so the companion columns behave as they do in a table.

What happens to rows that are not quite that:

- A row **without a usable position** — no `feature`, an empty `lat` or `lon`, something
  that is not a number, or a number outside the range of its axis — is not drawn. The view
  says how many such rows there were, so that a map with fewer pins than the result has
  rows does not pass for the whole of it. Positions are not clamped or guessed at: 200
  degrees of longitude is a mistake in the data, and the place to fix it is the data or the
  query.
- A feature **reported twice at the same position** — once per nanopublication, say — is
  one pin, linking to the first nanopublication the result named for it.
- A feature **at several positions** gets a pin at each. Several features at one position
  each get a pin too; they open up into a small fan when their bubble is clicked at the
  closest zoom.
- **Parsing positions is the query's job.** Data on the network holds coordinates in many
  shapes — `schema:latitude`/`schema:longitude` pairs, WKT points, ad-hoc strings — and
  SPARQL is where they are brought into the two numbers this view reads.

## Interaction

- **Clicking a pin** opens its box: the feature's name as a link to its page — routed
  exactly as a link in a table cell would be, and carrying this view's navigation context
  so the destination's back-link leads back here — then its description, and a link to the
  source nanopublication where the query names one. A pin does not navigate by itself,
  because pins overlap and share positions in a way the nodes of a network do not.
- **Pointing at a pin** shows its name.
- **Bubbles** stand for pins too close to tell apart at the current zoom, and say how many
  they hold. Clicking one zooms in on them. Bubbles are all one colour: they hold pins of
  any type, and a colour scale of their own would read as a second legend.
- **The map opens framed on its pins**, but never closer than regional scale: a single
  pin has no extent to fit a view to, and street level says nothing about where on Earth
  it is.
- **The mouse wheel scrolls the page**, not the map, until the reader has clicked into
  the map; it goes back to scrolling the page when the pointer leaves. The zoom buttons and
  double-click work at any time, as does pinch-zooming on a touch screen.
- **Pins can be reached with the keyboard**: they take focus in turn, and Enter opens the
  box.
- The map's box can be made taller or shorter by dragging its bottom edge.

## The map background

The background is made of image tiles that **the reader's browser loads directly from a
tile server**. This is the one place where Nanodash sends a reader's browser to a third
party without being asked to, so it is an instance setting, and the built-in privacy page
names the server in use.

| environment variable | preferences file | meaning |
| --- | --- | --- |
| `NANODASH_MAP_TILE_URL` | `mapTileUrl` | the tile URL template, with `{z}`, `{x}` and `{y}` placeholders (and optionally `{s}` for subdomains). Default: OpenStreetMap's public tile server, `https://tile.openstreetmap.org/{z}/{x}/{y}.png`. Set to `none` to load no tiles at all: the pins are then drawn on a plain background |
| `NANODASH_MAP_TILE_ATTRIBUTION` | `mapTileAttribution` | the credit line shown in the corner of the map, as HTML. The default credits OpenStreetMap, and applies to the default tiles only: an instance that sets tiles of its own and no credit line shows none |

OpenStreetMap's public tiles are free to use but run on donated resources and come with
a [usage policy](https://operations.osmfoundation.org/policies/tiles/); an instance with
heavy map traffic should use a tile provider of its own, or serve tiles itself. A tile URL
on the instance's own site (starting with `/`) involves no third party, and the privacy
page then says nothing about map tiles.

The map engine itself ([Leaflet](https://leafletjs.com) and its
[markercluster](https://github.com/Leaflet/Leaflet.markercluster) plugin) is served by
Nanodash from webjars, not from a CDN, and only on pages that carry a map view.

## Limits

- **Points only.** Areas and lines — polygons from WKT or GeoJSON — are not drawn yet;
  they are the planned next step, as a `wkt` column next to `lat`/`lon`.
- **No per-row entry actions.** A `gen:ViewEntryAction` needs a row of its own to hang a
  menu on. The view's `gen:ViewResultAction`s work as everywhere else, in the view's
  dropdown menu.
- **`gen:hasPageSize` has no effect**: there are no pages to turn. At most 2000 pins are
  drawn, and the view says so when a result was cut short.
- **Not in the document export as a map.** A map drawn in the browser on tiles from
  elsewhere cannot travel into an RTF or PDF, so the export lists the rows as a table
  instead.
- **The far north and south are stretched, and the poles are off the map**: the
  projection every tile server uses ends at about 85° of latitude.

## Authoring notes

- **Name the features.** Anything Nanodash cannot name by itself falls back to the short
  name of its IRI, which for a record is usually a code.
- **Type them when the map mixes kinds of thing** — samples and strains, say — and give
  the type a `feature_type_label` where its short name reads like a class name.
- **Order the rows by what should get a colour.** The first eight types the result names
  get the eight colours and the rest are grouped as "other", so a query with many types
  should return the rows of its most common — or most important — types first.
- **Put what a table would have in further columns into `feature_desc`**: the date, the
  habitat, who collected it. It is the only free text the box shows.
- **Aggregate rather than lean on the cap.** A few thousand positions that are really a
  few dozen sites are better reported as the sites, with a count in the description.
- **Time the query.** Like any view query it runs on every page load; the same rules apply
  as for a table.

## Implementation

- `MapFeatures` turns the rows into the list of pins, the legend and the JSON; it is free
  of Wicket and tested on its own (`MapFeaturesTest`).
- `QueryResultMap` (with `QueryResultMapBuilder`) embeds that JSON in a script block
  inside the map's container and asks for the scripts and stylesheets; the placeholder
  shown while the query runs asks for them too, so they load while the query does.
- `script/map.js` draws the map. Everything query-derived is put on the page as text: the
  box is built from elements, never from a string of markup, and a link is followed only
  if it is a path on this site or a web address.
