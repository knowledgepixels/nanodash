package com.knowledgepixels.nanodash.component;

import com.knowledgepixels.nanodash.LookupApis;
import com.knowledgepixels.nanodash.WicketApplication;
import com.knowledgepixels.nanodash.template.TemplateData;
import org.apache.wicket.util.tester.WicketTester;
import org.eclipse.rdf4j.model.IRI;
import org.eclipse.rdf4j.model.ValueFactory;
import org.eclipse.rdf4j.model.impl.SimpleValueFactory;
import org.eclipse.rdf4j.model.vocabulary.RDF;
import org.eclipse.rdf4j.model.vocabulary.RDFS;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.nanopub.Nanopub;
import org.nanopub.NanopubCreator;
import org.mockito.MockedStatic;
import org.nanopub.vocabulary.NTEMPLATE;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;

/**
 * Tests that the template form preview (shown when previewing or viewing a template
 * nanopublication) reports statements that cannot produce valid RDF, such as a literal
 * placeholder in subject position.
 */
class TemplateFormPreviewTest {

    private static final ValueFactory vf = SimpleValueFactory.getInstance();

    private WicketTester tester;

    @BeforeEach
    void setUp() {
        tester = new WicketTester(new WicketApplication());
    }

    /**
     * Builds a minimal assertion template with one statement, whose subject is either the URI
     * placeholder ("the thing") or the literal placeholder ("the name"). Each template gets its
     * own nanopub URI, because templates are cached by URI in the global template registry.
     */
    private static Nanopub templateWithLiteralSubject(String npUri, boolean literalSubject) throws Exception {
        IRI st1 = vf.createIRI(npUri + "/st1");
        IRI thing = vf.createIRI(npUri + "/thing");
        IRI name = vf.createIRI(npUri + "/name");
        NanopubCreator creator = new NanopubCreator(npUri);
        creator.addProvenanceStatement(vf.createStatement(creator.getAssertionUri(), RDFS.SEEALSO, creator.getAssertionUri()));
        creator.addPubinfoStatement(vf.createStatement(creator.getNanopubUri(), RDFS.SEEALSO, creator.getNanopubUri()));
        IRI templateNode = creator.getAssertionUri();
        creator.addAssertionStatement(templateNode, RDF.TYPE, NTEMPLATE.ASSERTION_TEMPLATE);
        creator.addAssertionStatement(templateNode, RDFS.LABEL, vf.createLiteral("Preview test template"));
        creator.addAssertionStatement(templateNode, NTEMPLATE.HAS_STATEMENT, st1);
        creator.addAssertionStatement(st1, RDF.SUBJECT, literalSubject ? name : thing);
        creator.addAssertionStatement(st1, RDF.PREDICATE, RDFS.LABEL);
        creator.addAssertionStatement(st1, RDF.OBJECT, name);
        creator.addAssertionStatement(thing, RDF.TYPE, NTEMPLATE.URI_PLACEHOLDER);
        creator.addAssertionStatement(thing, RDFS.LABEL, vf.createLiteral("the thing"));
        creator.addAssertionStatement(name, RDF.TYPE, NTEMPLATE.LITERAL_PLACEHOLDER);
        creator.addAssertionStatement(name, RDFS.LABEL, vf.createLiteral("the name"));
        return creator.finalizeNanopub();
    }

    @Test
    void literalPlaceholderInSubjectPositionIsShownAsError() throws Exception {
        Nanopub np = templateWithLiteralSubject("https://w3id.org/np/RAAbCdEfGhIjKlMnOpQrStUvWxYz0123456789-_Bad01", true);
        tester.startComponentInPage(new TemplateFormPreview("panel", np));
        String html = tester.getLastResponseAsString();
        assertTrue(html.contains("This template is invalid"), html);
        assertTrue(html.contains("subject position"), html);
        assertTrue(html.contains("&quot;the name&quot; (name)"), html);
    }

