package com.knowledgepixels.nanodash.page;

import com.knowledgepixels.nanodash.CachedGovernedVersions;
import com.knowledgepixels.nanodash.GrlcQuery;
import com.knowledgepixels.nanodash.Utils;
import com.knowledgepixels.nanodash.WicketApplication;
import com.knowledgepixels.nanodash.utils.TestUtils;
import com.knowledgepixels.nanodash.vocabulary.KPXL_TERMS;
import com.google.common.cache.Cache;
import org.apache.wicket.RestartResponseException;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.util.tester.WicketTester;
import org.eclipse.rdf4j.model.IRI;
import org.eclipse.rdf4j.model.vocabulary.DCTERMS;
import org.eclipse.rdf4j.model.vocabulary.RDF;
import org.eclipse.rdf4j.model.vocabulary.RDFS;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.nanopub.MalformedNanopubException;
import org.nanopub.Nanopub;
import org.nanopub.NanopubAlreadyFinalizedException;
import org.nanopub.NanopubCreator;
import org.nanopub.extra.services.GovernedVersions;
import org.nanopub.vocabulary.KPXL_GRLC;
import org.nanopub.vocabulary.NPX;

import static org.eclipse.rdf4j.model.util.Values.iri;
import static org.eclipse.rdf4j.model.util.Values.literal;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

class QueryPageTest {

    private static final String NANOPUB_URI = "https://w3id.org/np/RA6T-YLqLnYd5XfnqR9PaGUjCzudvHdYjcG4GvOc7fdpA";

    private WicketTester tester;

    private static final String V1_ID = "RA" + "1".repeat(43);
    private static final String V2_ID = "RA" + "2".repeat(43);
    private static final String V1_URI = "https://w3id.org/np/" + V1_ID;
    private static final String V2_URI = "https://w3id.org/np/" + V2_ID;

    @BeforeEach
    void setUp() {
        tester = new WicketTester(new WicketApplication());
    }

    @AfterEach
    void tearDown() throws NoSuchFieldException, IllegalAccessException {
        var field = GrlcQuery.class.getDeclaredField("instanceMap");
        field.setAccessible(true);
        ((Cache<?, ?>) field.get(null)).invalidateAll();
    }

    // A query whose SPARQL doesn't parse used to take this page down with a
    // NullPointerException; it now says what is wrong with the query instead (#284).
    @Test
    void malformedSparqlForwardsToErrorPageWithDetails() throws MalformedNanopubException, NanopubAlreadyFinalizedException {
        NanopubCreator creator = TestUtils.getNanopubCreator(NANOPUB_URI);
        IRI queryUri = iri(NANOPUB_URI + "/get-things");
        creator.addAssertionStatement(queryUri, RDF.TYPE, KPXL_GRLC.GRLC_QUERY);
        // A non-breaking space where a plain space belongs: invisible, and rejected by the
        // SPARQL parser.
        creator.addAssertionStatement(queryUri, KPXL_GRLC.SPARQL, literal("select ?thing where { ?thing ?p\u00A0?o }"));
        creator.addAssertionStatement(queryUri, KPXL_GRLC.ENDPOINT, iri("https://w3id.org/np/l/nanopub-query-1.1/repo/full"));
        TestUtils.fillProvenanceGraph(creator);
        TestUtils.fillPubInfoGraph(creator);
        Nanopub nanopub = creator.finalizeNanopub();

        try (MockedStatic<Utils> utilsMock = mockStatic(Utils.class)) {
            utilsMock.when(() -> Utils.getNanopub(any())).thenReturn(nanopub);

            RestartResponseException ex = assertThrows(RestartResponseException.class,
                    () -> new QueryPage(new PageParameters().add("id", NANOPUB_URI)));
            assertEquals(ErrorPage.class, TestUtils.forwardedPageClass(ex));
            String message = TestUtils.forwardedPageParameters(ex).get(ErrorPage.MESSAGE_PARAM).toString();
            assertTrue(message.contains("NO-BREAK SPACE"), message);
            // Only the query's author can publish a corrected version, and the error page
            // is told as much so it can say so (#616).
            assertEquals(ErrorPage.Kind.CONTENT.getParamValue(),
                    TestUtils.forwardedPageParameters(ex).get(ErrorPage.KIND_PARAM).toString());
        }
    }

