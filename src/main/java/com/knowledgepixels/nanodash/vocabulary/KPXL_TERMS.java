package com.knowledgepixels.nanodash.vocabulary;

import org.eclipse.rdf4j.model.IRI;
import org.eclipse.rdf4j.model.Namespace;
import org.nanopub.vocabulary.VocabUtils;

/**
 * Vocabulary for Knowledge Pixels Terms.
 */
public class KPXL_TERMS {

    public static final String NAMESPACE = "https://w3id.org/kpxl/gen/terms/";
    public static final String PREFIX = "gen";
    public static final Namespace NS = VocabUtils.createNamespace(PREFIX, NAMESPACE);

    public static final IRI ACTIVATED_VIEW_DISPLAY = VocabUtils.createIRI(NAMESPACE, "ActivatedViewDisplay");
    public static final IRI DEACTIVATED_VIEW_DISPLAY = VocabUtils.createIRI(NAMESPACE, "DeactivatedViewDisplay");
    public static final IRI VIEW_ENTITY = VocabUtils.createIRI(NAMESPACE, "ViewEntity");
    public static final IRI RESOURCE_VIEW = VocabUtils.createIRI(NAMESPACE, "ResourceView");
    public static final IRI TABULAR_VIEW = VocabUtils.createIRI(NAMESPACE, "TabularView");
    public static final IRI LIST_VIEW = VocabUtils.createIRI(NAMESPACE, "ListView");
    public static final IRI PLAIN_PARAGRAPH_VIEW = VocabUtils.createIRI(NAMESPACE, "PlainParagraphView");
    public static final IRI NANOPUB_SET_VIEW = VocabUtils.createIRI(NAMESPACE, "NanopubSetView");
    public static final IRI ITEM_LIST_VIEW = VocabUtils.createIRI(NAMESPACE, "ItemListView");

    /**
     * A view whose query returns ready-to-embed SVG markup in an {@code svg} result
     * column, rendered inline after sanitization (one figure per result row, with an
     * optional {@code title} column as its heading). Unlike the other display types,
     * the query computes the visual itself — e.g. a diagram laid out in SPARQL from
     * the underlying data.
     *
     * <p>A CONSTRUCT query may instead describe the figure as RDF in the OntoSVG
     * vocabulary, which is serialized to markup before the same sanitization and
     * rendering (issue #592); see {@link com.knowledgepixels.nanodash.OntoSvg}.
     */
    public static final IRI SVG_VIEW = VocabUtils.createIRI(NAMESPACE, "SvgView");

    /**
     * A view that renders its query result as an interactive node-link diagram
     * (issue #792). The query returns one row per edge: {@code source} and
     * {@code target} hold the node IRIs, which are deduplicated into the node set,
     * with the usual {@code _label} companions as captions, optional
     * {@code source_type}/{@code target_type} grouping the nodes by colour, and
     * optional {@code edge_type}/{@code edge_label} describing the relation. A
     * {@code _desc} companion sets the hover text of either end or of the edge, which
     * otherwise shows the label. Nodes and edges are hoverable; a node leads to
     * its resource page on click and an edge to the nanopublication asserting it. The
     * layout is computed in the browser, unlike {@link #SVG_VIEW}, where the query
     * lays the figure out itself.
     *
     * @see com.knowledgepixels.nanodash.NetworkGraph
     */
    public static final IRI NETWORK_VIEW = VocabUtils.createIRI(NAMESPACE, "NetworkView");

    /**
     * A view that shows its query result as pins on a geographical map (issue #971).
     * The query returns one row per thing to show: {@code feature} holds its IRI, with
     * the usual {@code _label} companion as its name, {@code lat} and {@code lon} its
     * position in decimal degrees (WGS84), an optional {@code feature_desc} more to say
     * about it, an optional {@code feature_type} (with {@code feature_type_label})
     * grouping the pins by colour, and an optional {@code np} the nanopublication the
     * position was read from. A pin opens a box naming the feature and linking to its
     * page; pins too close to tell apart are gathered into one until zoomed in on. The
     * map is drawn in the browser, on background tiles loaded from the tile server the
     * instance is configured with.
     *
     * @see com.knowledgepixels.nanodash.MapFeatures
     */
    public static final IRI MAP_VIEW = VocabUtils.createIRI(NAMESPACE, "MapView");

    public static final IRI THREAD_VIEW = VocabUtils.createIRI(NAMESPACE, "ThreadView");

    /**
     * A view that renders just a section header at its structural position — a title,
     * an optional description text, and optional result-level actions — with no query
     * (issue #572). The only display type for which {@code gen:hasViewQuery} is absent.
     */
    public static final IRI HEADER_VIEW = VocabUtils.createIRI(NAMESPACE, "HeaderView");

