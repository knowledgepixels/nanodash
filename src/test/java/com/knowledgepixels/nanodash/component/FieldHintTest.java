package com.knowledgepixels.nanodash.component;

import com.knowledgepixels.nanodash.WicketApplication;
import com.knowledgepixels.nanodash.template.ContextType;
import com.knowledgepixels.nanodash.template.TemplateContext;
import com.knowledgepixels.nanodash.template.TemplateData;
import com.knowledgepixels.nanodash.template.TemplateTestUtil;
import org.apache.wicket.ajax.form.OnChangeAjaxBehavior;
import org.apache.wicket.markup.html.form.FormComponent;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.eclipse.rdf4j.model.IRI;
import org.eclipse.rdf4j.model.ValueFactory;
import org.eclipse.rdf4j.model.impl.SimpleValueFactory;
import org.eclipse.rdf4j.model.vocabulary.RDF;
import org.eclipse.rdf4j.model.vocabulary.RDFS;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.nanopub.NanopubCreator;
import org.nanopub.templates.Template;
import org.nanopub.vocabulary.NTEMPLATE;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

/**
 * The placeholder text of a text field, which often gives the format expected, is gone from the
 * field as soon as something is typed; the hint under the field keeps it, and says why an input
 * the field is marked for is not valid.
 */
class FieldHintTest {

    private static final ValueFactory vf = SimpleValueFactory.getInstance();

    private static final String NP_URI = "https://w3id.org/np/RAAbCdEfGhIjKlMnOpQrStUvWxYz0123456789-_AbCdE";
    private static final IRI FIELD = vf.createIRI(NP_URI + "/field");

