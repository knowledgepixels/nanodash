package com.knowledgepixels.nanodash;

import com.knowledgepixels.nanodash.component.NanodashForm;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.form.TextField;
import org.apache.wicket.markup.html.link.Link;
import org.apache.wicket.model.Model;
import org.apache.wicket.request.mapper.parameter.PageParameters;

/**
 * A page with a form and a link that each do something, standing in for the pages of the
 * application in {@link RequestOriginTest}: it needs nothing from the nanopublication network.
 */
public class RequestOriginTestPage extends WebPage {

    /**
     * What the form and the link have done; reset by the test.
     */
    static int submissions = 0;
    static int clicks = 0;
    static String submittedValue = null;

    public RequestOriginTestPage(PageParameters parameters) {
        super(parameters);
        Model<String> value = Model.of("");
        Form<Void> form = new NanodashForm<Void>("form") {
            @Override
            protected void onSubmit() {
                submissions++;
                submittedValue = value.getObject();
            }
        };
        form.add(new TextField<>("field", value));
        add(form);
        add(new Link<Void>("link") {
            @Override
            public void onClick() {
                clicks++;
            }
        });
    }

}
