package com.knowledgepixels.nanodash.template;

import com.knowledgepixels.nanodash.WicketApplication;
import com.knowledgepixels.nanodash.component.StatementItem;
import org.apache.wicket.model.IModel;
import org.apache.wicket.util.tester.WicketTester;
import org.eclipse.rdf4j.model.IRI;
import org.eclipse.rdf4j.model.Literal;
import org.eclipse.rdf4j.model.Statement;
import org.eclipse.rdf4j.model.ValueFactory;
import org.eclipse.rdf4j.model.impl.SimpleValueFactory;
import org.eclipse.rdf4j.model.vocabulary.RDF;
import org.eclipse.rdf4j.model.vocabulary.RDFS;
import org.eclipse.rdf4j.model.vocabulary.XSD;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.nanopub.Nanopub;
import org.nanopub.NanopubCreator;
import org.nanopub.templates.Template;
import org.nanopub.vocabulary.NTEMPLATE;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

/**
 * Publish-path tests for literal placeholders that list several datatypes: the datatype picked
 * in the datatype model goes into the published literal, and without a pick it is the default.
 */
public class DatatypeChoicePublishTest {

    private static final ValueFactory vf = SimpleValueFactory.getInstance();

    private static final String NP_URI = "https://w3id.org/np/RAAbCdEfGhIjKlMnOpQrStUvWxYz0123456789-_AbCdE";
    private static final IRI ST1 = vf.createIRI(NP_URI + "/st1");
    private static final IRI VALUE = vf.createIRI(NP_URI + "/value");
    private static final IRI VALUE_REP1 = vf.createIRI(NP_URI + "/value__1");
    private static final IRI SUBJECT = vf.createIRI("http://example.com/subject");

    private MockedStatic<TemplateData> templateDataMockedStatic;

    @BeforeEach
    void setUp() {
        new WicketTester(new WicketApplication());
        templateDataMockedStatic = mockStatic(TemplateData.class);
    }

    @AfterEach
    void tearDown() {
        templateDataMockedStatic.close();
    }

    // subject rdf:value [value], the placeholder listing xsd:string, xsd:integer and xsd:decimal.
    // Parameters are set before the statements are made.
    private TemplateContext context(String datatypeParam) throws Exception {
        return context(datatypeParam, false);
    }

    private TemplateContext context(String datatypeParam, boolean repeatable) throws Exception {
        NanopubCreator creator = new NanopubCreator(NP_URI);
        creator.addProvenanceStatement(vf.createStatement(creator.getAssertionUri(), RDFS.SEEALSO, creator.getAssertionUri()));
        creator.addPubinfoStatement(vf.createStatement(creator.getNanopubUri(), RDFS.SEEALSO, creator.getNanopubUri()));
        IRI templateNode = creator.getAssertionUri();
        creator.addAssertionStatement(templateNode, RDF.TYPE, NTEMPLATE.ASSERTION_TEMPLATE);
        creator.addAssertionStatement(templateNode, RDFS.LABEL, vf.createLiteral("Datatype choice test template"));
        creator.addAssertionStatement(templateNode, NTEMPLATE.HAS_STATEMENT, ST1);
        if (repeatable) creator.addAssertionStatement(ST1, RDF.TYPE, NTEMPLATE.REPEATABLE_STATEMENT);
        creator.addAssertionStatement(ST1, RDF.SUBJECT, SUBJECT);
        creator.addAssertionStatement(ST1, RDF.PREDICATE, RDF.VALUE);
        creator.addAssertionStatement(ST1, RDF.OBJECT, VALUE);
        creator.addAssertionStatement(VALUE, RDF.TYPE, NTEMPLATE.LITERAL_PLACEHOLDER);
        for (IRI datatype : new IRI[]{XSD.STRING, XSD.INTEGER, XSD.DECIMAL}) {
            creator.addAssertionStatement(VALUE, NTEMPLATE.HAS_DATATYPE, datatype);
        }
        creator.addAssertionStatement(VALUE, RDFS.LABEL, vf.createLiteral("value"));
        Template template = new Template(creator.finalizeNanopub());

        TemplateData templateDataMock = mock(TemplateData.class);
        templateDataMockedStatic.when(TemplateData::get).thenReturn(templateDataMock);
        when(templateDataMock.getTemplate(NP_URI)).thenReturn(template);

        TemplateContext context = new TemplateContext(ContextType.ASSERTION, NP_URI, "statement", (String) null);
        if (datatypeParam != null) context.setParam("value" + TemplateContext.DATATYPE_SUFFIX, datatypeParam);
        context.initStatements();
        return context;
    }

