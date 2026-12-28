package com.knowledgepixels.nanodash;

import com.knowledgepixels.nanodash.utils.TestUtils;
import jakarta.xml.bind.DatatypeConverter;
import org.eclipse.rdf4j.model.IRI;
import org.eclipse.rdf4j.model.vocabulary.RDF;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.nanopub.MalformedNanopubException;
import org.nanopub.Nanopub;
import org.nanopub.NanopubCreator;
import org.nanopub.NanopubImpl;
import org.nanopub.extra.security.MalformedCryptoElementException;
import org.nanopub.extra.security.SignatureUtils;
import org.nanopub.testsuite.NanopubTestSuite;
import org.nanopub.testsuite.TestSuiteCategory;
import org.nanopub.vocabulary.NPX;

import java.io.File;
import java.io.IOException;
import java.util.Calendar;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockStatic;

class NanopubElementTest {

    /**
     * The published "Get participation links" query. It lives in the nanopub test suite rather
     * than in this repository, so that the fixture is shared with the other implementations
     * instead of being copied into each of them (#620).
     */
    private static final String QUERY_CODE = "RA6T-YLqLnYd5XfnqR9PaGUjCzudvHdYjcG4GvOc7fdpA";

    private final File np = NanopubTestSuite.getLatest()
            .getByArtifactCode(QUERY_CODE, TestSuiteCategory.VALID)
            .orElseThrow(() -> new IllegalStateException("Not in the nanopub test suite: " + QUERY_CODE))
            .toFile();

    @Test
    void getWithURI() throws MalformedNanopubException, IOException {
        try (MockedStatic<Utils> utilsMockedStatic = mockStatic(Utils.class)) {
            utilsMockedStatic.when(() -> Utils.getNanopub(any())).thenReturn(new NanopubImpl(np));
            NanopubElement nanopubElement = NanopubElement.get(TestUtils.NANOPUB_URI);
            assertNotNull(nanopubElement);
        }
    }

    /*@Test
    void getWithURIAndNullNanopub() {
        try (MockedStatic<Utils> utilsMockedStatic = mockStatic(Utils.class)) {
            utilsMockedStatic.when(() -> Utils.getNanopub(any())).thenReturn(null);
            assertThrows(IllegalArgumentException.class, () -> NanopubElement.get(TestUtils.NANOPUB_URI));
        }
    }*/

    @Test
    void getWithValidNanopub() throws MalformedNanopubException, IOException {
        NanopubImpl nanopub = new NanopubImpl(np);
        NanopubElement nanopubElement = NanopubElement.get(nanopub);
        assertNotNull(nanopubElement);
    }

    /**
     * The elements are shared by everybody, under the URI of their nanopublication. A
     * nanopublication whose content matches the hash in its URI can be shared that way; one
     * that merely claims a URI cannot, or it would be shown in place of the real one.
     */
    @Test
    void onlyAVerifiedNanopubIsShared() throws Exception {
        NanopubImpl genuine = new NanopubImpl(np);
        assertSame(NanopubElement.get(genuine), NanopubElement.get(genuine));
        assertFalse(NanopubElement.get(genuine).isUnverified());

        Nanopub unverified = TestUtils.createNanopub("https://w3id.org/np/RAnotthehashofthisnanopubnotthehashofthisnan");
        assertNotSame(NanopubElement.get(unverified), NanopubElement.get(unverified));
    }

    /**
     * A nanopublication that came in with a request, claiming the URI of a published one,
     * with other content.
     */
    @Test
    void anUnverifiedNanopubDoesNotReplaceTheGenuineOne() throws Exception {
        NanopubImpl genuine = new NanopubImpl(np);
        String uri = genuine.getUri().stringValue();
        NanopubElement genuineElement = NanopubElement.get(genuine);

        Nanopub forged = TestUtils.createNanopub(uri);
        NanopubElement forgedElement = NanopubElement.forUnverified(forged);
        assertTrue(forgedElement.isUnverified());
        assertEquals(forged, forgedElement.getNanopub());
        assertNotSame(forgedElement, NanopubElement.forUnverified(forged));

        assertSame(genuineElement, NanopubElement.get(genuine));
        assertSame(genuineElement, NanopubElement.get(forged), "the shared element for a URI stays the genuine one");
        try (MockedStatic<Utils> utilsMockedStatic = mockStatic(Utils.class)) {
            // Not asked: the element is in the cache.
            utilsMockedStatic.when(() -> Utils.getNanopub(any())).thenReturn(forged);
            assertEquals(genuine, NanopubElement.get(uri).getNanopub());
        }
    }

    @Test
    void getWithNullNanopub() {
        Nanopub nanopub = null;
        assertThrows(IllegalArgumentException.class, () -> NanopubElement.get(nanopub));
    }

    @Test
    void getNanopub() throws MalformedNanopubException, IOException {
        NanopubImpl nanopub = new NanopubImpl(np);
        NanopubElement nanopubElement = NanopubElement.get(nanopub);
        assertEquals(nanopub, nanopubElement.getNanopub());
    }

