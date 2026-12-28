package com.knowledgepixels.nanodash.page;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.knowledgepixels.nanodash.SpaceMemberRoleRef;
import com.knowledgepixels.nanodash.Utils;
import com.knowledgepixels.nanodash.View;
import com.knowledgepixels.nanodash.PartDefinition;
import com.knowledgepixels.nanodash.ViewDataFetcher;
import com.knowledgepixels.nanodash.ViewDisplay;
import com.knowledgepixels.nanodash.domain.AbstractResourceWithProfile;
import com.knowledgepixels.nanodash.domain.IndividualAgent;
import com.knowledgepixels.nanodash.domain.MaintainedResource;
import com.knowledgepixels.nanodash.domain.Space;
import com.knowledgepixels.nanodash.domain.User;
import com.knowledgepixels.nanodash.repository.MaintainedResourceRepository;
import com.knowledgepixels.nanodash.repository.SpaceRepository;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.request.handler.resource.ResourceStreamRequestHandler;
import org.apache.wicket.request.http.WebResponse;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.request.resource.ContentDisposition;
import org.apache.wicket.util.resource.AbstractResourceStreamWriter;
import org.eclipse.rdf4j.model.IRI;
import org.eclipse.rdf4j.model.Statement;
import org.eclipse.rdf4j.rio.RDFFormat;
import org.eclipse.rdf4j.rio.RDFWriter;
import org.eclipse.rdf4j.rio.Rio;
import org.nanopub.Nanopub;
import org.nanopub.NanopubUtils;
import org.nanopub.NanopubWithNs;
import org.nanopub.extra.services.ApiResponse;
import org.nanopub.extra.services.ApiResponseEntry;
import org.nanopub.extra.services.QueryRef;
import org.nanopub.extra.setting.IntroNanopub;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.OutputStream;
import java.util.*;

/**
 * Page that serves a bulk RDF download of all nanopublications shown on a given page.
 * Supports TriG, TriX, JSON-LD, and N-Quads formats.
 *
 * Parameters:
 * - type: "user", "space", "resource", or "part"
 * - id: the resource identifier
 * - context: (required for type=part) the context resource ID
 * - format: "trig" (default), "trix", "jsonld", or "nq"
 *
 * NOTE: Currently limited to a maximum of 1000 nanopubs. Pagination is not yet implemented.
 */
public class DownloadRdfPage extends WebPage {

    private static final Logger logger = LoggerFactory.getLogger(DownloadRdfPage.class);

    public static final String MOUNT_PATH = "/download-rdf";

    /**
     * Maximum number of nanopubs to include in a single download.
     * TODO: Implement pagination or streaming for larger downloads.
     */
    private static final int MAX_NANOPUBS = 1000;

    private static final Map<String, RDFFormat> FORMAT_MAP = Map.of(
            "trig", RDFFormat.TRIG,
            "trix", RDFFormat.TRIX,
            "jsonld", RDFFormat.JSONLD,
            "nq", RDFFormat.NQUADS,
            "turtle", RDFFormat.TURTLE,
            "nt", RDFFormat.NTRIPLES,
            "rdfxml", RDFFormat.RDFXML
    );

    private static final Map<String, String> EXTENSION_MAP = Map.of(
            "trig", ".trig",
            "trix", ".xml",
            "jsonld", ".jsonld",
            "nq", ".nq",
            "turtle", ".ttl",
            "nt", ".nt",
            "rdfxml", ".rdf"
    );

