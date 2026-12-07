package com.knowledgepixels.nanodash;

import org.eclipse.rdf4j.rio.RDFFormat;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatcher;
import org.mockito.MockedStatic;
import org.nanopub.Nanopub;
import org.nanopub.NanopubImpl;
import org.nanopub.extra.services.ApiResponse;
import org.nanopub.extra.services.ApiResponseEntry;
import org.nanopub.extra.services.QueryRef;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;

/**
 * Tests for the resolution of a definition reference in {@link GovernedVersions}: it follows
 * the governance a version declares, including a hand-over along a supersedes chain — from no
 * governance to a space, or from a space that doesn't maintain the version-independent IRI (any more) to another.
 * <p>
 * The rule ({@link GovernedVersions#resolve(Nanopub, GovernedVersions.Lookups)}) is tested
 * against lookups given by the test. The tests at the end are about how Nanodash answers the
 * lookups from its caches, in {@link GovernedVersions#resolve(Nanopub)} and
 * {@link GovernedVersions#forgetResolution(Nanopub)}.
 */
class GovernedVersionsResolveTest {

    private static final String KIND = "https://example.org/kind";
    private static final String SPACE_A = "https://example.org/space-a";
    private static final String SPACE_B = "https://example.org/space-b";

    private static final String NP_1 = np("01");
    private static final String NP_2 = np("02");
    private static final String NP_3 = np("03");

    private static String np(String suffix) {
        return "https://w3id.org/np/RA" + "H".repeat(41) + suffix;
    }

    private static String def(String npId) {
        return npId + "/def";
    }

    /**
     * A version of the definition {@link #KIND}, embedded as {@code <np>/def}, governed by the
     * given space or by none.
     */
    private static Nanopub version(String npId, String space) throws Exception {
        String trig = """
                @prefix this: <%1$s> .
                @prefix sub: <%1$s/> .
                @prefix np: <http://www.nanopub.org/nschema#> .
                @prefix dct: <http://purl.org/dc/terms/> .
                @prefix npx: <http://purl.org/nanopub/x/> .
                @prefix gen: <https://w3id.org/kpxl/gen/terms/> .
                @prefix rdfs: <http://www.w3.org/2000/01/rdf-schema#> .
                @prefix prov: <http://www.w3.org/ns/prov#> .
                @prefix xsd: <http://www.w3.org/2001/XMLSchema#> .

                sub:Head {
                  this: a np:Nanopublication ;
                    np:hasAssertion sub:assertion ;
                    np:hasProvenance sub:provenance ;
                    np:hasPublicationInfo sub:pubinfo .
                }
                sub:assertion {
                  sub:def rdfs:label "A definition" ; dct:isVersionOf <%2$s> %3$s.
                }
                sub:provenance {
                  sub:assertion prov:wasAttributedTo <https://orcid.org/0000-0000-0000-0000> .
                }
                sub:pubinfo {
                  this: dct:created "2026-11-11T00:00:00Z"^^xsd:dateTime ; npx:embeds sub:def .
                }
                """.formatted(npId, KIND, space == null ? "" : "; gen:governedBy <" + space + "> ");
        return new NanopubImpl(trig, RDFFormat.TRIG);
    }

    private static ApiResponse response(String npId, String mode) {
        ApiResponse response = new ApiResponse();
        ApiResponseEntry entry = new ApiResponseEntry();
        entry.add("version", def(npId));
        entry.add("np", npId);
        entry.add("mode", mode);
        response.getData().add(entry);
        return response;
    }

    /**
     * A response of the supersedes query with one row for each of the given heads.
     */
    private static ApiResponse heads(String... npIds) {
        ApiResponse response = new ApiResponse();
        for (String npId : npIds) {
            ApiResponseEntry entry = new ApiResponseEntry();
            entry.add("latest", npId);
            response.getData().add(entry);
        }
        return response;
    }

    /**
     * Lookups answered from what a test has put in. A query without a response and a
     * nanopublication that was not put in give null.
     */
    private static class TestLookups implements GovernedVersions.Lookups {

        private final Map<String, ApiResponse> responses = new HashMap<>();
        private final Map<String, Nanopub> nanopubs = new HashMap<>();
        private final List<QueryRef> queries = new ArrayList<>();

        TestLookups supersedes(String npId, ApiResponse response) {
            responses.put(GovernedVersions.getSupersedesQueryRef(npId).getAsUrlString(), response);
            return this;
        }

