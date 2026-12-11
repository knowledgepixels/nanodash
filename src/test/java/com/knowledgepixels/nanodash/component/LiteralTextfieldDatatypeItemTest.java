package com.knowledgepixels.nanodash.component;

import com.knowledgepixels.nanodash.WicketApplication;
import com.knowledgepixels.nanodash.template.ContextType;
import com.knowledgepixels.nanodash.template.TemplateContext;
import com.knowledgepixels.nanodash.template.TemplateData;
import com.knowledgepixels.nanodash.template.TemplateTestUtil;
import org.apache.wicket.model.IModel;
import org.apache.wicket.util.tester.WicketTester;
import org.eclipse.rdf4j.model.IRI;
import org.eclipse.rdf4j.model.ValueFactory;
import org.eclipse.rdf4j.model.impl.SimpleValueFactory;
import org.eclipse.rdf4j.model.vocabulary.RDF;
import org.eclipse.rdf4j.model.vocabulary.RDFS;
import org.eclipse.rdf4j.model.vocabulary.XSD;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.nanopub.NanopubCreator;
import org.nanopub.templates.Template;
import org.nanopub.vocabulary.NTEMPLATE;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

/**
 * Component-level tests for the datatype dropdown of literal placeholders that list several
 * datatypes (LiteralTextfieldItem).
 */
public class LiteralTextfieldDatatypeItemTest {

    private static final ValueFactory vf = SimpleValueFactory.getInstance();

    private static final String NP_URI = "https://w3id.org/np/RAAbCdEfGhIjKlMnOpQrStUvWxYz0123456789-_AbCdE";
    private static final IRI VALUE = vf.createIRI(NP_URI + "/value");

    private WicketTester tester;
    private MockedStatic<TemplateData> templateDataMockedStatic;

    @BeforeEach
    void setUp() {
        tester = new WicketTester(new WicketApplication());
        templateDataMockedStatic = mockStatic(TemplateData.class);
    }

    @AfterEach
    void tearDown() {
        templateDataMockedStatic.close();
    }

    /**
     * Builds a one-statement template (subject rdf:value [value]) whose placeholder lists the
     * given datatypes, and returns an uninitialized context for it; call setParam before
     * initStatements.
     */
    private TemplateContext contextFor(IRI... datatypes) throws Exception {
        NanopubCreator creator = new NanopubCreator(NP_URI);
        creator.addProvenanceStatement(vf.createStatement(creator.getAssertionUri(), RDFS.SEEALSO, creator.getAssertionUri()));
        creator.addPubinfoStatement(vf.createStatement(creator.getNanopubUri(), RDFS.SEEALSO, creator.getNanopubUri()));
        IRI templateNode = creator.getAssertionUri();
        IRI st1 = vf.createIRI(NP_URI + "/st1");
        creator.addAssertionStatement(templateNode, RDF.TYPE, NTEMPLATE.ASSERTION_TEMPLATE);
        creator.addAssertionStatement(templateNode, RDFS.LABEL, vf.createLiteral("Component test template"));
        creator.addAssertionStatement(templateNode, NTEMPLATE.HAS_STATEMENT, st1);
        creator.addAssertionStatement(st1, RDF.SUBJECT, vf.createIRI("http://example.com/subject"));
        creator.addAssertionStatement(st1, RDF.PREDICATE, RDF.VALUE);
        creator.addAssertionStatement(st1, RDF.OBJECT, VALUE);
        creator.addAssertionStatement(VALUE, RDF.TYPE, NTEMPLATE.LITERAL_PLACEHOLDER);
        for (IRI datatype : datatypes) {
            creator.addAssertionStatement(VALUE, NTEMPLATE.HAS_DATATYPE, datatype);
        }
        creator.addAssertionStatement(VALUE, RDFS.LABEL, vf.createLiteral("value"));
        Template template = TemplateTestUtil.parseTemplate(creator.finalizeNanopub());

        TemplateData templateDataMock = mock(TemplateData.class);
        templateDataMockedStatic.when(TemplateData::get).thenReturn(templateDataMock);
        when(templateDataMock.getTemplate(NP_URI)).thenReturn(template);

        return new TemplateContext(ContextType.ASSERTION, NP_URI, "statement", (String) null);
    }