    /**
     * Marks a view as a query-form view: instead of query results, it renders a form
     * for the query's placeholders that are not auto-filled from the page context;
     * submitting leads to the full results page. Orthogonal to the display types
     * above (a view can carry both), so the display type determines how the results
     * page renders. Deliberately not part of {@link com.knowledgepixels.nanodash.View}'s
     * supported display types.
     */
    public static final IRI QUERY_FORM_VIEW = VocabUtils.createIRI(NAMESPACE, "QueryFormView");
    public static final IRI VIEW_DISPLAY = VocabUtils.createIRI(NAMESPACE, "ViewDisplay");
    public static final IRI COLUMN_WIDTH_1_OF_12 = VocabUtils.createIRI(NAMESPACE, "ColumnWidth01of12");
    public static final IRI COLUMN_WIDTH_2_OF_12 = VocabUtils.createIRI(NAMESPACE, "ColumnWidth02of12");
    public static final IRI COLUMN_WIDTH_3_OF_12 = VocabUtils.createIRI(NAMESPACE, "ColumnWidth03of12");
    public static final IRI COLUMN_WIDTH_4_OF_12 = VocabUtils.createIRI(NAMESPACE, "ColumnWidth04of12");
    public static final IRI COLUMN_WIDTH_5_OF_12 = VocabUtils.createIRI(NAMESPACE, "ColumnWidth05of12");
    public static final IRI COLUMN_WIDTH_6_OF_12 = VocabUtils.createIRI(NAMESPACE, "ColumnWidth06of12");
    public static final IRI COLUMN_WIDTH_7_OF_12 = VocabUtils.createIRI(NAMESPACE, "ColumnWidth07of12");
    public static final IRI COLUMN_WIDTH_8_OF_12 = VocabUtils.createIRI(NAMESPACE, "ColumnWidth08of12");
    public static final IRI COLUMN_WIDTH_9_OF_12 = VocabUtils.createIRI(NAMESPACE, "ColumnWidth09of12");
    public static final IRI COLUMN_WIDTH_10_OF_12 = VocabUtils.createIRI(NAMESPACE, "ColumnWidth10of12");
    public static final IRI COLUMN_WIDTH_11_OF_12 = VocabUtils.createIRI(NAMESPACE, "ColumnWidth11of12");
    public static final IRI COLUMN_WIDTH_12_OF_12 = VocabUtils.createIRI(NAMESPACE, "ColumnWidth12of12");
    public static final IRI VIEW_ACTION = VocabUtils.createIRI(NAMESPACE, "ViewAction");
    public static final IRI VIEW_RESULT_ACTION = VocabUtils.createIRI(NAMESPACE, "ViewResultAction");
    public static final IRI VIEW_ENTRY_ACTION = VocabUtils.createIRI(NAMESPACE, "ViewEntryAction");

    // Presets (issue #302): a named bundle of default views and roles, and the
    // assignment of such a bundle to a resource. Mirrors the view-display model.
    // Resource types (the values used in gen:appliesToInstancesOf).
    public static final IRI SPACE = VocabUtils.createIRI(NAMESPACE, "Space");
    public static final IRI MAINTAINED_RESOURCE = VocabUtils.createIRI(NAMESPACE, "MaintainedResource");

    /**
     * Predicate connecting a space IRI to the URI of its root nanopub in
     * space-declaring nanopubs.
     */
    public static final IRI HAS_ROOT_DEFINITION = VocabUtils.createIRI(NAMESPACE, "hasRootDefinition");

    /**
     * Predicate connecting a maintained resource to the space maintaining it in
     * maintained-resource-declaring nanopubs.
     */
    public static final IRI IS_MAINTAINED_BY = VocabUtils.createIRI(NAMESPACE, "isMaintainedBy");
    public static final IRI INDIVIDUAL_AGENT = VocabUtils.createIRI(NAMESPACE, "IndividualAgent");
    public static final IRI EVENT = VocabUtils.createIRI(NAMESPACE, "Event");

    public static final IRI PRESET = VocabUtils.createIRI(NAMESPACE, "Preset");
    public static final IRI PRESET_ASSIGNMENT = VocabUtils.createIRI(NAMESPACE, "PresetAssignment");
    public static final IRI ACTIVATED_PRESET_ASSIGNMENT = VocabUtils.createIRI(NAMESPACE, "ActivatedPresetAssignment");
    public static final IRI DEACTIVATED_PRESET_ASSIGNMENT = VocabUtils.createIRI(NAMESPACE, "DeactivatedPresetAssignment");