        TestLookups governed(String space, String pinId, ApiResponse response) {
            responses.put(GovernedVersions.getQueryRef(KIND, space, pinId).getAsUrlString(), response);
            return this;
        }

        TestLookups nanopub(Nanopub np) {
            nanopubs.put(np.getUri().stringValue(), np);
            return this;
        }

        @Override
        public ApiResponse query(QueryRef ref) {
            queries.add(ref);
            return responses.get(ref.getAsUrlString());
        }

        @Override
        public Nanopub nanopub(String npId) {
            return nanopubs.get(npId);
        }

        long count(String queryId) {
            return queries.stream().filter(ref -> queryId.equals(ref.getQueryId())).count();
        }

        long governedQueries() {
            return count(QueryApiAccess.GET_LATEST_GOVERNED_VERSION);
        }

        long supersedesQueries() {
            return count(QueryApiAccess.GET_LATEST_VERSION_OF_NP);
        }

    }

    @Test
    void ungovernedPinFollowsItsSupersedesChain() throws Exception {
        TestLookups lookups = new TestLookups()
                .supersedes(NP_1, heads(NP_2))
                .nanopub(version(NP_2, null));

        GovernedVersions.Resolution resolution = GovernedVersions.resolve(version(NP_1, null), lookups);

        assertEquals(new GovernedVersions.Resolution(NP_2, null), resolution);
        assertEquals(0, lookups.governedQueries());
    }

    @Test
    void ungovernedPinThatIsItsOwnHeadStays() throws Exception {
        TestLookups lookups = new TestLookups().supersedes(NP_1, heads(NP_1));

        assertTrue(GovernedVersions.resolve(version(NP_1, null), lookups).staysAt(NP_1));
    }

    @Test
    void ungovernedPinWithoutAnswerStays() throws Exception {
        assertTrue(GovernedVersions.resolve(version(NP_1, null), new TestLookups()).staysAt(NP_1));
        assertTrue(GovernedVersions.resolve(version(NP_1, null),
                new TestLookups().supersedes(NP_1, new ApiResponse())).staysAt(NP_1));
    }

    /**
     * A chain that forked has several heads. None of them is the one the pin stands for.
     */
    @Test
    void ungovernedPinWithSeveralHeadsStays() throws Exception {
        TestLookups lookups = new TestLookups().supersedes(NP_1, heads(NP_2, NP_3));

        assertTrue(GovernedVersions.resolve(version(NP_1, null), lookups).staysAt(NP_1));
    }

    @Test
    void handOverToASpaceIsFollowedIntoThatSpacesVersions() throws Exception {
        // V1 is ungoverned; its key superseded it with V2, which declares space A; the
        // newest version of (kind, A) by a member of A is V3, from another key.
        TestLookups lookups = new TestLookups()
                .supersedes(NP_1, heads(NP_2))
                .nanopub(version(NP_2, SPACE_A))
                .governed(SPACE_A, NP_2, response(NP_3, "governed"));

        GovernedVersions.Resolution resolution = GovernedVersions.resolve(version(NP_1, null), lookups);

        assertEquals(new GovernedVersions.Resolution(NP_3, def(NP_3)), resolution);
    }

    @Test
    void handOverToASpaceNotMaintainingTheKindStopsAtTheHead() throws Exception {
        // Space A doesn't maintain the version-independent IRI: the query follows V2's own supersedes chain,
        // of which V2 is the head.
        TestLookups lookups = new TestLookups()
                .supersedes(NP_1, heads(NP_2))
                .nanopub(version(NP_2, SPACE_A))
                .governed(SPACE_A, NP_2, response(NP_2, "supersedes"));

        GovernedVersions.Resolution resolution = GovernedVersions.resolve(version(NP_1, null), lookups);

        assertEquals(NP_2, resolution.nanopubId());
        assertEquals(1, lookups.governedQueries());
    }

    @Test
    void handOverToASpaceWithoutVersionsKeepsTheHandingOverVersion() throws Exception {
        TestLookups lookups = new TestLookups()
                .supersedes(NP_1, heads(NP_2))
                .nanopub(version(NP_2, SPACE_A))
                .governed(SPACE_A, NP_2, new ApiResponse());

        GovernedVersions.Resolution resolution = GovernedVersions.resolve(version(NP_1, null), lookups);

        assertEquals(new GovernedVersions.Resolution(NP_2, null), resolution);
    }

