package com.knowledgepixels.nanodash;

import com.knowledgepixels.nanodash.domain.AbstractResourceWithProfile;
import com.knowledgepixels.nanodash.domain.Space;
import com.knowledgepixels.nanodash.domain.User;
import com.knowledgepixels.nanodash.domain.UserData;
import com.knowledgepixels.nanodash.utils.TestUtils;
import com.knowledgepixels.nanodash.vocabulary.KPXL_TERMS;
import org.eclipse.rdf4j.model.IRI;
import org.eclipse.rdf4j.model.util.Values;
import org.eclipse.rdf4j.model.vocabulary.DCTERMS;
import org.eclipse.rdf4j.model.vocabulary.RDFS;
import org.eclipse.rdf4j.rio.RDFFormat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.nanopub.Nanopub;
import org.nanopub.NanopubCreator;
import org.nanopub.NanopubImpl;
import org.nanopub.extra.services.ApiResponse;
import org.nanopub.extra.services.ApiResponseEntry;
import org.nanopub.extra.services.QueryRef;

import java.io.File;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

/**
 * Whose nanopublication defines a part of a space ({@link PartDefinition}): the space's own
 * rule first, then the lower tiers its view displays open themselves to with
 * {@code gen:hasPartDefinitionTier} — down to {@code gen:EveryoneRole}, where the
 * nanopublication that minted the part's IRI defines it.
 */
class PartDefinitionTest {

    private static final String SPACE_ID = "https://w3id.org/spaces/example";
    private static final String PART_NP = "https://w3id.org/np/RAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAPART1";
    private static final String PART = PART_NP + "/statement";
    private static final String NEWER_NP = "https://w3id.org/np/RAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAPART2";
    private static final IRI STATEMENT = Values.iri("https://schema.org/Statement");
    private static final IRI MEMBER = Values.iri("https://orcid.org/0000-0000-0000-0002");

    private Nanopub contribution;
    private Space space;
    private AbstractResourceWithProfile resource;
    private UserData userData;
    private ViewDisplay openDisplay;

    @BeforeEach
    void setUp() throws Exception {
        contribution = new NanopubImpl(new File("src/test/resources/np-part-contribution.trig"), RDFFormat.TRIG);
        space = mock(Space.class);
        lenient().when(space.getUsers()).thenReturn(List.of(MEMBER));
        lenient().when(space.userTier(MEMBER)).thenReturn(2);
        lenient().when(space.getPartDefinitionTierRank()).thenReturn(TierRanks.EVERYONE);
        resource = mock(AbstractResourceWithProfile.class);
        lenient().when(resource.getSpace()).thenReturn(space);
        lenient().when(resource.getViewDisplays()).thenReturn(List.of());
        lenient().when(resource.getPartLevelViewDisplays(anyList(), anyString(), anySet())).thenReturn(List.of());
        userData = mock(UserData.class);
        lenient().when(userData.getPubkeyHashes(MEMBER, true)).thenReturn(List.of("keyMember"));
        openDisplay = mock(ViewDisplay.class);
        lenient().when(openDisplay.getPartDefinitionTier()).thenReturn(KPXL_TERMS.EVERYONE_ROLE);
        lenient().when(openDisplay.acceptsPartDefinition(TierRanks.ANYONE, TierRanks.EVERYONE)).thenReturn(true);
    }

    private static ApiResponseEntry row(String... columnsAndValues) {
        ApiResponseEntry entry = new ApiResponseEntry();
        for (int i = 0; i < columnsAndValues.length; i += 2) {
            entry.add(columnsAndValues[i], columnsAndValues[i + 1]);
        }
        return entry;
    }

    private static ApiResponse rows(String column, String... values) {
        ApiResponse response = new ApiResponse();
        for (String value : values) {
            ApiResponseEntry entry = new ApiResponseEntry();
            entry.add(column, value);
            response.getData().add(entry);
        }
        return response;
    }

    /**
     * Resolves the part with the network stood in for: {@code definitions} answers the
     * definitions lookup, {@code latest} the latest-version lookup of the minting nanopub,
     * and the contribution is signed with {@code signerKey}.
     */
    private PartDefinition resolve(ApiResponse definitions, ApiResponse latest, String signerKey) {
        return withNetwork(definitions, latest, signerKey, () -> PartDefinition.resolve(PART, SPACE_ID, resource));
    }