    @SuppressWarnings("unchecked")
    private static void set(TemplateContext context, IRI key, String value) {
        ((IModel<Object>) context.getComponentModels().get(key)).setObject(value);
    }

    private static Set<Literal> valueLiterals(Nanopub np) {
        Set<Literal> literals = new HashSet<>();
        for (Statement st : np.getAssertion()) {
            if (st.getPredicate().equals(RDF.VALUE) && st.getObject() instanceof Literal l) literals.add(l);
        }
        return literals;
    }

    @SuppressWarnings("unchecked")
    private static Object get(TemplateContext context, IRI key) {
        return ((IModel<Object>) context.getComponentModels().get(key)).getObject();
    }

    private static void removeRepetitionGroup(StatementItem si, int index) throws Exception {
        Field rgsField = StatementItem.class.getDeclaredField("repetitionGroups");
        rgsField.setAccessible(true);
        Object rg = ((List<?>) rgsField.get(si)).get(index);
        Method removeMethod = rg.getClass().getDeclaredMethod("remove");
        removeMethod.setAccessible(true);
        removeMethod.invoke(rg);
    }

    private static Literal valueLiteral(Nanopub np) {
        for (Statement st : np.getAssertion()) {
            if (st.getPredicate().equals(RDF.VALUE) && st.getObject() instanceof Literal l) return l;
        }
        return null;
    }

    @Test
    void chosenDatatypeIsPublished() throws Exception {
        TemplateContext context = context(null);
        set(context, VALUE, "5");
        set(context, TemplateContext.getDatatypeModelKey(VALUE), XSD.INTEGER.stringValue());
        Literal l = valueLiteral(TestFill.fill(context));
        assertNotNull(l);
        assertEquals(vf.createLiteral("5", XSD.INTEGER), l);
    }

    @Test
    void withoutAPickTheDefaultIsPublished() throws Exception {
        TemplateContext context = context(null);
        set(context, VALUE, "5");
        assertEquals(vf.createLiteral("5"), valueLiteral(TestFill.fill(context)));
    }

    @Test
    void aParameterPicksTheDatatype() throws Exception {
        TemplateContext context = context("xsd:decimal");
        set(context, VALUE, "2.5");
        assertEquals(vf.createLiteral("2.5", XSD.DECIMAL), valueLiteral(TestFill.fill(context)));
    }

    @Test
    void eachRepetitionKeepsItsDatatype() throws Exception {
        TemplateContext context = context(null, true);
        StatementItem si = context.getStatementItems().get(0);
        si.addRepetitionGroup();
        set(context, VALUE, "5");
        set(context, TemplateContext.getDatatypeModelKey(VALUE), XSD.INTEGER.stringValue());
        set(context, VALUE_REP1, "2.5");
        set(context, TemplateContext.getDatatypeModelKey(VALUE_REP1), XSD.DECIMAL.stringValue());
        assertEquals(Set.of(vf.createLiteral("5", XSD.INTEGER), vf.createLiteral("2.5", XSD.DECIMAL)),
                valueLiterals(TestFill.fill(context)));
    }

    @Test
    void removingARepetitionShiftsItsDatatype() throws Exception {
        TemplateContext context = context(null, true);
        StatementItem si = context.getStatementItems().get(0);
        si.addRepetitionGroup();
        set(context, VALUE, "5");
        set(context, TemplateContext.getDatatypeModelKey(VALUE), XSD.INTEGER.stringValue());
        set(context, VALUE_REP1, "2.5");
        set(context, TemplateContext.getDatatypeModelKey(VALUE_REP1), XSD.DECIMAL.stringValue());

        removeRepetitionGroup(si, 0);

        assertEquals("2.5", get(context, VALUE));
        assertEquals(XSD.DECIMAL.stringValue(), get(context, TemplateContext.getDatatypeModelKey(VALUE)),
                "the datatype model must shift together with the text model");
    }

}