    // Asking for a query without saying which one is a request that can't be answered, but it
    // shouldn't take the page down either (#284).
    @Test
    void missingQueryIdForwardsToErrorPage() {
        RestartResponseException ex = assertThrows(RestartResponseException.class,
                () -> new QueryPage(new PageParameters()));
        assertEquals(ErrorPage.class, TestUtils.forwardedPageClass(ex));
        // Nothing was published wrongly here; the request itself is what can be corrected (#616).
        assertEquals(ErrorPage.Kind.REQUEST.getParamValue(),
                TestUtils.forwardedPageParameters(ex).get(ErrorPage.KIND_PARAM).toString());
    }

    private static Nanopub governedQuery(String npUri) throws MalformedNanopubException, NanopubAlreadyFinalizedException {
        NanopubCreator creator = TestUtils.getNanopubCreator(npUri);
        IRI queryUri = iri(npUri + "/get-things");
        creator.addAssertionStatement(queryUri, RDF.TYPE, KPXL_GRLC.GRLC_QUERY);
        creator.addAssertionStatement(queryUri, RDFS.LABEL, literal("Get things"));
        creator.addAssertionStatement(queryUri, DCTERMS.DESCRIPTION, literal("Returns things."));
        creator.addAssertionStatement(queryUri, KPXL_GRLC.SPARQL, literal("select ?thing where { ?thing ?p ?o }"));
        creator.addAssertionStatement(queryUri, KPXL_GRLC.ENDPOINT, iri("https://w3id.org/np/l/nanopub-query-1.1/repo/full"));
        creator.addAssertionStatement(queryUri, DCTERMS.IS_VERSION_OF, iri(V1_URI + "/query"));
        creator.addAssertionStatement(queryUri, KPXL_TERMS.GOVERNED_BY, iri("https://w3id.org/spaces/example"));
        TestUtils.fillProvenanceGraph(creator);
        TestUtils.fillPubInfoGraph(creator);
        creator.addPubinfoStatement(NPX.EMBEDS, queryUri);
        return creator.finalizeNanopub();
    }

    // The page shows the version it is asked for, and points to the version that the
    // governing space of the query has moved on to.
    @Test
    void governedQueryPointsToItsNewerVersion() throws MalformedNanopubException, NanopubAlreadyFinalizedException {
        Nanopub v1 = governedQuery(V1_URI);
        Nanopub v2 = governedQuery(V2_URI);
        try (MockedStatic<Utils> utilsMock = mockStatic(Utils.class, CALLS_REAL_METHODS);
             MockedStatic<CachedGovernedVersions> versions = mockStatic(CachedGovernedVersions.class)) {
            utilsMock.when(() -> Utils.getNanopub(V1_ID)).thenReturn(v1);
            utilsMock.when(() -> Utils.getNanopub(V2_ID)).thenReturn(v2);
            versions.when(() -> CachedGovernedVersions.resolve(v1))
                    .thenReturn(new GovernedVersions.Resolution(V2_URI, V2_URI + "/get-things"));
            versions.when(() -> CachedGovernedVersions.resolve(v2))
                    .thenReturn(new GovernedVersions.Resolution(V2_URI, V2_URI + "/get-things"));

            tester.startPage(QueryPage.class, new PageParameters().add("id", V1_ID + "/get-things"));
            tester.assertRenderedPage(QueryPage.class);
            tester.assertVisible("newerversion");
            tester.assertContains("query\\?id=" + V2_ID + "/get-things\">newer version");

            tester.startPage(QueryPage.class, new PageParameters().add("id", V2_ID + "/get-things"));
            tester.assertRenderedPage(QueryPage.class);
            tester.assertInvisible("newerversion");
        }
    }

}