    @SuppressWarnings("unchecked")
    private IModel<String> datatypeModel(TemplateContext context) {
        return (IModel<String>) context.getComponentModels().get(TemplateContext.getDatatypeModelKey(VALUE));
    }

    @Test
    void datatypeModelStartsWithTheDefaultAndChoiceIsRegistered() throws Exception {
        TemplateContext context = contextFor(XSD.INTEGER, XSD.STRING, XSD.DECIMAL);
        context.initStatements();
        assertEquals(XSD.STRING.stringValue(), datatypeModel(context).getObject());
        assertEquals(2, context.getComponents().size(), "text field and datatype choice must both be registered");
    }

    @Test
    void oneDatatypeGetsNoDatatypeModel() throws Exception {
        TemplateContext context = contextFor(XSD.INTEGER);
        context.initStatements();
        assertFalse(context.getComponentModels().containsKey(TemplateContext.getDatatypeModelKey(VALUE)));
        assertEquals(1, context.getComponents().size());
    }

    @Test
    void paramChoosesTheDatatype() throws Exception {
        TemplateContext context = contextFor(XSD.STRING, XSD.INTEGER, XSD.DECIMAL);
        context.setParam("value" + TemplateContext.DATATYPE_SUFFIX, "xsd:integer");
        context.initStatements();
        assertEquals(XSD.INTEGER.stringValue(), datatypeModel(context).getObject());
    }

    @Test
    void paramWithADatatypeNotListedIsIgnored() throws Exception {
        TemplateContext context = contextFor(XSD.STRING, XSD.INTEGER);
        context.setParam("value" + TemplateContext.DATATYPE_SUFFIX, XSD.BOOLEAN.stringValue());
        context.initStatements();
        assertEquals(XSD.STRING.stringValue(), datatypeModel(context).getObject());
    }

    @Test
    void removeFromContextDeregistersBothComponents() throws Exception {
        TemplateContext context = contextFor(XSD.STRING, XSD.INTEGER);
        context.initStatements();
        LiteralTextfieldItem extra = new LiteralTextfieldItem("value", VALUE, true, context);
        assertEquals(4, context.getComponents().size());
        extra.removeFromContext();
        assertEquals(2, context.getComponents().size());
    }

    @Test
    void textIsCheckedInTheChosenDatatype() throws Exception {
        TemplateContext context = contextFor(XSD.STRING, XSD.INTEGER);
        context.initStatements();
        LiteralTextfieldItem item = new LiteralTextfieldItem("value", VALUE, true, context);
        LiteralTextfieldItem.TextValidator validator = item.new TextValidator();
        assertEquals(List.of(), validator.getProblems("abc"));
        datatypeModel(context).setObject(XSD.INTEGER.stringValue());
        assertEquals(List.of(), validator.getProblems("5"));
        List<String> problems = validator.getProblems("abc");
        assertEquals(1, problems.size());
        assertTrue(problems.get(0).contains("xsd:integer"), problems.get(0));
    }

    @Test
    void fieldsRenderTheChoice() throws Exception {
        TemplateContext context = contextFor(XSD.STRING, XSD.INTEGER, XSD.DECIMAL);
        context.initStatements();
        tester.startComponentInPage(new LiteralTextfieldItem("value", VALUE, true, context));
        String html = tester.getLastResponseAsString();
        assertTrue(html.contains("datatype-select"), html);
        assertTrue(html.contains(">xsd:integer<"), html);
        assertTrue(html.contains("selected=\"selected\" value=\"" + XSD.STRING.stringValue() + "\""), html);
        // The long-text field has the same choice:
        tester.startComponentInPage(new LiteralTextareaItem("value", VALUE, true, context));
        assertTrue(tester.getLastResponseAsString().contains(">xsd:decimal<"));
    }

}