    public DownloadRdfPage(final PageParameters parameters) {
        super(parameters);

        String type = parameters.get("type").toString();
        String id = parameters.get("id").toString();
        String format = parameters.get("format").toString("trig");
        boolean asText = !parameters.get("txt").isNull();
        boolean assertionsOnly = !parameters.get("assertions").isNull();

        if (type == null) {
            throw new IllegalArgumentException("Parameter 'type' is required");
        }
        if (id == null && !"list".equals(type)) {
            throw new IllegalArgumentException("Parameter 'id' is required for type: " + type);
        }

        RDFFormat rdfFormat = FORMAT_MAP.get(format);
        if (rdfFormat == null) {
            throw new IllegalArgumentException("Unsupported format: " + format);
        }

        // Resolve the resource and collect nanopubs
        List<Nanopub> nanopubs = collectNanopubs(type, id, parameters);

        if (nanopubs.size() >= MAX_NANOPUBS) {
            logger.warn("Download for {} {} reached the maximum of {} nanopubs. Results may be incomplete.",
                    type, id, MAX_NANOPUBS);
        }

        logger.info("Serving RDF download: {} nanopubs in {} format ({}) for {} {}",
                nanopubs.size(), format, assertionsOnly ? "assertions only" : "full", type, id);

        // Build filename from the resource label or ID
        String extension = EXTENSION_MAP.get(format) + (asText ? ".txt" : "");
        String prefix = assertionsOnly ? "assertions_" : "";
        String filename;
        if (id != null) {
            String safeId = id.replaceAll("[^a-zA-Z0-9_-]", "_");
            if (safeId.length() > 60) safeId = safeId.substring(safeId.length() - 60);
            filename = prefix + type + "_" + safeId + extension;
        } else {
            filename = prefix + type + extension;
        }

        // When txt parameter is present, serve as text/plain so it always displays in browser
        String contentType = asText ? "text/plain; charset=utf-8" : rdfFormat.getDefaultMIMEType() + "; charset=utf-8";

        AbstractResourceStreamWriter stream = new AbstractResourceStreamWriter() {
            @Override
            public void write(OutputStream output) throws IOException {
                if (assertionsOnly) {
                    writeAssertions(output, nanopubs, rdfFormat);
                } else if (rdfFormat == RDFFormat.JSONLD) {
                    writeJsonLdArray(output, nanopubs);
                } else {
                    for (Nanopub np : nanopubs) {
                        try {
                            NanopubUtils.writeToStream(np, output, rdfFormat);
                            output.write('\n');
                        } catch (Exception ex) {
                            if (ex.toString().contains("ClientAbortException") || ex.toString().contains("Broken pipe")) {
                                logger.debug("Client disconnected during RDF download");
                                break;
                            }
                            logger.error("Error serializing nanopub {}: {}", np.getUri(), ex.getMessage());
                        }
                    }
                }
            }

            @Override
            public String getContentType() {
                return contentType;
            }
        };

        // Downloaded RDF is not a page: this is served without markup, so
        // a robots meta tag could never reach a crawler (issue #804).
        if (getResponse() instanceof WebResponse webResponse) {
            webResponse.setHeader("X-Robots-Tag", "noindex");
            // The content is made from nanopublications, which anybody can publish, and it is
            // shown in the browser under the address of this site. So it is to be taken as
            // the type it is declared with, and as a document on its own: the sandbox lets it
            // be viewed, but run no script and reach nothing of this site as the user.
            webResponse.setHeader("X-Content-Type-Options", "nosniff");
            webResponse.setHeader("Content-Security-Policy", "sandbox");
        }

        ResourceStreamRequestHandler handler = new ResourceStreamRequestHandler(stream, filename);
        handler.setContentDisposition(ContentDisposition.INLINE);
        handler.setCacheDuration(java.time.Duration.ZERO);
        getRequestCycle().scheduleRequestHandlerAfterCurrent(handler);
    }