    public static final IRI HAS_DISPLAY_WIDTH = VocabUtils.createIRI(NAMESPACE, "hasDisplayWidth");
    public static final IRI HAS_VIEW_QUERY = VocabUtils.createIRI(NAMESPACE, "hasViewQuery");
    public static final IRI HAS_VIEW_QUERY_TARGET_FIELD = VocabUtils.createIRI(NAMESPACE, "hasViewQueryTargetField");
    public static final IRI APPLIES_TO_INSTANCES_OF = VocabUtils.createIRI(NAMESPACE, "appliesToInstancesOf");
    public static final IRI APPLIES_TO_NAMESPACE = VocabUtils.createIRI(NAMESPACE, "appliesToNamespace");
    public static final IRI APPLIES_TO = VocabUtils.createIRI(NAMESPACE, "appliesTo");
    public static final IRI HAS_VIEW_ACTION = VocabUtils.createIRI(NAMESPACE, "hasViewAction");
    public static final IRI HAS_ACTION_TEMPLATE = VocabUtils.createIRI(NAMESPACE, "hasActionTemplate");
    public static final IRI HAS_ACTION_TEMPLATE_TARGET_FIELD = VocabUtils.createIRI(NAMESPACE, "hasActionTemplateTargetField");
    public static final IRI HAS_ACTION_TEMPLATE_PART_FIELD = VocabUtils.createIRI(NAMESPACE, "hasActionTemplatePartField");
    public static final IRI HAS_ACTION_TEMPLATE_QUERY_MAPPING = VocabUtils.createIRI(NAMESPACE, "hasActionTemplateQueryMapping");
    /**
     * A query a view action runs against its target resource when its form opens, to pre-fill
     * fields from what is known about that resource (issue #690). The target's IRI is bound
     * to the query placeholder named by {@link #HAS_ACTION_FILL_QUERY_TARGET_FIELD}
     * ({@code resource} by default); the first result row is mapped into form fields by
     * {@link #HAS_ACTION_FILL_QUERY_MAPPING}. See docs/magic-query-params.md.
     */
    public static final IRI HAS_ACTION_FILL_QUERY = VocabUtils.createIRI(NAMESPACE, "hasActionFillQuery");
    public static final IRI HAS_ACTION_FILL_QUERY_MAPPING = VocabUtils.createIRI(NAMESPACE, "hasActionFillQueryMapping");
    public static final IRI HAS_ACTION_FILL_QUERY_TARGET_FIELD = VocabUtils.createIRI(NAMESPACE, "hasActionFillQueryTargetField");
    public static final IRI HAS_PAGE_SIZE = VocabUtils.createIRI(NAMESPACE, "hasPageSize");

    public static final IRI HAS_RESPONSE_RELATION = VocabUtils.createIRI(NAMESPACE, "hasResponseRelation");
    public static final IRI HAS_STRUCTURAL_POSITION = VocabUtils.createIRI(NAMESPACE, "hasStructuralPosition");
    public static final IRI IS_DISPLAY_OF_VIEW = VocabUtils.createIRI(NAMESPACE, "isDisplayOfView");
    public static final IRI IS_DISPLAY_FOR = VocabUtils.createIRI(NAMESPACE, "isDisplayFor");

    /**
     * Links a view/preset version to the space that governs its
     * {@code (version-independent IRI, space)} pair for authority-scoped latest-version
     * resolution. A label, not a grant: authority comes from that IRI being maintained by
     * that space plus the version being signed by a current member+ of it. See
     * docs/views-and-presets-as-maintained-resources.md.
     */
    public static final IRI GOVERNED_BY = VocabUtils.createIRI(NAMESPACE, "governedBy");

    // Preset properties (issue #302):
    public static final IRI HAS_TOP_LEVEL_VIEW = VocabUtils.createIRI(NAMESPACE, "hasTopLevelView");
    public static final IRI HAS_VIEW = VocabUtils.createIRI(NAMESPACE, "hasView");
    public static final IRI HAS_ROLE = VocabUtils.createIRI(NAMESPACE, "hasRole");
    public static final IRI IS_ASSIGNMENT_OF_PRESET = VocabUtils.createIRI(NAMESPACE, "isAssignmentOfPreset");
    public static final IRI IS_ASSIGNMENT_FOR = VocabUtils.createIRI(NAMESPACE, "isAssignmentFor");

    // TODO Remove these deprecated terms.
    // Deprecated:
    public static final IRI TOP_LEVEL_VIEW_DISPLAY = VocabUtils.createIRI(NAMESPACE, "TopLevelViewDisplay");
    public static final IRI PART_LEVEL_VIEW_DISPLAY = VocabUtils.createIRI(NAMESPACE, "PartLevelViewDisplay");
    public static final IRI HAS_VIEW_TARGET_CLASS = VocabUtils.createIRI(NAMESPACE, "hasViewTargetClass");