    @Test
    void wellFormedTemplateShowsNoError() throws Exception {
        Nanopub np = templateWithLiteralSubject("https://w3id.org/np/RAAbCdEfGhIjKlMnOpQrStUvWxYz0123456789-_Ok001", false);
        tester.startComponentInPage(new TemplateFormPreview("panel", np));
        String html = tester.getLastResponseAsString();
        assertFalse(html.contains("This template is invalid"), html);
        assertTrue(html.contains("Template Form Preview"), html);
    }

    /**
     * A plain literal (rather than a placeholder) in subject position used to be dropped at
     * parse time and then fail the whole preview with a NullPointerException.
     */
    @Test
    void literalInSubjectPositionIsShownAsErrorAndRendered() throws Exception {
        String npUri = "https://w3id.org/np/RAAbCdEfGhIjKlMnOpQrStUvWxYz0123456789-_Bad02";
        IRI st1 = vf.createIRI(npUri + "/st1");
        NanopubCreator creator = templateCreator(npUri);
        creator.addAssertionStatement(st1, RDF.SUBJECT, vf.createLiteral("not a URI"));
        creator.addAssertionStatement(st1, RDF.PREDICATE, RDFS.LABEL);
        creator.addAssertionStatement(st1, RDF.OBJECT, vf.createIRI(npUri + "/name"));
        tester.startComponentInPage(new TemplateFormPreview("panel", creator.finalizeNanopub()));
        String html = tester.getLastResponseAsString();
        assertTrue(html.contains("This template is invalid"), html);
        assertTrue(html.contains("subject position"), html);
        assertTrue(html.contains("not a URI"), html);
    }

    /**
     * A statement listed with nt:hasStatement but never defined used to fail the whole preview
     * with a NullPointerException; it now renders as "(missing)" plus an error message.
     */
    @Test
    void undefinedStatementIsShownAsErrorAndRendered() throws Exception {
        String npUri = "https://w3id.org/np/RAAbCdEfGhIjKlMnOpQrStUvWxYz0123456789-_Bad03";
        tester.startComponentInPage(new TemplateFormPreview("panel", templateCreator(npUri).finalizeNanopub()));
        String html = tester.getLastResponseAsString();
        assertTrue(html.contains("This template is invalid"), html);
        assertTrue(html.contains("no subject is defined"), html);
        assertTrue(html.contains("(missing)"), html);
    }

    /**
     * A template that is previewed is whatever was handed in (with a link, for the page that
     * shows a nanopublication given in its address), under whatever URI it claims. The templates
     * the publish form works with are shared by everybody, so a previewed one is not put among
     * them.
     */
    @Test
    void aPreviewedTemplateIsNotRegistered() throws Exception {
        String npUri = "https://w3id.org/np/RAAbCdEfGhIjKlMnOpQrStUvWxYz0123456789-_Prv01";
        Nanopub np = templateWithLiteralSubject(npUri, false);
        tester.startComponentInPage(new TemplateFormPreview("panel", np));
        assertTrue(tester.getLastResponseAsString().contains("Template Form Preview"));
        assertNull(TemplateData.get().getKnownTemplateLabel(npUri));
        assertNull(TemplateData.get().getKnownTemplateLabel(npUri + "/assertion"));
    }

    private static final String LOOKUP_API = "https://lookup.example.org/find?q=";

    private static Nanopub templateWithLookupApi(String npUri) throws Exception {
        IRI st1 = vf.createIRI(npUri + "/st1");
        IRI thing = vf.createIRI(npUri + "/thing");
        NanopubCreator creator = templateCreator(npUri);
        creator.addAssertionStatement(st1, RDF.SUBJECT, thing);
        creator.addAssertionStatement(st1, RDF.PREDICATE, RDFS.LABEL);
        creator.addAssertionStatement(st1, RDF.OBJECT, vf.createIRI(npUri + "/name"));
        creator.addAssertionStatement(thing, RDF.TYPE, NTEMPLATE.GUIDED_CHOICE_PLACEHOLDER);
        creator.addAssertionStatement(thing, RDFS.LABEL, vf.createLiteral("the thing"));
        creator.addAssertionStatement(thing, NTEMPLATE.POSSIBLE_VALUES_FROM_API, vf.createLiteral(LOOKUP_API));
        return creator.finalizeNanopub();
    }