    /**
     * Collects all nanopubs for the given page type and resource.
     * Includes declarations, approved intros, roles, role assignments, and view query results.
     * Does not include the view display definition nanopubs themselves.
     */
    private List<Nanopub> collectNanopubs(String type, String id, PageParameters parameters) {
        Map<String, Nanopub> collected = new LinkedHashMap<>();

        AbstractResourceWithProfile resource;
        String partId = null;
        Set<IRI> partClasses = null;
        String nanopubRef = null;
        int definitionRank = Integer.MAX_VALUE;

        switch (type) {
            case "user" -> {
                resource = IndividualAgent.get(id);
                if (resource == null) {
                    throw new IllegalArgumentException("User not found: " + id);
                }
                collectUserNanopubs(collected, id);
            }
            case "space" -> {
                resource = SpaceRepository.get().findById(id);
                if (resource == null) {
                    throw new IllegalArgumentException("Space not found: " + id);
                }
                // Space-specific data is waited for inside collectSpaceNanopubs via
                // space.getUsers() which calls ensureInitialized() and blocks until ready.
                collectSpaceNanopubs(collected, (Space) resource);
            }
            case "resource" -> {
                resource = MaintainedResourceRepository.get().findById(id);
                if (resource == null) {
                    throw new IllegalArgumentException("Resource not found: " + id);
                }
                collectResourceNanopubs(collected, (MaintainedResource) resource);
            }
            case "part" -> {
                String contextId = parameters.get("context").toString();
                if (contextId == null) {
                    throw new IllegalArgumentException("Parameter 'context' is required for type=part");
                }
                resource = ViewDataFetcher.resolveContextResource(contextId);
                partId = id;
                // One resolution for the classes, the nanopub and its signer's rank, so the
                // download holds what the part page shows (see PartDefinition). Among displays
                // fetched here, like those the view results are collected from below: the ones
                // the resource has loaded may not be there yet for this request.
                PartDefinition definition = PartDefinition.resolve(id, contextId, resource, resource.fetchViewDisplaysSync());
                partClasses = PartDefinition.classesOf(definition.nanopub(), id);
                nanopubRef = definition.nanopubRef();
                definitionRank = definition.signerRank();
                // Include the part definition nanopub
                if (definition.exists()) {
                    fetchAndAdd(collected, definition.nanopubId());
                }
            }
            case "list" -> {
                collectListNanopubs(collected, parameters);
                return new ArrayList<>(collected.values());
            }
            case "np" -> {
                fetchAndAdd(collected, id);
                return new ArrayList<>(collected.values());
            }
            default -> throw new IllegalArgumentException("Unknown type: " + type);
        }

        // Collect nanopubs from view query results (but not the view display definitions themselves)
        collectViewQueryResults(collected, resource, partId, partClasses, nanopubRef, definitionRank);

        return new ArrayList<>(collected.values());
    }

    /**
     * Collects all approved introduction nanopubs for a user.
     */
    private void collectUserNanopubs(Map<String, Nanopub> collected, String id) {
        IRI userIri = Utils.vf.createIRI(id);
        for (IntroNanopub intro : User.getIntroNanopubs(userIri)) {
            if (collected.size() >= MAX_NANOPUBS) break;
            if (User.isApproved(intro)) {
                addNanopub(collected, intro.getNanopub());
            }
        }
    }

    /**
     * Collects nanopubs for a space: declaration, role definitions, user role assignments,
     * sub-space declarations, and maintained resource declarations.
     */
    private void collectSpaceNanopubs(Map<String, Nanopub> collected, Space space) {
        // Space declaration
        if (space.getNanopub() != null) {
            addNanopub(collected, space.getNanopub());
        }

        // Ensure space data is loaded (getUsers calls ensureInitialized which blocks until ready)
        List<IRI> users = space.getUsers();

        // Role definition nanopubs (must be accessed after ensureInitialized)
        for (SpaceMemberRoleRef roleRef : space.getRoles()) {
            if (collected.size() >= MAX_NANOPUBS) break;
            fetchAndAdd(collected, roleRef.getNanopubUri());
        }

        // User role assignment nanopubs
        for (IRI userId : users) {
            if (collected.size() >= MAX_NANOPUBS) break;
            for (SpaceMemberRoleRef memberRole : space.getMemberRoles(userId)) {
                if (collected.size() >= MAX_NANOPUBS) break;
                fetchAndAdd(collected, memberRole.getNanopubUri());
            }
        }

        // Sub-space declarations
        for (Space subspace : SpaceRepository.get().findSubspaces(space)) {
            if (collected.size() >= MAX_NANOPUBS) break;
            if (subspace.getNanopub() != null) {
                addNanopub(collected, subspace.getNanopub());
            }
        }

        // Maintained resource declarations
        for (MaintainedResource resource : MaintainedResourceRepository.get().findResourcesBySpace(space)) {
            if (collected.size() >= MAX_NANOPUBS) break;
            if (resource.getNanopub() != null) {
                addNanopub(collected, resource.getNanopub());
            }
        }
    }