    private <T> T withNetwork(ApiResponse definitions, ApiResponse latest, String signerKey, Supplier<T> call) {
        try (MockedStatic<ApiCache> cache = mockStatic(ApiCache.class);
             MockedStatic<Utils> utils = mockStatic(Utils.class, CALLS_REAL_METHODS);
             MockedStatic<User> user = mockStatic(User.class);
             MockedStatic<PartDefinition> hash = mockStatic(PartDefinition.class, CALLS_REAL_METHODS)) {
            user.when(User::getUserData).thenReturn(userData);
            // One stub for every id: stubbing an id of its own would, with the real methods
            // called by default, go and ask the registries for it while being set up.
            Set<String> known = Set.of(PART_NP, NEWER_NP, "RAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAPART1");
            utils.when(() -> Utils.getAsNanopub(anyString())).thenAnswer(inv -> {
                String id = inv.getArgument(0);
                if (nanopubs.containsKey(id)) return nanopubs.get(id);
                return known.contains(id) ? contribution : null;
            });
            hash.when(() -> PartDefinition.pubkeyHash(any())).thenReturn(signerKey);
            hash.when(() -> PartDefinition.isSpaceOrMaintainedResource(anyString())).thenAnswer(inv -> resources.contains(inv.<String>getArgument(0)));
            cache.when(() -> ApiCache.retrieveResponseSync(any(QueryRef.class), eq(false))).thenAnswer(inv -> {
                QueryRef ref = inv.getArgument(0);
                if (ref.getQueryId().equals(QueryApiAccess.GET_TERM_DEFINITIONS)) {
                    definitionLookups++;
                    return definitions;
                }
                if (ref.getQueryId().equals(QueryApiAccess.GET_LATEST_THING_NANOPUB)) return latest;
                return new ApiResponse();
            });
            return call.get();
        }
    }

    private int definitionLookups = 0;

    /**
     * Nanopublications read by id in place of the contribution, and the IRIs that name a
     * space or maintained resource, for the test at hand.
     */
    private final Map<String, Nanopub> nanopubs = new HashMap<>();
    private final Set<String> resources = new HashSet<>();

    private static final String DOCS = "https://w3id.org/spaces/example/r/docs";
    private static final String ONTOLOGY = "https://example.org/ontology";
    private static final IRI IS_RELEVANT_FOR = Values.iri("https://w3id.org/kpxl/gen/terms/isRelevantFor");

    /**
     * A nanopublication whose assertion links {@link #PART} to each of the given IRIs.
     */
    private static Nanopub linking(IRI predicate, String... objects) throws Exception {
        NanopubCreator creator = TestUtils.getNanopubCreator();
        TestUtils.fillProvenanceGraph(creator);
        TestUtils.fillPubInfoGraph(creator);
        creator.addAssertionStatement(Values.iri(PART), RDFS.LABEL, Values.literal("Part"));
        for (String object : objects) {
            creator.addAssertionStatement(Values.iri(PART), predicate, Values.iri(object));
        }
        return creator.finalizeNanopub();
    }

    private PartDefinition.Choice choose(String contextId, Map<String, Nanopub> newestFirst) {
        return PartDefinition.choose(List.copyOf(newestFirst.keySet()), PART, contextId, newestFirst::get, resources::contains);
    }

    @Test
    void aDefinitionPlacingThePartInAnotherResourceGivesWayToOneThatDoesNot() throws Exception {
        // The same space maintains the docs and the ontology, and its role-holders defined the
        // class as a topic of the docs and, later, as a part of the ontology.
        resources.addAll(List.of(DOCS, ONTOLOGY));
        Nanopub asOntologyClass = linking(DCTERMS.IS_PART_OF, ONTOLOGY);
        Nanopub asDocsTopic = linking(IS_RELEVANT_FOR, DOCS);
        Map<String, Nanopub> ontologyNewer = new LinkedHashMap<>();
        ontologyNewer.put(NEWER_NP, asOntologyClass);
        ontologyNewer.put(PART_NP, asDocsTopic);

        PartDefinition.Choice inDocs = choose(DOCS, ontologyNewer);
        assertEquals(1, inDocs.index());
        assertEquals(PART_NP, inDocs.nanopubId());
        assertSame(asDocsTopic, inDocs.nanopub());
        assertEquals(0, choose(ONTOLOGY, ontologyNewer).index(), "under the ontology its own definition stands");

        Map<String, Nanopub> docsNewer = new LinkedHashMap<>();
        docsNewer.put(NEWER_NP, asDocsTopic);
        docsNewer.put(PART_NP, asOntologyClass);
        assertEquals(1, choose(ONTOLOGY, docsNewer).index(), "and the other way round");
    }

