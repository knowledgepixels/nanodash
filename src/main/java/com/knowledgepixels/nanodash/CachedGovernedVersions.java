package com.knowledgepixels.nanodash;

import org.nanopub.Nanopub;
import org.nanopub.extra.services.ApiResponse;
import org.nanopub.extra.services.GovernedVersions;
import org.nanopub.extra.services.GovernedVersions.Lookups;
import org.nanopub.extra.services.GovernedVersions.Resolution;
import org.nanopub.extra.services.QueryRef;

/**
 * Which version a reference to a definition (a view, a template, a preset) currently stands
 * for, with the lookups answered from Nanodash's caches.
 * <p>
 * The rule itself is {@link GovernedVersions#resolve(Nanopub, Lookups)} of nanopub-java, so
 * that every tool picks the same version (issue #968). This class only says how the two
 * lookups of the rule are answered here. See
 * docs/views-and-presets-as-maintained-resources.md and
 * docs/template-identity-and-governance.md.
 * <p>
 * Nanodash resolves with {@link #resolve(Nanopub)} of this class. The method of the same
 * name in {@link GovernedVersions} asks the network at every step, without a cache, and is
 * not meant for a page render.
 */
public class CachedGovernedVersions {

    private CachedGovernedVersions() {
    } // no instances allowed

    /**
     * Resolves a reference to a definition to the version it currently stands for, see
     * {@link GovernedVersions#resolve(Nanopub, Lookups)}, with the lookups answered through
     * the caches: a query by {@link ApiCache}, which gives a response of up to a minute ago
     * without asking again and an older one while it is refreshed in the background, and a
     * nanopublication by {@link Utils#getAsNanopub(String)}.
     * <p>
     * This blocks on whatever lookups aren't cached yet. A query that fails makes this throw;
     * the callers then keep the pin. A version along the way that cannot be loaded does not:
     * resolution then stays at that version.
     *
     * @param pinned the nanopublication of the referenced version
     * @return where the reference lands, which is the pin itself if nothing newer applies
     */
    public static Resolution resolve(Nanopub pinned) {
        return GovernedVersions.resolve(pinned, CACHED);
    }

    /**
     * Marks every lookup a resolution of the given pin goes through as outdated, so that the
     * next {@link #resolve(Nanopub)} asks the query API again at each step instead of
     * answering from a cache that can be a minute old. For the places where the user
     * explicitly asks for current data, such as {@link View#refreshLatestVersion(String)}. The
     * steps are retraced from what the caches hold, without querying anything.
     *
     * @param pinned the nanopublication of the referenced version
     */
    public static void forgetResolution(Nanopub pinned) {
        GovernedVersions.resolve(pinned, FORGETTING);
    }

    private static final Lookups CACHED = new Lookups() {
        @Override
        public ApiResponse query(QueryRef ref) {
            return ApiCache.retrieveResponseSync(ref, false);
        }

        @Override
        public Nanopub nanopub(String npId) {
            return Utils.getAsNanopub(npId);
        }
    };

    // Answers with what the cache holds, however outdated, and marks it for a refresh.
    private static final Lookups FORGETTING = new Lookups() {
        @Override
        public ApiResponse query(QueryRef ref) {
            ApiResponse cached = ApiCache.retrieveStaleResponse(ref);
            ApiCache.clearCache(ref, 0);
            return cached;
        }

        @Override
        public Nanopub nanopub(String npId) {
            return Utils.getAsNanopub(npId);
        }
    };

}