    /**
     * The predicate to assign the admins of the space.
     */
    public static final IRI HAS_ADMIN = VocabUtils.createIRI(NAMESPACE, "hasAdmin");

    /**
     * The IRI for the "hasAdmin" predicate.
     */
    public static final IRI HAS_ADMIN_PREDICATE = VocabUtils.createIRI(NAMESPACE, "hasAdmin");

    public static final IRI HAS_DEFAULT_LICENSE = VocabUtils.createIRI(NAMESPACE, "hasDefaultLicense");

    // Role-instantiation direction pinning (nanodash #525 / nanopub-query #136 Part B).
    // A role-assigning nanopub can carry a pubinfo pin `<predicate> a
    // gen:InverseRoleProperty` (or gen:RegularRoleProperty) so nanopub-query's
    // SpacesExtractor can resolve a custom role predicate's direction from the nanopub
    // alone. Templates declare the pin as a type on the (constant or placeholder)
    // predicate; nanodash lifts it into pubinfo and also attaches ROLE_INSTANTIATION,
    // which the extractor's pin-resolution branch is gated on.
    public static final IRI ROLE_INSTANTIATION = VocabUtils.createIRI(NAMESPACE, "RoleInstantiation");
    public static final IRI INVERSE_ROLE_PROPERTY = VocabUtils.createIRI(NAMESPACE, "InverseRoleProperty");
    public static final IRI REGULAR_ROLE_PROPERTY = VocabUtils.createIRI(NAMESPACE, "RegularRoleProperty");

    // Role revocation (issue #639 / nanopub-query #129): key-level negatives resolved
    // server-side by authorization-scoped latest-wins. A gen:RevokedRoleInstantiation
    // nanopub revokes one (space, agent, role) assignment (admins keyed on
    // gen:hasRole gen:AdminRole); a gen:detachedRole triple removes a role from a
    // space altogether. See nanopub-query's doc/design-role-revocation.md.
    public static final IRI REVOKED_ROLE_INSTANTIATION = VocabUtils.createIRI(NAMESPACE, "RevokedRoleInstantiation");
    public static final IRI DETACHED_ROLE = VocabUtils.createIRI(NAMESPACE, "detachedRole");

    // Role tiers (subclasses of gen:SpaceMemberRole; materialized server-side by
    // nanopub-query as the npa:hasRoleType value). Ordered admin > maintainer >
    // member > observer; observer is the default when a role declares no tier.
    // Used to gate view-display visibility by role tier; see
    // docs/role-specific-views.md.
    public static final IRI ADMIN_ROLE_TYPE = VocabUtils.createIRI(NAMESPACE, "AdminRole");
    public static final IRI MAINTAINER_ROLE = VocabUtils.createIRI(NAMESPACE, "MaintainerRole");
    public static final IRI MEMBER_ROLE = VocabUtils.createIRI(NAMESPACE, "MemberRole");
    public static final IRI OBSERVER_ROLE = VocabUtils.createIRI(NAMESPACE, "ObserverRole");

    /**
     * Visibility sentinel tier meaning "everyone, including anonymous viewers"
     * (the rank-0 floor). Unlike the tiers above it is <em>not</em> a
     * nanopub-query grant tier — it is never granted, only used as a
     * {@code gen:isVisibleTo} value/default to express "no restriction"
     * explicitly (needed because a view-creation template cannot leave the
     * per-action visibility statement optional). See docs/role-specific-views.md.
     */
    public static final IRI EVERYONE_ROLE = VocabUtils.createIRI(NAMESPACE, "EveryoneRole");

    /**
     * Restricts a view display (or view) to viewers holding the given role tier
     * (one of the role-tier IRIs above) or a specific role IRI. Absent means
     * visible to everyone. See docs/role-specific-views.md.
     */
    public static final IRI IS_VISIBLE_TO = VocabUtils.createIRI(NAMESPACE, "isVisibleTo");

    /**
     * Declared on a space: the lowest role tier whose members' nanopublications count as
     * definitions of the space's parts. The object is one of the tier IRIs
     * ({@link #MEMBER_ROLE} and friends), as with {@link #IS_VISIBLE_TO}. Absent means what
     * Nanodash has always done: every role-holder of the space, observers included.
     */
    public static final IRI HAS_PART_DEFINITION_TIER = VocabUtils.createIRI(NAMESPACE, "hasPartDefinitionTier");

}