    @Test
    void theNewestStandsWhereNoneKeepsThePartHere() throws Exception {
        resources.addAll(List.of(DOCS, ONTOLOGY, "https://example.org/other"));
        Map<String, Nanopub> bothElsewhere = new LinkedHashMap<>();
        bothElsewhere.put(NEWER_NP, linking(DCTERMS.IS_PART_OF, ONTOLOGY));
        bothElsewhere.put(PART_NP, linking(DCTERMS.IS_PART_OF, "https://example.org/other"));
        assertEquals(0, choose(DOCS, bothElsewhere).index());

        // An older definition that cannot be read now cannot be told apart.
        Map<String, Nanopub> olderUnreadable = new LinkedHashMap<>();
        olderUnreadable.put(NEWER_NP, linking(DCTERMS.IS_PART_OF, ONTOLOGY));
        olderUnreadable.put(PART_NP, null);
        assertEquals(0, choose(DOCS, olderUnreadable).index());
    }

    @Test
    void onlyASpaceOrMaintainedResourceOtherThanTheContextIsElsewhere() throws Exception {
        resources.addAll(List.of(DOCS, ONTOLOGY));
        // A parent topic is a part, not a resource of its own.
        assertFalse(PartDefinition.placesElsewhere(linking(DCTERMS.IS_PART_OF, "https://example.org/topic"), PART, DOCS, resources::contains));
        assertFalse(PartDefinition.placesElsewhere(linking(IS_RELEVANT_FOR, DOCS), PART, DOCS, resources::contains));
        assertTrue(PartDefinition.placesElsewhere(linking(DCTERMS.IS_PART_OF, ONTOLOGY), PART, DOCS, resources::contains));
        // Linked to the context as well, the part is kept here too.
        assertFalse(PartDefinition.placesElsewhere(linking(IS_RELEVANT_FOR, ONTOLOGY, DOCS), PART, DOCS, resources::contains));
        assertFalse(PartDefinition.placesElsewhere(null, PART, DOCS, resources::contains));
    }

    @Test
    void aDefinitionPassedOverLeavesOnlyTheChosenSignersKeyToFindItBy() throws Exception {
        IRI bot = Values.iri("https://example.org/docs-bot");
        lenient().when(space.getUsers()).thenReturn(List.of(MEMBER, bot));
        lenient().when(space.userTier(bot)).thenReturn(2);
        lenient().when(userData.getPubkeyHashes(bot, true)).thenReturn(List.of("keyBot"));
        resources.add(ONTOLOGY);
        nanopubs.put(NEWER_NP, linking(DCTERMS.IS_PART_OF, ONTOLOGY));
        PartDefinition definition = resolve(rows("np", NEWER_NP, PART_NP), new ApiResponse(), "keyBot");
        assertEquals(PART_NP, definition.nanopubId());
        assertEquals(List.of("keyBot"), definition.pubkeys(), "so the Info view cannot describe the one passed over");
        assertEquals(2, definition.signerRank());

        nanopubs.clear();
        definition = resolve(rows("np", NEWER_NP, PART_NP), new ApiResponse(), "keyBot");
        assertEquals(NEWER_NP, definition.nanopubId(), "where the newest keeps the part here, it stands");
        assertEquals(List.of("keyMember", "keyBot"), definition.pubkeys());
    }

    @Test
    void theSpacesOwnRuleComesFirst() {
        PartDefinition definition = resolve(rows("np", PART_NP), rows("latestVersion", PART_NP), "keyMember");
        assertTrue(definition.exists());
        assertEquals(PART_NP, definition.nanopubId());
        assertEquals(2, definition.signerRank(), "the member's own tier");
        assertEquals(List.of("keyMember"), definition.pubkeys());
    }

    @Test
    void withoutADisplayOpeningUpNothingElseDefinesIt() {
        PartDefinition definition = resolve(new ApiResponse(), rows("latestVersion", PART_NP), "keyStranger");
        assertFalse(definition.exists());
        assertEquals(Integer.MAX_VALUE, definition.signerRank(), "no definition filters no display");
        // The keys the space's rule looked among, never none: no keys would mean anybody.
        assertEquals(List.of("keyMember"), definition.pubkeys());
    }

