# Space-governed versions of queries

**Status:** implemented ([#829](https://github.com/knowledgepixels/nanodash/issues/829)). The
template "Defining a grlc query" has the two optional statements below since the version
`RAJADX5m-lijnXFvD9bAU5S3h8ItrsJD-yzMQnBrHi7fE` (fields `versionOf` and `governingSpace`).

A reference to a query names one nanopublication. Without governance it stays at that
nanopublication, so a corrected query means a new version of every view that refers to it.
A query can now declare governance in the same way as a view or a template
([views-and-presets-as-maintained-resources](views-and-presets-as-maintained-resources.md),
[template-identity-and-governance](template-identity-and-governance.md)). A reference from a view
then moves to the version that the governing space vouches for.

## What a governed query declares

```turtle
sub:get-things a grlc:grlc-query ;
  dct:isVersionOf <https://w3id.org/np/RA.../query> ;
  gen:governedBy <https://w3id.org/spaces/example> ;
  ...
```

with `npx:embeds sub:get-things` and `npx:introduces <https://w3id.org/np/RA.../query>` in the
publication info. The first version mints the version-independent IRI, and later versions name
it by its full IRI.

**The names are the other way round than for views and templates.** There the version node is
called `viewVersion` or `templateVersion`, and the version-independent IRI has the descriptive
name. A query is addressed by the name of its node: the query ID `RA.../get-things` is typed, put
into API links and read by people. So the query node keeps its descriptive name, and the
version-independent IRI gets another one, such as `RA.../query`. Nothing reads these suffixes.

As for views and templates, the declaration has an effect only if the space lists the
version-independent IRI as a maintained resource. Until then the query resolves like one without
governance.

## What Nanodash does

- **`GrlcQuery.get` and `GrlcQuery.load` stay at the version they are asked for.** The query page
  shows and runs one exact version, and the fields that look up values through a query API stay
  at the version their template names.
- **`GrlcQuery.getGovernedVersion()` gives the version in use.** For a query that declares both
  `dct:isVersionOf` and `gen:governedBy`, it asks `CachedGovernedVersions`, as views and templates
  do. A query that declares nothing is returned as it is and is not moved along its
  `npx:supersedes` chain. A failed lookup, or a newer version that is not a query, also leaves
  the reference where it is.
- **A view uses the governed version of its query**, and so does the fill query of a view action
  (`View.getQuery()`, `View.getFillQueryForAction()`). Every place that runs the query of a view
  goes through these.
- **The query page points to the newer version.** A page that shows an earlier version of a
  governed query, for example from a pin of that version, has a link to the version in use.

## Not covered

- The query service resolves `api-version=latest` along the supersedes chain only.
- A space pins a query by the IRI of one version. The list of pinned queries links to that
  version, and the query page then points to the newer one.
