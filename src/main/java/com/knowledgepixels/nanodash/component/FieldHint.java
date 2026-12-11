package com.knowledgepixels.nanodash.component;

import org.apache.wicket.MetaDataKey;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.feedback.FeedbackMessage;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.form.FormComponent;
import org.apache.wicket.model.IModel;
import org.apache.wicket.util.string.Strings;
import org.apache.wicket.validation.IValidator;

import java.util.ArrayList;
import java.util.List;

/**
 * The small box under a text field of the publish form that says what the field asks for and,
 * when what it holds is not valid, why not.
 * <p>
 * What a field asks for is said by its placeholder text, often with an example of the format
 * expected ("e.g. 2024-05-31"). The browser stops showing that text as soon as anything is typed,
 * which is just when it is needed to check the input against it. So the box repeats it while the
 * field is being edited and holds something, and adds the problems of an input the field is
 * marked invalid for. When it is shown is left to the stylesheet ({@code .field-hint}), which
 * can tell which field has the focus and whether its placeholder text is showing; the box
 * itself is always rendered, with what it might have to say.
 * <p>
 * It is rendered again with every Ajax update that marks its field as valid or not
 * ({@link InvalidityHighlighting#refresh}), so what it says follows the input as it is typed.
 */
public class FieldHint extends Label {

    private static final MetaDataKey<FieldHint> KEY = new MetaDataKey<>() {
    };

    private final FormComponent<?> field;
    private final String text;

    /**
     * Creates the hint of a field.
     *
     * @param id    the component id
     * @param field the field the hint is about
     * @param text  what the field asks for, as its placeholder text says it, or null if it says
     *              nothing
     */
    public FieldHint(String id, FormComponent<?> field, String text) {
        super(id);
        this.field = field;
        this.text = text == null || text.isBlank() ? null : text;
        setDefaultModel((IModel<String>) this::getContent);
        setEscapeModelStrings(false);
        setOutputMarkupId(true);
        field.setMetaData(KEY, this);
    }

    /**
     * Returns the hint of a field, if it has one.
     *
     * @param field the field
     * @return the hint, or null if the field has none
     */
    public static FieldHint of(FormComponent<?> field) {
        return field.getMetaData(KEY);
    }

    /**
     * Updates the hint of a field in the browser after an Ajax request has validated its input.
     * Nothing is done for a field without a hint.
     *
     * @param target the Ajax request target
     * @param field  the field whose input has just been validated
     */
    static void refresh(AjaxRequestTarget target, FormComponent<?> field) {
        FieldHint hint = of(field);
        if (hint == null || !hint.isVisibleInHierarchy()) return;
        target.add(hint);
        target.appendJavaScript("if (window.placeFieldHint) placeFieldHint(document.getElementById('"
                + hint.getMarkupId() + "'));");
    }

    /**
     * Returns the problems the field is marked invalid for: the errors of its last validation,
     * or else those its placeholder validator finds in the value it holds, which a field
     * filled in before any input of its own is marked for ({@link LiteralTextfieldItem}).
     * <p>
     * Only shown while the field is marked invalid, so a problem listed here for a field that
     * is not marked for it is not shown.
     *
     * @return the problems, empty if there are none
     */
    List<String> getProblems() {
        List<String> problems = new ArrayList<>();
        for (FeedbackMessage message : field.getFeedbackMessages()) {
            if (message.isError() && message.getMessage() != null) {
                problems.add(message.getMessage().toString());
            }
        }
        if (!problems.isEmpty() || !field.isValid()) return problems;
        Object value = field.getDefaultModelObject();
        PlaceholderValidator validator = getPlaceholderValidator();
        if (value instanceof String s && validator != null) {
            problems.addAll(validator.getProblems(s));
        }
        return problems;
    }

    private PlaceholderValidator getPlaceholderValidator() {
        for (IValidator<?> validator : field.getValidators()) {
            if (validator instanceof PlaceholderValidator pv) return pv;
        }
        return null;
    }

    private String getContent() {
        List<String> problems = getProblems();
        PlaceholderValidator validator = getPlaceholderValidator();
        String pattern = validator == null ? null : validator.getPattern();
        StringBuilder sb = new StringBuilder();
        for (String problem : problems) {
            sb.append("<span class=\"field-hint-problem\">").append(renderProblem(problem, pattern)).append("</span>");
        }
        if (text != null) {
            // A problem that names the field, as the messages of the form do, already says
            // what its label says; the stylesheet leaves the label out while that is shown.
            boolean repeated = problems.stream().anyMatch(p -> p.contains("'" + text + "'"));
            sb.append("<span class=\"field-hint-text").append(repeated ? " field-hint-text-repeated" : "").append("\">")
                    .append(Strings.escapeMarkup(text)).append("</span>");
        }
        return sb.toString();
    }

    /**
     * Renders a problem, with the pattern a value does not match set off as code
     * ({@link PlaceholderValidator#getFormatMessage}).
     */
    private static CharSequence renderProblem(String problem, String pattern) {
        if (pattern == null || !problem.endsWith(PlaceholderValidator.PATTERN_INTRO + pattern)) {
            return Strings.escapeMarkup(problem);
        }
        String before = problem.substring(0, problem.length() - pattern.length());
        return Strings.escapeMarkup(before) + "<code class=\"field-hint-pattern\">" + Strings.escapeMarkup(pattern) + "</code>";
    }

}