    /**
     * Stands in for the checks whether lookup APIs can be reached, so that none is asked for on
     * the web. Set up as the answer of the mock itself: stubbing one method at a time on a mock
     * that otherwise calls the real methods would call the real method once, to say which.
     */
    private static MockedStatic<LookupApis> noLookupApiCalls() {
        return mockStatic(LookupApis.class, invocation -> switch (invocation.getMethod().getName()) {
            case "checkReachability" -> Map.of(LOOKUP_API, true);
            case "isReachabilityKnown" -> false;
            default -> invocation.callRealMethod();
        });
    }

    /**
     * The form of a template checks by itself whether the lookup APIs of its fields can be
     * reached. For a template handed in with a link that would mean the server calls the
     * addresses a stranger names as soon as somebody opens the link, so there it is left out.
     */
    @Test
    void theLookupApisOfAHandedInTemplateAreNotChecked() throws Exception {
        try (MockedStatic<LookupApis> lookupApis = noLookupApiCalls()) {
            Nanopub np = templateWithLookupApi("https://w3id.org/np/RAAbCdEfGhIjKlMnOpQrStUvWxYz0123456789-_Api01");
            tester.startComponentInPage(new TemplateFormPreview("panel", np, false));
            String html = tester.getLastResponseAsString();
            assertTrue(html.contains("Template Form Preview"), html);
            assertFalse(html.contains(LookupApiStatus.PENDING_CLASS), html);
            tester.executeAllTimerBehaviors(tester.getLastRenderedPage());
            lookupApis.verify(() -> LookupApis.checkReachability(any()), never());
            lookupApis.verify(() -> LookupApis.isReachabilityKnown(any()), never());
        }
    }

    @Test
    void theLookupApisOfAnOrdinaryTemplatePreviewAreChecked() throws Exception {
        try (MockedStatic<LookupApis> lookupApis = noLookupApiCalls()) {
            Nanopub np = templateWithLookupApi("https://w3id.org/np/RAAbCdEfGhIjKlMnOpQrStUvWxYz0123456789-_Api02");
            tester.startComponentInPage(new TemplateFormPreview("panel", np));
            assertTrue(tester.getLastResponseAsString().contains(LookupApiStatus.PENDING_CLASS));
            lookupApis.verify(() -> LookupApis.isReachabilityKnown(any()), atLeastOnce());
        }
    }

    /**
     * Template with a single statement st1 that the caller still has to define.
     */
    private static NanopubCreator templateCreator(String npUri) throws Exception {
        IRI st1 = vf.createIRI(npUri + "/st1");
        IRI name = vf.createIRI(npUri + "/name");
        NanopubCreator creator = new NanopubCreator(npUri);
        creator.addProvenanceStatement(vf.createStatement(creator.getAssertionUri(), RDFS.SEEALSO, creator.getAssertionUri()));
        creator.addPubinfoStatement(vf.createStatement(creator.getNanopubUri(), RDFS.SEEALSO, creator.getNanopubUri()));
        IRI templateNode = creator.getAssertionUri();
        creator.addAssertionStatement(templateNode, RDF.TYPE, NTEMPLATE.ASSERTION_TEMPLATE);
        creator.addAssertionStatement(templateNode, RDFS.LABEL, vf.createLiteral("Preview test template"));
        creator.addAssertionStatement(templateNode, NTEMPLATE.HAS_STATEMENT, st1);
        creator.addAssertionStatement(name, RDF.TYPE, NTEMPLATE.LITERAL_PLACEHOLDER);
        creator.addAssertionStatement(name, RDFS.LABEL, vf.createLiteral("the name"));
        return creator;
    }

}
