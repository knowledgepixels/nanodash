package com.knowledgepixels.nanodash.component;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.knowledgepixels.nanodash.GrlcQuery;
import com.knowledgepixels.nanodash.MagicQueryParams;
import com.knowledgepixels.nanodash.NavigationContext;
import com.knowledgepixels.nanodash.QueryResult;
import com.knowledgepixels.nanodash.SpaceMemberRole;
import com.knowledgepixels.nanodash.View;
import com.knowledgepixels.nanodash.ViewDisplay;
import com.knowledgepixels.nanodash.component.menu.ViewDisplayMenu;
import com.knowledgepixels.nanodash.domain.AbstractResourceWithProfile;
import com.knowledgepixels.nanodash.page.NanodashPage;
import com.knowledgepixels.nanodash.page.PublishPage;
import com.knowledgepixels.nanodash.page.ViewResultsPage;
import org.nanopub.templates.Template;
import org.apache.wicket.AttributeModifier;
import org.apache.wicket.feedback.FeedbackMessage;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.markup.html.panel.FeedbackPanel;
import org.apache.wicket.markup.html.panel.Panel;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.eclipse.rdf4j.model.IRI;
import org.nanopub.extra.services.QueryRef;
import org.nanopub.extra.services.QueryTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Panel rendering a query-form view ({@code gen:QueryFormView}): a form with a field
 * for each of the view query's placeholders that is neither magic (session-bound) nor
 * fixed by the page context. Submitting redirects to {@link ViewResultsPage}, where
 * the results render according to the view's display type. The fixed parameters are
 * carried along in the redirect.
 */
public class QueryFormPanel extends Panel {

    private final Form<?> form;
    private final List<QueryParamField> paramFields;
    private final FeedbackPanel feedbackPanel;

    /**
     * Constructs a QueryFormPanel.
     *
     * @param id          the Wicket component ID
     * @param viewDisplay the view display of the query-form view
     * @param fixedParams parameter values fixed by the page context (auto-filled, not
     *                    shown as form fields), keyed by parameter name
     */
    /**
     * Whether a query parameter is one that a resource page fills in from its resource
     * when it shows a query-form view, so that it is no form field there (see
     * {@code ViewList}): the view's target field, the target field's {@code Namespace}
     * and {@code Np} variants, {@code context} and {@code root_np}.
     *
     * @param paramName  the parameter name
     * @param queryField the view's target field ({@link View#getQueryField()}), or null
     * @return true if a resource page fills the parameter in
     */
    public static boolean isFilledByResourcePage(String paramName, String queryField) {
        if (paramName == null) return false;
        if (paramName.equals("context") || paramName.equals("root_np")) return true;
        if (queryField == null) return false;
        return paramName.equals(queryField) || paramName.equals(queryField + "Namespace") || paramName.equals(queryField + "Np");
    }

    /**
     * The parameters among the given ones that a resource page fills in (see
     * {@link #isFilledByResourcePage}). On the results page of a query-form view, these
     * came from the page the search started from: the form there keeps them fixed, as
     * the form on that page did, instead of showing them as fields to edit.
     *
     * @param params     parameter values, keyed by parameter name
     * @param queryField the view's target field ({@link View#getQueryField()}), or null
     * @return the parameters a resource page fills in, with their values
     */
    public static Multimap<String, String> filledByResourcePage(Multimap<String, String> params, String queryField) {
        Multimap<String, String> filled = ArrayListMultimap.create();
        for (Map.Entry<String, String> e : params.entries()) {
            if (isFilledByResourcePage(e.getKey(), queryField)) filled.put(e.getKey(), e.getValue());
        }
        return filled;
    }

    public QueryFormPanel(String id, ViewDisplay viewDisplay, Multimap<String, String> fixedParams) {
        this(id, viewDisplay, fixedParams, null, null);
    }

