package com.knowledgepixels.nanodash.page;

import com.knowledgepixels.nanodash.WicketApplication;
import org.apache.wicket.util.tester.WicketTester;
import org.eclipse.rdf4j.model.vocabulary.DCTERMS;
import org.eclipse.rdf4j.model.vocabulary.RDFS;
import org.eclipse.rdf4j.model.vocabulary.SKOS;
import org.eclipse.rdf4j.rio.RDFFormat;
import org.junit.jupiter.api.Test;
import org.nanopub.Nanopub;
import org.nanopub.NanopubImpl;

import java.io.File;

import static org.eclipse.rdf4j.model.util.Values.iri;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExplorePageTest {

    // A request that lost its id -- a stale link, or an Ajax call to a page that is no longer
    // in the page store -- used to fail as a server error, which left the status line and the
    // other lazy-loaded panels spinning forever.
    @Test
    void anExploreRequestWithoutAnIdIsRejected() {
        WicketTester tester = new WicketTester(new WicketApplication());
        tester.executeUrl("." + ExplorePage.MOUNT_PATH);
        assertEquals(400, tester.getLastResponse().getStatus(),
                "an explore URL without an 'id' parameter should be rejected, not fail as a server error");
    }

    // w3id.org forwards https://w3id.org/np/RA…/declaration as id=RA…/declaration. Requiring
    // the bare artifact code turned every visit to a nanopublication sub-IRI into a 400.
    @Test
    void aNanopublicationSubIriInTheFormW3idForwardsIsExplorable() {
        String code = "RALH6uamETQaXYDGTeFNjIRu-l0TIF1GZD-hR8DNDuLHU";
        assertTrue(ExplorePage.isExplorableId(code + "/declaration"));
        assertTrue(ExplorePage.isExplorableId(code));
        assertTrue(ExplorePage.isExplorableId("https://w3id.org/np/" + code + "/declaration"));
    }

    @Test
    void bareStringsAreNotExplorable() {
        assertFalse(ExplorePage.isExplorableId("download-rdf"));
        assertFalse(ExplorePage.isExplorableId("RAtooShort/declaration"));
        assertFalse(ExplorePage.isExplorableId(null));
    }

    @Test
    void membershipIsDeclaredByPartVersionAndSchemeRelations() {
        assertTrue(ExplorePage.declaresMembership(DCTERMS.IS_PART_OF));
        assertTrue(ExplorePage.declaresMembership(DCTERMS.IS_VERSION_OF));
        assertTrue(ExplorePage.declaresMembership(SKOS.IN_SCHEME));
    }

    // Hundreds of term definitions were published with dct:partOf, a term DCMI never defined,
    // and nanopublications can't be edited: a reader that only accepts dct:isPartOf would stop
    // recognising every one of them (#511).
    @Test
    void membershipIsAlsoDeclaredByTheLegacyPartOfSpelling() {
        assertTrue(ExplorePage.declaresMembership(iri("http://purl.org/dc/terms/partOf")));
    }

    @Test
    void unrelatedPredicatesDeclareNoMembership() {
        assertFalse(ExplorePage.declaresMembership(RDFS.LABEL));
        // The inverse direction says the subject is the whole, not the part.
        assertFalse(ExplorePage.declaresMembership(DCTERMS.HAS_PART));
        // A real property of another vocabulary that only looks like the legacy one.
        assertFalse(ExplorePage.declaresMembership(iri("http://purl.org/vocab/frbr/core#partOf")));
    }

    // A template can mint an IRI outside the nanopublication's namespace that ends in its
    // artifact code (https://w3id.org/iadopt/variable/~~ARTIFACTCODE~~). Such an IRI resolves
    // to the nanopublication by that code, yet names the variable it introduces, which later
    // versions keep: it has to be shown as that thing, not as the nanopublication.
    @Test
    void anIriEndingInTheArtifactCodeNamesTheThingTheNanopublicationIntroduces() throws Exception {
        Nanopub np = new NanopubImpl(new File("src/test/resources/iadopt-variable.trig"), RDFFormat.TRIG);
        String code = "RAAaezm_ikn5ufckdZktsx_qPyA4-tW0vbsXnuz9vQyMg";
        assertTrue(ExplorePage.isMintedIn(np, "https://w3id.org/iadopt/variable/" + code));
        assertFalse(ExplorePage.isMintedIn(np, "https://w3id.org/np/" + code),
                "the nanopublication's own IRI names the nanopublication");
        assertFalse(ExplorePage.isMintedIn(np, "http://purl.org/np/" + code),
                "another spelling of the nanopublication's IRI names the nanopublication too");
        assertFalse(ExplorePage.isMintedIn(np, "https://example.org/" + code),
                "an IRI the nanopublication doesn't introduce is not a thing minted in it");
    }

}
