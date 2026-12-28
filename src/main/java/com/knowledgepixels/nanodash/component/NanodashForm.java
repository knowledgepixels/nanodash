package com.knowledgepixels.nanodash.component;

import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.model.IModel;

/**
 * The form all forms of Nanodash are made from. It is processed only when it was submitted
 * with its own HTTP method, which is POST unless the markup says otherwise.
 *
 * <p>Wicket by default goes on with a request of the other method, and for a GET request takes
 * the values of the fields from the URL. A link, or just the address of an image, could then
 * submit a form on behalf of whoever opens it, and a form here can publish a nanopublication
 * signed with the user's key.</p>
 *
 * @param <T> the type of the model object
 */
public class NanodashForm<T> extends Form<T> {

    /**
     * Creates a form.
     *
     * @param id the Wicket component ID
     */
    public NanodashForm(String id) {
        super(id);
    }

    /**
     * Creates a form with a model.
     *
     * @param id    the Wicket component ID
     * @param model the model of the form
     */
    public NanodashForm(String id, IModel<T> model) {
        super(id, model);
    }

    /**
     * {@inheritDoc}
     * <p>
     * A form submitted with the wrong method is not processed.
     */
    @Override
    protected MethodMismatchResponse onMethodMismatch() {
        return MethodMismatchResponse.ABORT;
    }

}