    @Test
    void aDisplayOpenToEveryoneLetsTheMintingNanopubDefineThePart() {
        lenient().when(resource.getViewDisplays()).thenReturn(List.of(openDisplay));
        lenient().when(resource.getPartLevelViewDisplays(anyList(), eq(PART), eq(Set.of(STATEMENT)))).thenReturn(List.of(openDisplay));
        PartDefinition definition = resolve(new ApiResponse(), rows("latestVersion", PART_NP), "keyStranger");
        assertTrue(definition.exists());
        assertEquals(PART_NP, definition.nanopubId());
        assertEquals(TierRanks.ANYONE, definition.signerRank());
        assertEquals(List.of("keyStranger"), definition.pubkeys(), "the signer's key, so the Info view finds it too");
    }

    @Test
    void aDisplayOpenToEveryoneDoesNotDefinePartsItDoesNotApplyTo() {
        // The display is there, but not for statements: the space's other parts stay closed.
        lenient().when(resource.getViewDisplays()).thenReturn(List.of(openDisplay));
        PartDefinition definition = resolve(new ApiResponse(), rows("latestVersion", PART_NP), "keyStranger");
        assertFalse(definition.exists());
    }

    @Test
    void aRetractedMintingNanopubDefinesNothing() {
        lenient().when(resource.getViewDisplays()).thenReturn(List.of(openDisplay));
        lenient().when(resource.getPartLevelViewDisplays(anyList(), eq(PART), eq(Set.of(STATEMENT)))).thenReturn(List.of(openDisplay));
        // The latest-version lookup answers nothing for a retracted nanopub.
        PartDefinition definition = resolve(new ApiResponse(), new ApiResponse(), "keyStranger");
        assertFalse(definition.exists());
    }

    @Test
    void aSpaceOpenToEveryoneNeedsNoDisplayToOpenUp() {
        lenient().when(space.getPartDefinitionTierRank()).thenReturn(TierRanks.ANYONE);
        PartDefinition definition = resolve(new ApiResponse(), rows("latestVersion", PART_NP), "keyStranger");
        assertTrue(definition.exists());
        assertEquals(TierRanks.ANYONE, definition.signerRank());
    }

    @Test
    void anIriNotMintedInANanopubHasNoMintingNanopub() {
        lenient().when(resource.getViewDisplays()).thenReturn(List.of(openDisplay));
        lenient().when(resource.getPartLevelViewDisplays(anyList(), anyString(), anySet())).thenReturn(List.of(openDisplay));
        try (MockedStatic<ApiCache> cache = mockStatic(ApiCache.class);
             MockedStatic<User> user = mockStatic(User.class)) {
            user.when(User::getUserData).thenReturn(userData);
            cache.when(() -> ApiCache.retrieveResponseSync(any(QueryRef.class), eq(false))).thenReturn(new ApiResponse());
            assertFalse(PartDefinition.resolve("https://doi.org/10.1234/example", SPACE_ID, resource).exists());
        }
    }

    @Test
    void withNoKeysToLookAmongNobodysNanopubDefinesThePart() {
        // The role-holders cannot be read right now. The definitions query takes an empty
        // key list as no restriction, so it is not asked at all: it would answer with
        // anybody's nanopublication, which would then pass for a role-holder's.
        lenient().when(space.getUsers()).thenReturn(List.of());
        PartDefinition definition = resolve(rows("np", PART_NP), rows("latestVersion", PART_NP), "keyStranger");
        assertFalse(definition.exists());
        assertEquals(0, definitionLookups);
        assertEquals(List.of(ViewDataFetcher.NO_PUBKEY), ViewDataFetcher.restrictingPubkeys(definition.pubkeys()),
                "and a query resolving the definition itself stays restricted");
    }

    @Test
    void theOwningRulesKeysAreNotLookedAmongTwice() {
        // A display open to anyone adds no keys beyond the role-holders the space's rule
        // already looked among, so only the minting nanopublication is left to ask.
        lenient().when(resource.getViewDisplays()).thenReturn(List.of(openDisplay));
        resolve(new ApiResponse(), new ApiResponse(), "keyStranger");
        assertEquals(1, definitionLookups);
    }

    @Test
    void ofForkedLatestVersionsTheMostRecentCounts() {
        lenient().when(resource.getViewDisplays()).thenReturn(List.of(openDisplay));
        lenient().when(resource.getPartLevelViewDisplays(anyList(), eq(PART), eq(Set.of(STATEMENT)))).thenReturn(List.of(openDisplay));
        ApiResponse forked = new ApiResponse();
        forked.getData().add(row("latestVersion", PART_NP, "date", "2026-11-18T10:00:00.000Z"));
        // The latest of the three, though its timestamp sorts first as text.
        forked.getData().add(row("latestVersion", NEWER_NP, "date", "2026-11-18T09:30:00-02:00"));
        forked.getData().add(row("latestVersion", PART_NP, "date", "2026-11-17T10:00:00.000Z"));
        PartDefinition definition = resolve(new ApiResponse(), forked, "keyStranger");
        assertEquals(NEWER_NP, definition.nanopubId());
    }