    /**
     * Collects the declaration nanopub for a maintained resource.
     */
    private void collectResourceNanopubs(Map<String, Nanopub> collected, MaintainedResource resource) {
        if (resource.getNanopub() != null) {
            addNanopub(collected, resource.getNanopub());
        }
    }

    /**
     * Collects nanopubs from the filtered nanopublication list (mirrors ListPage query logic).
     */
    private void collectListNanopubs(Map<String, Nanopub> collected, PageParameters parameters) {
        Multimap<String, String> queryParams = ArrayListMultimap.create();

        String typeParam = parameters.get("filtertype").toString();
        if (typeParam != null) {
            queryParams.put("types", typeParam);
        }

        String userIdParam = parameters.get("userid").toString();
        if (userIdParam != null) {
            IRI userIri = Utils.vf.createIRI(userIdParam);
            for (String pubkey : User.getPubkeyhashes(userIri, null)) {
                queryParams.put("np_pubkeys", pubkey);
            }
        }

        String startTime = parameters.get("starttime").toString();
        if (startTime != null) {
            queryParams.put("np_starttime", startTime);
        }

        String endTime = parameters.get("endtime").toString();
        if (endTime != null) {
            queryParams.put("np_endtime", endTime);
        }

        View filteredNanopubsView = View.get("https://w3id.org/np/RAAxsnXxYLev1_STgHnb2Y-oNRE3DRERXXDoJbELHSnzA/filtered-nanopubs-view");
        QueryRef queryRef = new QueryRef(filteredNanopubsView.getQuery().getQueryId(), queryParams);

        ApiResponse response = ViewDataFetcher.retrieveResponseWithWait(queryRef);
        if (response == null) return;

        for (ApiResponseEntry entry : response.getData()) {
            if (collected.size() >= MAX_NANOPUBS) break;
            String npUri = entry.get("np");
            if (npUri != null) {
                fetchAndAdd(collected, npUri);
            }
        }
    }

    /**
     * Executes view display queries and collects nanopubs from results.
     * Does not include the view display definition nanopubs themselves.
     * Fetches view displays directly from the API to avoid depending on async state.
     */
    private void collectViewQueryResults(Map<String, Nanopub> collected, AbstractResourceWithProfile resource,
            String partId, Set<IRI> partClasses, String nanopubRef, int definitionRank) {
        List<ViewDisplay> viewDisplays = resource.fetchViewDisplaysSync(partId, partClasses, definitionRank);

        String targetId = partId != null ? partId : resource.getId();
        String targetNpId = nanopubRef != null ? nanopubRef : resource.getNanopubId();

        for (ViewDisplay vd : viewDisplays) {
            if (collected.size() >= MAX_NANOPUBS) break;

            // Build query parameters (mirrors ViewList logic)
            QueryRef queryRef = ViewDataFetcher.buildQueryRef(vd, resource, targetId, targetNpId);
            if (queryRef == null) continue;

            // Retrieve synchronously, retrying while another thread is fetching the same query
            try {
                ApiResponse response = ViewDataFetcher.retrieveResponseWithWait(queryRef);
                if (response == null) continue;

                for (ApiResponseEntry entry : response.getData()) {
                    if (collected.size() >= MAX_NANOPUBS) break;

                    // Single-valued "np" column
                    String npUri = entry.get("np");
                    if (npUri != null) {
                        fetchAndAdd(collected, npUri);
                    }

                    // Multi-valued "np_multi_iri" column (space-separated URIs)
                    String npMulti = entry.get("np_multi_iri");
                    if (npMulti != null) {
                        for (String uri : npMulti.split("\\s+")) {
                            if (collected.size() >= MAX_NANOPUBS) break;
                            if (!uri.isBlank()) {
                                fetchAndAdd(collected, uri);
                            }
                        }
                    }
                }
            } catch (Exception ex) {
                logger.error("Error executing query for view display {}: {}", vd.getId(), ex.getMessage());
            }
        }
    }

