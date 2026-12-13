package com.knowledgepixels.nanodash.component;

import org.apache.wicket.Component;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.behavior.Behavior;
import org.apache.wicket.markup.ComponentTag;
import org.apache.wicket.markup.html.form.FormComponent;
import org.apache.wicket.util.string.Strings;

/**
 * A Wicket behavior that adds a CSS class to form components that are invalid.
 */
public class InvalidityHighlighting extends Behavior {

    /**
     * Constructor for InvalidityHighlighting.
     * This behavior can be attached to any FormComponent to highlight invalid inputs.
     */
    public InvalidityHighlighting() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onComponentTag(Component c, ComponentTag tag) {
        FormComponent<?> fc = (FormComponent<?>) c;
        if (!fc.isValid()) {
            tag.append("class", "invalid", " ");
        }
    }

    /**
     * Updates the highlighting of a form component in the browser after an Ajax request has
     * validated its input, without re-rendering it, so the field keeps its focus and cursor.
     * The field's {@link FieldHint}, if it has one, is rendered again, to say why the input is
     * not valid or to stop saying so.
     *
     * @param target the Ajax request target
     * @param fc     the form component whose input has just been validated
     */
    public static void refresh(AjaxRequestTarget target, FormComponent<?> fc) {
        target.appendJavaScript(String.format(
                "var e = document.getElementById('%s'); if (e) e.classList.toggle('invalid', %b);",
                fc.getMarkupId(), !fc.isValid()));
        FieldHint.refresh(target, fc);
    }

    /**
     * Updates the highlighting of a form component in the browser after an Ajax request whose
     * input did not pass validation, like {@link #refresh}.
     * <p>
     * What is marked while typing is a value that is there but not valid. A required field that
     * has been emptied is told so on submit, like one never filled in: its only error is the
     * missing value (the other validators don't run on an empty input), and it is dropped here
     * so that it neither marks the field nor turns up when the field is rendered again before
     * then.
     *
     * @param target the Ajax request target
     * @param fc     the form component whose input has just failed validation
     */
    public static void refreshAfterError(AjaxRequestTarget target, FormComponent<?> fc) {
        if (Strings.isEmpty(fc.getInput())) {
            fc.getFeedbackMessages().clear();
        }
        refresh(target, fc);
    }

}
