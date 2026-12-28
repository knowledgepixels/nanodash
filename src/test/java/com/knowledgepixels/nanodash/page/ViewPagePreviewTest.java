package com.knowledgepixels.nanodash.page;

import com.knowledgepixels.nanodash.LookupApis;
import com.knowledgepixels.nanodash.NanopubElement;
import com.knowledgepixels.nanodash.Utils;
import com.knowledgepixels.nanodash.WicketApplication;
import com.knowledgepixels.nanodash.template.TemplateData;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.util.tester.WicketTester;
import org.eclipse.rdf4j.model.IRI;
import org.eclipse.rdf4j.model.ValueFactory;
import org.eclipse.rdf4j.model.impl.SimpleValueFactory;
import org.eclipse.rdf4j.model.vocabulary.RDF;
import org.eclipse.rdf4j.model.vocabulary.RDFS;
import org.eclipse.rdf4j.rio.RDFFormat;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.nanopub.Nanopub;
import org.nanopub.NanopubCreator;
import org.nanopub.NanopubImpl;
import org.nanopub.NanopubUtils;
import org.nanopub.extra.security.SignNanopub;
import org.nanopub.extra.security.SignatureAlgorithm;
import org.nanopub.extra.security.TransformContext;
import org.nanopub.trusty.TrustyNanopubUtils;
import org.nanopub.vocabulary.NTEMPLATE;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;

/**
 * The page that shows a nanopublication also shows one that is handed to it in its address
 * (the {@code _nanopub_trig} parameter), so anybody can make a link that shows anything, under
 * any URI. Such a nanopublication is shown to whoever follows the link, and that is all: it
 * does not become what the instance knows under that URI, and the server makes no calls to
 * addresses it names.
 */
class ViewPagePreviewTest {

    private static final ValueFactory vf = SimpleValueFactory.getInstance();

    private static final String LOOKUP_API = "https://lookup.example.org/find?q=";

    private WicketTester tester;

    @BeforeEach
    void setUp() {
        tester = new WicketTester(new WicketApplication());
    }

    @AfterEach
    void tearDown() {
        tester.destroy();
    }

    /**
     * A published template, as far as its URI and its signature element go, with other content:
     * what somebody gets by taking a real nanopublication and changing it.
     */
    private static String forgedTemplateTrig() throws Exception {
        String npUri = "https://example.org/view-page-preview-test/";
        IRI st1 = vf.createIRI(npUri + "st1");
        IRI thing = vf.createIRI(npUri + "thing");
        NanopubCreator creator = new NanopubCreator(npUri);
        creator.addProvenanceStatement(creator.getAssertionUri(), RDFS.SEEALSO, creator.getAssertionUri());
        creator.addPubinfoStatement(RDFS.SEEALSO, creator.getNanopubUri());
        IRI templateNode = creator.getAssertionUri();
        creator.addAssertionStatement(templateNode, RDF.TYPE, NTEMPLATE.ASSERTION_TEMPLATE);
        creator.addAssertionStatement(templateNode, RDFS.LABEL, vf.createLiteral("The genuine template"));
        creator.addAssertionStatement(templateNode, NTEMPLATE.HAS_STATEMENT, st1);
        creator.addAssertionStatement(st1, RDF.SUBJECT, thing);
        creator.addAssertionStatement(st1, RDF.PREDICATE, RDFS.SEEALSO);
        creator.addAssertionStatement(st1, RDF.OBJECT, thing);
        creator.addAssertionStatement(thing, RDF.TYPE, NTEMPLATE.GUIDED_CHOICE_PLACEHOLDER);
        creator.addAssertionStatement(thing, RDFS.LABEL, vf.createLiteral("the thing"));
        creator.addAssertionStatement(thing, NTEMPLATE.POSSIBLE_VALUES_FROM_API, vf.createLiteral(LOOKUP_API));

        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(1024);
        KeyPair keyPair = keyGen.generateKeyPair();
        Nanopub genuine = SignNanopub.signAndTransform(creator.finalizeNanopub(), new TransformContext(
                SignatureAlgorithm.RSA, keyPair, vf.createIRI("https://example.org/preview-tester"),
                false, false, false));
        assertTrue(TrustyNanopubUtils.isValidTrustyNanopub(genuine));
        String trig = NanopubUtils.writeToString(genuine, RDFFormat.TRIG);
        assertTrue(trig.contains("The genuine template"), trig);
        return trig.replace("The genuine template", "A forged template");
    }

    @Test
    void aNanopubHandedInWithTheAddressIsShownButNotKept() throws Exception {
        String trig = forgedTemplateTrig();
        Nanopub forged = new NanopubImpl(trig, RDFFormat.TRIG);
        String uri = forged.getUri().stringValue();
        assertFalse(TrustyNanopubUtils.isValidTrustyNanopub(forged), "the content no longer matches the URI");

        // The mocks answer for the methods named and call the real ones otherwise. They are not
        // stubbed one method at a time, as that would call the real method once, to say which.
        try (MockedStatic<LookupApis> lookupApis = mockStatic(LookupApis.class, invocation -> switch (invocation.getMethod().getName()) {
            case "checkReachability" -> Map.of(LOOKUP_API, true);
            case "isReachabilityKnown" -> false;
            default -> invocation.callRealMethod();
        })) {
            tester.startPage(ViewPage.class, new PageParameters().add("_nanopub_trig",
                    Base64.getUrlEncoder().encodeToString(trig.getBytes(StandardCharsets.UTF_8))));
            tester.assertRenderedPage(ViewPage.class);
            String html = tester.getLastResponseAsString();
            assertTrue(html.contains("Preview Nanopublication"), html);
            assertTrue(html.contains("A forged template"), html);
            assertTrue(html.contains("Template Form Preview"), html);

            // The server does not go and call the lookup APIs that the template names.
            tester.executeAllTimerBehaviors(tester.getLastRenderedPage());
            lookupApis.verify(() -> LookupApis.checkReachability(any()), never());
            lookupApis.verify(() -> LookupApis.isReachabilityKnown(any()), never());
        }

        // The template is not what the publish form gets under this URI.
        assertNull(TemplateData.get().getKnownTemplateLabel(uri));

        // Neither is the nanopublication what is shown under it from now on: the next request
        // for the URI still has to fetch it.
        Nanopub fetched = new NanopubImpl(trig.replace("A forged template", "The fetched template"), RDFFormat.TRIG);
        try (MockedStatic<Utils> utils = mockStatic(Utils.class, invocation ->
                "getNanopub".equals(invocation.getMethod().getName()) ? fetched : invocation.callRealMethod())) {
            assertEquals(fetched, NanopubElement.get(uri).getNanopub());
            utils.verify(() -> Utils.getNanopub(uri));
        }
    }

}