    /**
     * Without the version that was reached, it cannot be told whether it hands the definition
     * over, and resolution stays at it.
     */
    @Test
    void headThatCannotBeLoadedEndsResolution() throws Exception {
        TestLookups lookups = new TestLookups().supersedes(NP_1, heads(NP_2));

        GovernedVersions.Resolution resolution = GovernedVersions.resolve(version(NP_1, null), lookups);

        assertEquals(new GovernedVersions.Resolution(NP_2, null), resolution);
        assertEquals(0, lookups.governedQueries());
    }

    @Test
    void governedPinWithoutCandidateStaysAtThePin() throws Exception {
        TestLookups lookups = new TestLookups().governed(SPACE_A, NP_1, new ApiResponse());

        assertTrue(GovernedVersions.resolve(version(NP_1, SPACE_A), lookups).staysAt(NP_1));
        assertEquals(0, lookups.supersedesQueries());
    }

    /**
     * A space that maintains the version-independent IRI keeps it: a member's version declaring another space is
     * not a hand-over, however new it is.
     */
    @Test
    void governedResultIsFinal() throws Exception {
        TestLookups lookups = new TestLookups()
                .governed(SPACE_A, NP_1, response(NP_2, "governed"))
                .nanopub(version(NP_2, SPACE_B));

        GovernedVersions.Resolution resolution = GovernedVersions.resolve(version(NP_1, SPACE_A), lookups);

        assertEquals(new GovernedVersions.Resolution(NP_2, def(NP_2)), resolution);
        assertEquals(1, lookups.governedQueries());
    }

    @Test
    void spaceThatLetGoHandsOverToAnotherSpace() throws Exception {
        // Space A no longer maintains the version-independent IRI, so the query follows V1's
        // supersedes chain to V2, which declares space B; B maintains it, its newest version is V3.
        TestLookups lookups = new TestLookups()
                .governed(SPACE_A, NP_1, response(NP_2, "supersedes"))
                .nanopub(version(NP_2, SPACE_B))
                .governed(SPACE_B, NP_2, response(NP_3, "governed"));

        GovernedVersions.Resolution resolution = GovernedVersions.resolve(version(NP_1, SPACE_A), lookups);

        assertEquals(new GovernedVersions.Resolution(NP_3, def(NP_3)), resolution);
    }

    @Test
    void headOfTheSameUnmaintainedPairIsNotQueriedAgain() throws Exception {
        TestLookups lookups = new TestLookups()
                .governed(SPACE_A, NP_1, response(NP_2, "supersedes"))
                .nanopub(version(NP_2, SPACE_A));

        GovernedVersions.Resolution resolution = GovernedVersions.resolve(version(NP_1, SPACE_A), lookups);

        assertEquals(new GovernedVersions.Resolution(NP_2, def(NP_2)), resolution);
        assertEquals(1, lookups.governedQueries());
    }

    @Test
    void headThatDropsGovernanceEndsResolution() throws Exception {
        TestLookups lookups = new TestLookups()
                .governed(SPACE_A, NP_1, response(NP_2, "supersedes"))
                .nanopub(version(NP_2, null));

        GovernedVersions.Resolution resolution = GovernedVersions.resolve(version(NP_1, SPACE_A), lookups);

        assertEquals(NP_2, resolution.nanopubId());
        assertEquals(0, lookups.supersedesQueries());
    }

    @Test
    void handOversThatLoopBackTerminate() throws Exception {
        Nanopub v1 = version(NP_1, SPACE_A);
        TestLookups lookups = new TestLookups()
                .nanopub(v1)
                .nanopub(version(NP_2, SPACE_B))
                .governed(SPACE_A, NP_1, response(NP_2, "supersedes"))
                .governed(SPACE_B, NP_2, response(NP_1, "supersedes"));

        GovernedVersions.Resolution resolution = GovernedVersions.resolve(v1, lookups);

        assertEquals(NP_1, resolution.nanopubId());
        assertEquals(2, lookups.governedQueries());
    }

    /**
     * A lookup that fails is not taken for one without a candidate: the failure reaches the
     * caller, who decides what to do without an answer.
     */
    @Test
    void failingLookupIsPassedOnToTheCaller() throws Exception {
        IllegalStateException failure = new IllegalStateException("query service not reachable");
        GovernedVersions.Lookups failing = new GovernedVersions.Lookups() {
            @Override
            public ApiResponse query(QueryRef ref) {
                throw failure;
            }

            @Override
            public Nanopub nanopub(String npId) {
                return null;
            }
        };

        assertSame(failure, assertThrows(IllegalStateException.class,
                () -> GovernedVersions.resolve(version(NP_1, null), failing)));
        assertSame(failure, assertThrows(IllegalStateException.class,
                () -> GovernedVersions.resolve(version(NP_1, SPACE_A), failing)));
    }