    /**
     * Constructs a QueryFormPanel with initial field values.
     *
     * @param id            the Wicket component ID
     * @param viewDisplay   the view display of the query-form view
     * @param fixedParams   parameter values fixed by the page context (auto-filled, not
     *                      shown as form fields), keyed by parameter name
     * @param initialValues values to pre-fill the form fields with (e.g. the previously
     *                      submitted ones), keyed by parameter name; may be null
     * @param pageResource  the resource whose page the panel is on; non-null makes the
     *                      panel carry the standard view-display dropdown menu (null on
     *                      the view-results page, where the results part carries it)
     */
    public QueryFormPanel(String id, ViewDisplay viewDisplay, Multimap<String, String> fixedParams, Multimap<String, String> initialValues, AbstractResourceWithProfile pageResource) {
        super(id);
        final View view = viewDisplay.getView();
        GrlcQuery query = view.getQuery();

        add(new Label("label", viewDisplay.getTitle()));

        if (pageResource != null && viewDisplay.getNanopubId() != null) {
            // The view's result actions become the top entries of the dropdown, as on
            // regular view displays; the target field is pre-filled with the page's
            // resource (there are no query results here to map values from).
            List<QueryResult.MenuAction> menuActions = new ArrayList<>();
            for (IRI actionIri : view.getViewResultActionList()) {
                if (!SpaceMemberRole.isViewerEntitled(view.getActionVisibleTo(actionIri), pageResource, null)) continue;
                Template t = view.getTemplateForAction(actionIri);
                if (t == null) continue;
                String targetField = view.getTemplateTargetFieldForAction(actionIri);
                if (targetField == null) targetField = "resource";
                String label = view.getLabelForAction(actionIri);
                if (label == null) label = "action...";
                if (!label.endsWith("...")) label += "...";
                PageParameters actionParams = new PageParameters().set("template", t.getId())
                        .set("param_" + targetField, pageResource.getId())
                        .set("context", pageResource.getId())
                        .set("template-version", "latest");
                menuActions.add(new QueryResult.MenuAction(label, PublishPage.class, actionParams));
            }
            add(new ViewDisplayMenu("np", viewDisplay, new QueryRef(query.getQueryId(), fixedParams), pageResource, menuActions));
        } else {
            add(new Label("np").setVisible(false));
        }

        form = new NanodashForm<Void>("form") {

            @Override
            protected void onSubmit() {
                PageParameters params = new PageParameters();
                params.set("view", view.getId());
                for (Map.Entry<String, String> e : fixedParams.entries()) {
                    params.add("queryparam_" + e.getKey(), e.getValue());
                }
                for (QueryParamField f : paramFields) {
                    for (String v : f.getValues()) {
                        params.add("queryparam_" + f.getParamName(), v);
                    }
                }
                // Carry the navigation context along, so the results page shows the
                // "< [resource]" back-crumb of the page the search started from.
                if (getPage() instanceof NanodashPage page) {
                    NavigationContext.withContext(params, page.getContextId());
                }
                setResponsePage(ViewResultsPage.class, params);
            }

            @Override
            protected void onError() {
                // Move validation messages to the session: on a resource page this
                // panel sits in ViewList's ListView, which recreates it on the error
                // re-render, discarding component-scoped messages (they also wouldn't
                // survive the auto-refresh redirect). Session-scoped ones render in
                // the recreated panel's feedback panel and are cleared after showing.
                for (QueryParamField f : paramFields) {
                    for (FeedbackMessage fm : f.getFormComponent().getFeedbackMessages()) {
                        getSession().error(String.valueOf(fm.getMessage()));
                    }
                    f.getFormComponent().getFeedbackMessages().clear();
                }
            }

        };
        form.setOutputMarkupId(true);

        paramFields = new ArrayList<>();
        for (String p : query.getPlaceholdersList()) {
            // Magic placeholders are bound from the session, fixed ones from the page context.
            if (MagicQueryParams.isMagic(p)) continue;
            String paramName = QueryTemplate.getParamName(p);
            if (fixedParams.containsKey(paramName)) continue;
            QueryParamField field = new QueryParamField("paramfield", p);
            if (initialValues != null) {
                for (String v : initialValues.get(paramName)) {
                    field.putValue(v);
                }
            }
            if (!field.isOptional()) {
                // Let the browser catch the empty-mandatory case before it reaches
                // the server (same pattern as the basic search forms).
                field.getFormComponent().add(AttributeModifier.replace("required", "required"));
            }
            paramFields.add(field);
        }
        WebMarkupContainer paramContainer = new WebMarkupContainer("params");
        paramContainer.add(new ListView<QueryParamField>("paramfields", paramFields) {

            protected void populateItem(ListItem<QueryParamField> item) {
                item.add(item.getModelObject());
            }

        });
        paramContainer.setVisible(!paramFields.isEmpty());
        form.add(paramContainer);
        // On the standalone results page a form without any fields is redundant (the
        // results are already shown); embedded on a resource page it stays, since its
        // Search button is what leads to the full results page.
        form.setVisible(!(paramFields.isEmpty() && pageResource == null));
        add(form);

        feedbackPanel = new FeedbackPanel("feedback");
        feedbackPanel.setOutputMarkupId(true);
        add(feedbackPanel);
    }

}