    /**
     * Writes multiple nanopubs as a JSON array of JSON-LD objects.
     */
    private void writeJsonLdArray(OutputStream output, List<Nanopub> nanopubs) throws IOException {
        output.write('[');
        output.write('\n');
        boolean first = true;
        for (Nanopub np : nanopubs) {
            try {
                if (!first) {
                    output.write(',');
                    output.write('\n');
                }
                NanopubUtils.writeToStream(np, output, RDFFormat.JSONLD);
                first = false;
            } catch (Exception ex) {
                if (ex.toString().contains("ClientAbortException") || ex.toString().contains("Broken pipe")) {
                    logger.debug("Client disconnected during JSON-LD download");
                    break;
                }
                logger.error("Error serializing nanopub {}: {}", np.getUri(), ex.getMessage());
            }
        }
        output.write('\n');
        output.write(']');
        output.write('\n');
    }

    /**
     * Writes only the assertion statements from all nanopubs as a single RDF document.
     * Collects all used IRIs first, then declares only the matching namespace prefixes.
     */
    private void writeAssertions(OutputStream output, List<Nanopub> nanopubs, RDFFormat format) throws IOException {
        // Collect all available namespace prefixes from default + nanopub-specific
        Map<String, String> allNamespaces = new LinkedHashMap<>();
        for (var entry : NanopubUtils.getDefaultNamespaces()) {
            allNamespaces.put(entry.getLeft(), entry.getRight());
        }
        for (Nanopub np : nanopubs) {
            if (np instanceof NanopubWithNs npNs) {
                npNs.getNs().forEach((prefix, ns) -> {
                    // Skip nanopub-internal prefixes (they refer to the nanopub's own URI space)
                    if (!"this".equals(prefix) && !"sub".equals(prefix)) {
                        allNamespaces.put(prefix, ns);
                    }
                });
            }
        }

        // First pass: collect all IRIs used across all assertions
        Set<String> usedIris = new HashSet<>();
        for (Nanopub np : nanopubs) {
            for (Statement st : np.getAssertion()) {
                collectIris(usedIris, st);
            }
        }

        RDFWriter writer = Rio.createWriter(format, output);
        writer.startRDF();

        // Declare only namespaces that match at least one used IRI
        for (var entry : allNamespaces.entrySet()) {
            String ns = entry.getValue();
            for (String iri : usedIris) {
                if (iri.startsWith(ns)) {
                    writer.handleNamespace(entry.getKey(), ns);
                    break;
                }
            }
        }

        // Second pass: write all assertion statements
        for (Nanopub np : nanopubs) {
            for (Statement st : np.getAssertion()) {
                writer.handleStatement(st);
            }
        }
        writer.endRDF();
    }

    private void collectIris(Set<String> iris, Statement st) {
        if (st.getSubject() instanceof IRI iri) iris.add(iri.stringValue());
        iris.add(st.getPredicate().stringValue());
        if (st.getObject() instanceof IRI iri) iris.add(iri.stringValue());
    }

    private void addNanopub(Map<String, Nanopub> collected, Nanopub np) {
        String uri = np.getUri().stringValue();
        if (!collected.containsKey(uri)) {
            collected.put(uri, np);
        }
    }

    private void fetchAndAdd(Map<String, Nanopub> collected, String npUri) {
        Nanopub np = Utils.getAsNanopub(npUri);
        if (np != null) {
            addNanopub(collected, np);
        }
    }


}