    private static final String DATE_LABEL = "date of the event, e.g. 2024-05-31";
    private static final String DATE_REGEX = "[0-9]{4}-[0-9]{2}-[0-9]{2}";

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
        tester.destroy();
    }

    /**
     * Builds a one-statement template whose object is a placeholder of the given type.
     *
     * @param placeholderType the type of the placeholder
     * @param label           its label, the placeholder text of its field
     * @param regex           the pattern its value has to match, or null for none
     * @return an initialized context for the template
     * @throws Exception if the template can't be built
     */
    private TemplateContext context(IRI placeholderType, String label, String regex) throws Exception {
        NanopubCreator creator = new NanopubCreator(NP_URI);
        creator.addProvenanceStatement(vf.createStatement(creator.getAssertionUri(), RDFS.SEEALSO, creator.getAssertionUri()));
        creator.addPubinfoStatement(vf.createStatement(creator.getNanopubUri(), RDFS.SEEALSO, creator.getNanopubUri()));
        IRI templateNode = creator.getAssertionUri();
        IRI st1 = vf.createIRI(NP_URI + "/st1");
        creator.addAssertionStatement(templateNode, RDF.TYPE, NTEMPLATE.ASSERTION_TEMPLATE);
        creator.addAssertionStatement(templateNode, RDFS.LABEL, vf.createLiteral("Field hint test template"));
        creator.addAssertionStatement(templateNode, NTEMPLATE.HAS_STATEMENT, st1);
        creator.addAssertionStatement(st1, RDF.SUBJECT, vf.createIRI("http://example.com/subject"));
        creator.addAssertionStatement(st1, RDF.PREDICATE, RDF.VALUE);
        creator.addAssertionStatement(st1, RDF.OBJECT, FIELD);
        creator.addAssertionStatement(FIELD, RDF.TYPE, placeholderType);
        creator.addAssertionStatement(FIELD, RDFS.LABEL, vf.createLiteral(label));
        if (regex != null) {
            creator.addAssertionStatement(FIELD, NTEMPLATE.HAS_REGEX, vf.createLiteral(regex));
        }
        Template template = TemplateTestUtil.parseTemplate(creator.finalizeNanopub());

        TemplateData templateDataMock = mock(TemplateData.class);
        templateDataMockedStatic.when(TemplateData::get).thenReturn(templateDataMock);
        when(templateDataMock.getTemplate(NP_URI)).thenReturn(template);

        TemplateContext context = new TemplateContext(ContextType.ASSERTION, NP_URI, "statement", (String) null);
        context.initStatements();
        return context;
    }

    private LiteralTextfieldItem dateField() throws Exception {
        return new LiteralTextfieldItem("item", FIELD, true, context(NTEMPLATE.LITERAL_PLACEHOLDER, DATE_LABEL, DATE_REGEX));
    }

    @Test
    void theHintRepeatsThePlaceholderText() throws Exception {
        LiteralTextfieldItem item = dateField();
        tester.startComponentInPage(item);
        assertEquals(DATE_LABEL, hintText());
        assertTrue(hintProblems().isEmpty());
    }

    @Test
    void aFieldWithoutPlaceholderTextHasAnEmptyHint() throws Exception {
        LiteralTextfieldItem item = new LiteralTextfieldItem("item", FIELD, true, context(NTEMPLATE.LITERAL_PLACEHOLDER, " ", null));
        tester.startComponentInPage(item);
        TagTester hint = TagTester.createTagByAttribute(tester.getLastResponseAsString(), "class", "field-hint");
        assertNotNull(hint);
        assertEquals("", hint.getValue());
    }

    @Test
    void anInputNotInTheFormatSaysWhyAndKeepsTheExample() throws Exception {
        LiteralTextfieldItem item = dateField();
        tester.startComponentInPage(item);
        type(item.getTextComponent(), "31.05.2024");
        String response = tester.getLastResponseAsString();
        assertTrue(response.contains("classList.toggle('invalid', true)"), response);
        assertTrue(response.contains("is not in the expected format. It has to match the pattern: "
                + "<code class=\"field-hint-pattern\">" + DATE_REGEX + "</code>"), response);
        // The message names the field, so its label is not said a second time under it.
        assertTrue(response.contains("<span class=\"field-hint-text field-hint-text-repeated\">" + DATE_LABEL + "</span>"), response);
        assertTrue(response.contains("placeFieldHint("), response);
    }

    @Test
    void aCorrectedInputNoLongerSaysWhy() throws Exception {
        LiteralTextfieldItem item = dateField();
        tester.startComponentInPage(item);
        type(item.getTextComponent(), "31.05.2024");
        type(item.getTextComponent(), "2024-05-31");
        String response = tester.getLastResponseAsString();
        assertTrue(response.contains("classList.toggle('invalid', false)"), response);
        assertFalse(response.contains("field-hint-problem"), response);
        assertTrue(response.contains("<span class=\"field-hint-text\">" + DATE_LABEL + "</span>"), response);
    }

    @Test
    void aValueTheFieldStartsWithIsExplainedToo() throws Exception {
        // As a value filled in from a nanopublication: marked invalid without having been typed.
        LiteralTextfieldItem item = dateField();
        item.getTextComponent().setModelObject("31.05.2024");
        tester.startComponentInPage(item);
        assertEquals("'" + DATE_LABEL + "' is not in the expected format. It has to match the pattern: "
                + "<code class=\"field-hint-pattern\">" + DATE_REGEX + "</code>", hintProblems());
    }

    @Test
    void anIriFieldShowsItsWholeLabelAndIsCheckedWhileTyping() throws Exception {
        String label = "the funder - its ROR identifier, e.g. https://ror.org/05dxps055";
        IriTextfieldItem item = new IriTextfieldItem("item", "obj", FIELD, true,
                context(NTEMPLATE.EXTERNAL_URI_PLACEHOLDER, label, null));
        tester.startComponentInPage(item);
        // The placeholder text keeps only what comes before " - "; the hint has room for all.
        TagTester field = TagTester.createTagByName(tester.getLastResponseAsString(), "input");
        assertEquals("the funder", field.getAttribute("placeholder"));
        assertEquals(label, hintText());

        FormComponent<?> textfield = (FormComponent<?>) item.get("textfield");
        type(textfield, "ror.org/05dxps055 x");
        String response = tester.getLastResponseAsString();
        assertTrue(response.contains("classList.toggle('invalid', true)"), response);
        assertTrue(response.contains("field-hint-problem"), response);

        type(textfield, "https://ror.org/05dxps055");
        response = tester.getLastResponseAsString();
        assertTrue(response.contains("classList.toggle('invalid', false)"), response);
        assertFalse(response.contains("field-hint-problem"), response);
    }

    @Test
    void anEmptiedRequiredFieldIsNotExplained() throws Exception {
        // It is told so on submit, like a field never filled in.
        LiteralTextfieldItem item = new LiteralTextfieldItem("item", FIELD, false,
                context(NTEMPLATE.LITERAL_PLACEHOLDER, DATE_LABEL, DATE_REGEX));
        tester.startComponentInPage(item);
        type(item.getTextComponent(), "2024");
        type(item.getTextComponent(), "");
        String response = tester.getLastResponseAsString();
        assertTrue(response.contains("classList.toggle('invalid', false)"), response);
        assertFalse(response.contains("field-hint-problem"), response);
    }

    /**
     * Sends a value the way the browser does on each keystroke, to the behavior that validates it.
     *
     * @param field the text field, already rendered
     * @param value the value typed so far
     */
    private void type(FormComponent<?> field, String value) {
        tester.getRequest().getPostParameters().setParameterValue(field.getInputName(), value);
        tester.executeBehavior(field.getBehaviors(OnChangeAjaxBehavior.class).stream()
                .filter(b -> !(b instanceof ValueItem.KeepValueAfterRefreshBehavior))
                .findFirst()
                .orElseThrow());
    }

    private String hintText() {
        TagTester text = TagTester.createTagByAttribute(tester.getLastResponseAsString(), "class", "field-hint-text");
        return text == null ? null : text.getValue();
    }

    private String hintProblems() {
        TagTester problem = TagTester.createTagByAttribute(tester.getLastResponseAsString(), "class", "field-hint-problem");
        return problem == null ? "" : problem.getValue().replace("&#039;", "'");
    }

}