    // The tests below are about how Nanodash answers the lookups from its caches.

    private static ArgumentMatcher<QueryRef> governedQueryFor(String space, String pinId) {
        return ref -> ref != null && QueryApiAccess.GET_LATEST_GOVERNED_VERSION.equals(ref.getQueryId())
                && ref.getParams().get("kind").contains(KIND)
                && ref.getParams().get("space").contains(space)
                && ref.getParams().get("pin").contains(pinId);
    }

    private static ArgumentMatcher<QueryRef> latestVersionQueryFor(String npId) {
        return ref -> ref != null && QueryApiAccess.GET_LATEST_VERSION_OF_NP.equals(ref.getQueryId())
                && ref.getParams().get("np").contains(npId);
    }

    /**
     * Both queries are answered by the API cache, and the nanopublication along the way by
     * the nanopublication cache. The memo of {@link QueryApiAccess#getLatestVersionId(String)}
     * is not involved.
     */
    @Test
    void resolveLooksUpThroughTheCaches() throws Exception {
        try (MockedStatic<Utils> utils = mockStatic(Utils.class);
             MockedStatic<QueryApiAccess> api = mockStatic(QueryApiAccess.class);
             MockedStatic<ApiCache> cache = mockStatic(ApiCache.class)) {
            utils.when(() -> Utils.getAsNanopub(NP_2)).thenReturn(version(NP_2, SPACE_A));
            cache.when(() -> ApiCache.retrieveResponseSync(argThat(latestVersionQueryFor(NP_1)), eq(false)))
                    .thenReturn(heads(NP_2));
            cache.when(() -> ApiCache.retrieveResponseSync(argThat(governedQueryFor(SPACE_A, NP_2)), eq(false)))
                    .thenReturn(response(NP_3, "governed"));

            GovernedVersions.Resolution resolution = GovernedVersions.resolve(version(NP_1, null));

            assertEquals(new GovernedVersions.Resolution(NP_3, def(NP_3)), resolution);
            cache.verify(() -> ApiCache.retrieveResponseSync(any(), eq(false)), times(2));
            api.verify(() -> QueryApiAccess.getLatestVersionId(anyString()), never());
        }
    }

    /**
     * Forgetting retraces the steps of a resolution from what the caches hold and marks each
     * lookup outdated, the hand-over's governed-version query included, without querying.
     */
    @Test
    void forgetResolutionClearsEveryLookupAlongAHandOver() throws Exception {
        try (MockedStatic<Utils> utils = mockStatic(Utils.class);
             MockedStatic<ApiCache> cache = mockStatic(ApiCache.class)) {
            utils.when(() -> Utils.getAsNanopub(NP_2)).thenReturn(version(NP_2, SPACE_A));
            cache.when(() -> ApiCache.retrieveStaleResponse(argThat(latestVersionQueryFor(NP_1)))).thenReturn(heads(NP_2));
            cache.when(() -> ApiCache.retrieveStaleResponse(argThat(governedQueryFor(SPACE_A, NP_2))))
                    .thenReturn(response(NP_3, "governed"));

            GovernedVersions.forgetResolution(version(NP_1, null));

            cache.verify(() -> ApiCache.clearCache(argThat(latestVersionQueryFor(NP_1)), eq(0L)));
            cache.verify(() -> ApiCache.clearCache(argThat(governedQueryFor(SPACE_A, NP_2)), eq(0L)));
            cache.verify(() -> ApiCache.clearCache(any(QueryRef.class), anyLong()), times(2));
            cache.verify(() -> ApiCache.retrieveResponseSync(any(), eq(false)), never());
        }
    }

    @Test
    void forgetResolutionWithNothingCachedClearsTheFirstLookupOnly() throws Exception {
        try (MockedStatic<Utils> utils = mockStatic(Utils.class);
             MockedStatic<ApiCache> cache = mockStatic(ApiCache.class)) {
            GovernedVersions.forgetResolution(version(NP_1, SPACE_A));

            cache.verify(() -> ApiCache.clearCache(argThat(governedQueryFor(SPACE_A, NP_1)), eq(0L)));
            cache.verify(() -> ApiCache.clearCache(any(QueryRef.class), anyLong()), times(1));
            cache.verify(() -> ApiCache.retrieveResponseSync(any(), eq(false)), never());
        }
    }

}
