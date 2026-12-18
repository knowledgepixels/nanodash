package com.knowledgepixels.nanodash;

import com.knowledgepixels.nanodash.component.QueryParamField;
import com.knowledgepixels.nanodash.page.ErrorPage;
import org.eclipse.rdf4j.query.MalformedQueryException;
import org.nanopub.Nanopub;
import org.nanopub.extra.services.GovernedVersions;
import org.nanopub.extra.services.QueryRef;
import org.nanopub.extra.services.QueryTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Represents a GRLC query extracted from a nanopublication.
 * <p>
 * Query parsing (SPARQL, endpoint, label, description, placeholders) is inherited from
 * {@link QueryTemplate} in nanopub-java. This subclass adds Nanodash-specific concerns:
 * an instance cache with the {@link #get} and {@link #load} factory methods, and integration with the
 * {@link QueryParamField} form components used by the query UI.
 */
public class GrlcQuery extends QueryTemplate {

    private static final Logger logger = LoggerFactory.getLogger(GrlcQuery.class);

    private static final Cache<String, GrlcQuery> instanceMap = CacheBuilder.newBuilder()
        .maximumSize(5_000)
        .expireAfterAccess(24, TimeUnit.HOURS)
        .build();

    private static final Pattern ARTIFACT_CODE_PATTERN = Pattern.compile("RA[A-Za-z0-9\\-_]{43}");

    /**
     * Returns a singleton instance of GrlcQuery for the given QueryRef.
     *
     * @param ref the QueryRef object containing the query name
     * @return a GrlcQuery instance
     */
    public static GrlcQuery get(QueryRef ref) {
        return get(ref.getQueryId());
    }

    /**
     * Returns a singleton instance of GrlcQuery for the given query ID, or null if there is
     * no query to be had for it. Use {@link #load(String)} instead where the reason matters,
     * e.g. to tell the user what is wrong with the query.
     *
     * @param id the unique identifier or URI of the query
     * @return a GrlcQuery instance, or null if the query couldn't be loaded
     */
    public static GrlcQuery get(String id) {
        try {
            return load(id);
        } catch (QueryLoadException ex) {
            return null;
        }
    }

    /**
     * Returns a singleton instance of GrlcQuery for the given query ID, reporting why it
     * can't be had when it can't. Queries come from nanopublications that anybody can
     * publish, so failing to load one says something about that nanopublication rather than
     * about Nanodash, and the user is better served by being told what is wrong with it than
     * by a generic error.
     *
     * @param id the unique identifier or URI of the query
     * @return a GrlcQuery instance, never null
     * @throws QueryLoadException if the query cannot be loaded, with a message explaining why
     */
    public static GrlcQuery load(String id) {
        if (id == null || id.isBlank()) {
            throw new QueryLoadException("No query was given to show or run.", ErrorPage.Kind.REQUEST);
        }
        GrlcQuery cached = instanceMap.getIfPresent(id);
        if (cached != null) return cached;
        GrlcQuery q;
        try {
            q = new GrlcQuery(id);
        } catch (Exception ex) {
            // Logged in full here, because what is shown to the user is only the gist of it.
            logger.warn("Could not load query: {}", id, ex);
            throw new QueryLoadException(explainLoadFailure(id, ex), kindOfLoadFailure(id), ex);
        }
        // Cached under the normalized ID, so that the different ways of referring to the same
        // query (URI, ID, containing nanopublication) share one instance.
        cached = instanceMap.getIfPresent(q.getQueryId());
        if (cached != null) return cached;
        instanceMap.put(q.getQueryId(), q);
        return q;
    }

    /**
     * Returns the query that a reference to the given query stands for now: the version its
     * governing space currently vouches for if the query declares space-based governance, and
     * otherwise exactly the query named.
     * <p>
     * This is for the places that refer to a query in order to use it, such as the query of
     * a view. {@link #get(String)} and {@link #load(String)} stay at the version they are
     * asked for, which is what showing or running one specific version needs.
     *
     * @param id the unique identifier or URI of the query
     * @return the query to use, or null if the query named couldn't be loaded
     */
    public static GrlcQuery getGoverned(String id) {
        GrlcQuery pinned = get(id);
        return pinned == null ? null : pinned.getGovernedVersion();
    }

    // Whether this version declares space-based governance, looked up once: it is in the
    // nanopublication, which doesn't change.
    private transient Boolean spaceGoverned;

    /**
     * Whether this query declares space-based governance, i.e. both a version-independent
     * IRI ({@code dct:isVersionOf}) and a governing space ({@code gen:governedBy}) on the
     * query node that its nanopublication embeds. Only such a query is moved to another
     * version by {@link #getGovernedVersion()}.
     *
     * @return true if the query declares both
     */
    public boolean isSpaceGoverned() {
        if (spaceGoverned == null) {
            spaceGoverned = GovernedVersions.findGovernedRef(getNanopub()) != null;
        }
        return spaceGoverned;
    }

    /**
     * Returns the version of this query that its governing space currently vouches for:
     * the newest version of its (version-independent IRI, space) pair by a current member of
     * the space, as {@link CachedGovernedVersions#resolve(Nanopub)} finds it.
     * <p>
     * A query that says nothing about governance is returned as it is, and is in particular
     * <em>not</em> moved along its {@code npx:supersedes} chain. So every query that predates
     * this mechanism is used at exactly the version referred to, as before. A failed lookup,
     * or a version that cannot be loaded as a query, also leaves the reference where it is.
     *
     * @return the governed version, or this query
     */
    public GrlcQuery getGovernedVersion() {
        if (!isSpaceGoverned()) return this;
        try {
            Nanopub pinned = getNanopub();
            GovernedVersions.Resolution resolution = CachedGovernedVersions.resolve(pinned);
            if (resolution == null || resolution.staysAt(pinned.getUri().stringValue())) return this;
            GrlcQuery resolved = get(resolution.versionIri() != null ? resolution.versionIri() : resolution.nanopubId());
            if (resolved != null) return resolved;
            logger.warn("Governed version of query {} could not be loaded as a query: {}", getQueryId(), resolution.nanopubId());
        } catch (Exception ex) {
            logger.error("Error resolving governed version for query: {}", getQueryId(), ex);
        }
        return this;
    }

    /**
     * Puts into plain words why the query with the given ID couldn't be loaded, for showing
     * to the user.
     *
     * @param id the query ID or URI that was asked for
     * @param ex the failure that loading it ran into
     * @return the explanation
     */
    private static String explainLoadFailure(String id, Exception ex) {
        MalformedQueryException sparqlFailure = null;
        if (ex instanceof MalformedQueryException direct) {
            sparqlFailure = direct;
        } else if (ex.getCause() instanceof MalformedQueryException wrapped) {
            sparqlFailure = wrapped;
        }
        if (sparqlFailure != null) {
            String detail = SparqlSyntax.summarize(sparqlFailure.getMessage());
            String characterHint = SparqlSyntax.explainOffendingCharacter(sparqlFailure.getMessage());
            // Who can fix this — the query's author, not the reader — is left to the error
            // page, which says that for every error of this kind (#616).
            return "The SPARQL code of the query '" + id + "' is not valid, so the query can't be shown or run."
                    + (detail == null ? "" : " The SPARQL parser reports: " + detail)
                    + (characterHint == null ? "" : " " + characterHint);
        }
        String detail = ex.getMessage();
        if (detail == null || detail.isBlank()) detail = ex.getClass().getSimpleName();
        return "The query '" + id + "' couldn't be loaded: " + detail;
    }

    /**
     * Whose problem a failed load is: the asking user's when the ID doesn't hold an artifact
     * code at all, so that nothing could have been fetched for it, and the query author's
     * otherwise — the nanopublication that was asked for is then the thing at fault, whether
     * its SPARQL doesn't parse, it holds no query, or it isn't to be had.
     *
     * @param id the query ID or URI that was asked for
     * @return the kind of error to answer with
     */
    private static ErrorPage.Kind kindOfLoadFailure(String id) {
        return ARTIFACT_CODE_PATTERN.matcher(id).find() ? ErrorPage.Kind.CONTENT : ErrorPage.Kind.REQUEST;
    }

    /**
     * Constructs a GrlcQuery by parsing the given query ID or URI, fetching the underlying
     * nanopublication through Nanodash's {@link Utils#getNanopub(String)} (which uses the
     * configured registries and a local cache).
     *
     * @param id the query ID or URI
     * @throws IllegalArgumentException if the ID is invalid or the nanopublication does not
     *                                  contain exactly one query
     */
    private GrlcQuery(String id) {
        super(Utils.getNanopub(extractArtifactCode(id)), id);
    }

    private static String extractArtifactCode(String id) {
        if (id == null) {
            throw new IllegalArgumentException("Null value for query ID");
        }
        Matcher m = ARTIFACT_CODE_PATTERN.matcher(id);
        if (m.find()) {
            return m.group();
        }
        throw new IllegalArgumentException("Not a valid query ID or URI: " + id);
    }

    /**
     * Creates a list of query parameter fields for the placeholders in the query.
     *
     * @param markupId The markup ID for the fields.
     * @return A list of query parameter fields.
     */
    public List<QueryParamField> createParamFields(String markupId) {
        List<QueryParamField> l = new ArrayList<>();
        for (String s : getPlaceholdersList()) {
            // Magic placeholders are bound from the session, not entered by the user.
            if (MagicQueryParams.isMagic(s)) continue;
            l.add(new QueryParamField(markupId, s));
        }
        return l;
    }

    /**
     * Expands the SPARQL query by substituting the user-entered param-field values, plus the
     * session-bound {@linkplain MagicQueryParams magic} placeholders (which are not part of the
     * form fields). This adapts the UI {@link QueryParamField}s into the parameter map of
     * {@link QueryTemplate#expandQuery(Map, boolean)} and expands non-strictly: missing/unset
     * params are not errors but left partially expanded (the placeholder kept for single values,
     * the empty {@code VALUES} block dropped for multi values), as needed for the Yasgui link.
     *
     * <p>Resolves magic values from the current session, so call on the request thread.</p>
     *
     * @param paramFields the list of query parameter fields with user-entered values
     * @return the expanded SPARQL query string
     */
    public String expandQuery(List<QueryParamField> paramFields) {
        Map<String, List<String>> params = new HashMap<>();
        for (QueryParamField f : paramFields) {
            if (f.isSet()) params.put(f.getParamName(), List.of(f.getValues()));
        }
        // Magic placeholders are excluded from the form fields, so fill them from the session here.
        params.putAll(MagicQueryParams.resolve(this));
        return expandQuery(params, false);
    }

    /**
     * Returns true if all mandatory (non-optional) param fields have values set.
     *
     * @param paramFields the list of query parameter fields
     * @return true if all mandatory fields are set
     */
    public static boolean allMandatoryFieldsSet(List<QueryParamField> paramFields) {
        for (QueryParamField f : paramFields) {
            if (!f.isOptional() && !f.isSet()) return false;
        }
        return true;
    }

}