    @Test
    void aPublicationRedefiningThePartInvalidatesEveryLookupItIsResolvedThrough() {
        // The space's own rule alone: its definitions lookup.
        List<QueryRef> refs = withNetwork(new ApiResponse(), new ApiResponse(), "keyStranger",
                () -> PartDefinition.lookupRefs(PART, SPACE_ID, resource));
        assertEquals(List.of(QueryApiAccess.GET_TERM_DEFINITIONS), refs.stream().map(QueryRef::getQueryId).toList());
        assertEquals(List.of("keyMember"), List.copyOf(refs.get(0).getParams().get("pubkey")));

        // With a display open to anyone, also the latest version of the minting nanopublication.
        lenient().when(resource.getViewDisplays()).thenReturn(List.of(openDisplay));
        refs = withNetwork(new ApiResponse(), new ApiResponse(), "keyStranger",
                () -> PartDefinition.lookupRefs(PART, SPACE_ID, resource));
        assertEquals(List.of(QueryApiAccess.GET_TERM_DEFINITIONS, QueryApiAccess.GET_LATEST_THING_NANOPUB),
                refs.stream().map(QueryRef::getQueryId).toList());
        assertEquals(List.of(PART), List.copyOf(refs.get(1).getParams().get("thing")));
        assertEquals(List.of(PART_NP), List.copyOf(refs.get(1).getParams().get("np")));
    }

    @Test
    void theGivenDisplaysAreWhatThePartIsResolvedAmong() {
        // The resource has loaded no displays yet, but the caller fetched them itself.
        lenient().when(resource.getPartLevelViewDisplays(anyList(), eq(PART), eq(Set.of(STATEMENT)))).thenReturn(List.of(openDisplay));
        PartDefinition definition = withNetwork(new ApiResponse(), rows("latestVersion", PART_NP), "keyStranger",
                () -> PartDefinition.resolve(PART, SPACE_ID, resource, List.of(openDisplay)));
        assertTrue(definition.exists());
        assertEquals(PART_NP, definition.nanopubRef());
        assertEquals(PartDefinition.NO_NANOPUB_REF, resolve(new ApiResponse(), rows("latestVersion", PART_NP), "keyStranger").nanopubRef(),
                "while among the displays the resource has loaded, none opens the part up");
    }

    @Test
    void signerRanks() {
        try (MockedStatic<User> user = mockStatic(User.class);
             MockedStatic<PartDefinition> hash = mockStatic(PartDefinition.class, CALLS_REAL_METHODS)) {
            user.when(User::getUserData).thenReturn(userData);
            hash.when(() -> PartDefinition.pubkeyHash(any())).thenReturn("keyMember");
            assertEquals(2, PartDefinition.signerRank(contribution, space, SPACE_ID), "a role-holder ranks by tier");
            hash.when(() -> PartDefinition.pubkeyHash(any())).thenReturn("keyStranger");
            assertEquals(TierRanks.ANYONE, PartDefinition.signerRank(contribution, space, SPACE_ID));

            String owner = "https://orcid.org/0000-0000-0000-0009";
            lenient().when(userData.getPubkeyHashes(Values.iri(owner), true)).thenReturn(List.of("keyOwner"));
            hash.when(() -> PartDefinition.pubkeyHash(any())).thenReturn("keyOwner");
            assertEquals(TierRanks.ADMIN, PartDefinition.signerRank(contribution, null, owner),
                    "on a user page the owner counts as its admin");
        }
    }

    @Test
    void partDefinitionRanks() {
        assertEquals(TierRanks.EVERYONE, TierRanks.partDefinitionRank(null), "undeclared: any role-holder");
        assertEquals(TierRanks.ANYONE, TierRanks.partDefinitionRank(KPXL_TERMS.EVERYONE_ROLE));
        assertEquals(2, TierRanks.partDefinitionRank(KPXL_TERMS.MEMBER_ROLE));
        assertEquals(TierRanks.ADMIN, TierRanks.partDefinitionRank(KPXL_TERMS.ADMIN_ROLE_TYPE));
        // Access gating is untouched: there gen:EveryoneRole needs no rank at all.
        assertEquals(TierRanks.EVERYONE, TierRanks.tierRank(KPXL_TERMS.EVERYONE_ROLE));
    }

}
