package com.knowledgepixels.nanodash;

import org.eclipse.rdf4j.rio.RDFFormat;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatcher;
import org.mockito.MockedStatic;
import org.nanopub.Nanopub;
import org.nanopub.NanopubImpl;
import org.nanopub.extra.services.ApiResponse;
import org.nanopub.extra.services.ApiResponseEntry;
import org.nanopub.extra.services.GovernedVersions;
import org.nanopub.extra.services.QueryRef;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;

/**
 * Tests for how Nanodash answers the lookups of the version resolution rule from its caches,
 * in {@link CachedGovernedVersions#resolve(Nanopub)} and
 * {@link CachedGovernedVersions#forgetResolution(Nanopub)}. The rule itself is
 * {@link GovernedVersions} of nanopub-java and is tested there.
 */
class CachedGovernedVersionsTest {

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

            GovernedVersions.Resolution resolution = CachedGovernedVersions.resolve(version(NP_1, null));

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

            CachedGovernedVersions.forgetResolution(version(NP_1, null));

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
            CachedGovernedVersions.forgetResolution(version(NP_1, SPACE_A));

            cache.verify(() -> ApiCache.clearCache(argThat(governedQueryFor(SPACE_A, NP_1)), eq(0L)));
            cache.verify(() -> ApiCache.clearCache(any(QueryRef.class), anyLong()), times(1));
            cache.verify(() -> ApiCache.retrieveResponseSync(any(), eq(false)), never());
        }
    }

}