    @Test
    void getUri() throws MalformedNanopubException, IOException {
        NanopubImpl nanopub = new NanopubImpl(np);
        NanopubElement nanopubElement = NanopubElement.get(nanopub);
        assertEquals(nanopub.getUri().stringValue(), nanopubElement.getUri());
    }

    @Test
    void getLabel() throws MalformedNanopubException, IOException {
        String nanopubLabel = "Get participation links";
        NanopubImpl nanopub = new NanopubImpl(np);
        NanopubElement nanopubElement = NanopubElement.get(nanopub);
        String label = nanopubElement.getLabel();
        assertEquals(nanopubLabel, label);

        // Call getLabel again to test caching
        String cachedLabel = nanopubElement.getLabel();
        assertEquals(label, cachedLabel);
    }

    @Test
    void getCreationTime() throws MalformedNanopubException, IOException {
        Calendar nanopubCreationTime = DatatypeConverter.parseDateTime("2025-06-03T10:39:46.322Z");
        NanopubImpl nanopub = new NanopubImpl(np);
        NanopubElement nanopubElement = NanopubElement.get(nanopub);
        Calendar creationTime = nanopubElement.getCreationTime();
        assertEquals(nanopubCreationTime, creationTime);

        // Call getCreationTime again to test caching
        Calendar cachedCreationTime = nanopubElement.getCreationTime();
        assertEquals(creationTime, cachedCreationTime);
    }

    @Test
    void seemsToHaveSignature() throws MalformedNanopubException, IOException {
        NanopubImpl nanopub = new NanopubImpl(np);
        NanopubElement nanopubElement = NanopubElement.get(nanopub);
        boolean seemsToHaveSignature = nanopubElement.seemsToHaveSignature();
        assertTrue(seemsToHaveSignature);

        // Call seemsToHaveSignature again to test caching
        boolean cachedSeemsToHaveSignature = nanopubElement.seemsToHaveSignature();
        assertTrue(cachedSeemsToHaveSignature);
    }

    @Test
    void getPubkey() throws MalformedNanopubException, IOException, MalformedCryptoElementException {
        NanopubImpl nanopub = new NanopubImpl(np);
        NanopubElement nanopubElement = NanopubElement.get(nanopub);
        String pubkey = nanopubElement.getPubkey();
        assertEquals(SignatureUtils.getSignatureElement(nanopub).getPublicKeyString(), pubkey);
    }

    @Test
    void getPubkeyHash() throws MalformedCryptoElementException, MalformedNanopubException, IOException {
        NanopubImpl nanopub = new NanopubImpl(np);
        NanopubElement nanopubElement = NanopubElement.get(nanopub);
        String pubkey = SignatureUtils.getSignatureElement(nanopub).getPublicKeyString();
        String pubkeyHash = Utils.createSha256HexHash(pubkey);
        assertEquals(pubkeyHash, nanopubElement.getPubkeyhash());
    }

    @Test
    void hasValidSignature() throws MalformedNanopubException, IOException {
        NanopubImpl nanopub = new NanopubImpl(np);
        NanopubElement nanopubElement = NanopubElement.get(nanopub);
        assertTrue(nanopubElement.hasValidSignature());
    }

    @Test
    void getSignerId() throws MalformedNanopubException, IOException, MalformedCryptoElementException {
        NanopubImpl nanopub = new NanopubImpl(np);
        NanopubElement nanopubElement = NanopubElement.get(nanopub);
        IRI signerId = SignatureUtils.getSignatureElement(nanopub).getSigners().iterator().next();
        assertEquals(signerId, nanopubElement.getSignerId());
    }

    @Test
    void getTypes() throws MalformedNanopubException, IOException {
        NanopubImpl nanopub = new NanopubImpl(np);
        NanopubElement nanopubElement = NanopubElement.get(nanopub);
        List<IRI> expectedTypes = List.of(NPX.EXAMPLE_NANOPUB);
        assertEquals(expectedTypes, nanopubElement.getTypes());
    }

    @Test
    void isProtectedForTypeInPubinfo() throws Exception {
        NanopubCreator creator = TestUtils.getNanopubCreator("http://example.org/protected-np/");
        creator.addAssertionStatement(TestUtils.anyIri, TestUtils.anyIri, TestUtils.anyIri);
        TestUtils.fillProvenanceGraph(creator);
        creator.addPubinfoStatement(RDF.TYPE, NPX.PROTECTED_NANOPUB);

        assertTrue(NanopubElement.get(creator.finalizeNanopub()).isProtected());
    }

    @Test
    void isNotProtectedForTypeOutsidePubinfo() throws Exception {
        // Only the type of the nanopub itself, in its own publication info, marks it protected:
        // the same triple in the assertion is a statement about something else.
        NanopubCreator creator = TestUtils.getNanopubCreator("http://example.org/unprotected-np/");
        creator.addAssertionStatement(TestUtils.anyIri, RDF.TYPE, NPX.PROTECTED_NANOPUB);
        TestUtils.fillProvenanceGraph(creator);
        TestUtils.fillPubInfoGraph(creator);

        assertFalse(NanopubElement.get(creator.finalizeNanopub()).isProtected());
    }

    @Test
    void isNotProtectedForPlainNanopub() throws Exception {
        assertFalse(NanopubElement.get(TestUtils.createNanopub()).isProtected());
    }

}