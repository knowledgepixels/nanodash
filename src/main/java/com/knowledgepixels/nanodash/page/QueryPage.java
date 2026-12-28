package com.knowledgepixels.nanodash.page;

import com.knowledgepixels.nanodash.NavigationContext;
import com.github.jsonldjava.shaded.com.google.common.base.Charsets;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.knowledgepixels.nanodash.ApiCache;
import com.knowledgepixels.nanodash.GrlcQuery;
import com.knowledgepixels.nanodash.QueryLoadException;
import com.knowledgepixels.nanodash.Utils;
import com.knowledgepixels.nanodash.ViewDisplay;
import com.knowledgepixels.nanodash.component.QueryParamField;
import com.knowledgepixels.nanodash.component.QueryResultRdf;
import com.knowledgepixels.nanodash.component.QueryResultTableBuilder;
import com.knowledgepixels.nanodash.component.RdfResultComponent;
import com.knowledgepixels.nanodash.component.TitleBar;
import com.knowledgepixels.nanodash.component.NanodashForm;
import org.apache.wicket.Component;
import org.eclipse.rdf4j.model.Model;
import org.apache.wicket.RestartResponseException;
import org.apache.wicket.feedback.FeedbackMessage;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.link.BookmarkablePageLink;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.markup.html.form.AjaxButton;
import org.apache.wicket.markup.html.link.ExternalLink;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.request.IRequestParameters;
import org.apache.wicket.markup.html.panel.FeedbackPanel;
import org.apache.wicket.request.mapper.parameter.INamedParameters.NamedPair;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.util.string.StringValue;
import org.nanopub.extra.services.QueryRef;

import java.net.URLEncoder;
import java.util.List;

/**
 * Page for displaying a query and its parameters, allowing users to run the query with specified parameters.
 */
public class QueryPage extends NanodashPage {

    /**
     * The mount path for this page.
     */
    public static final String MOUNT_PATH = "/query";

    /**
     * Prefix of the generic ("portable") nanopub-query service URLs that w3id-redirect to
     * whatever concrete query instance is current. These appear both as a query's endpoint and
     * inside SPARQL bodies (e.g. {@code SERVICE} clauses); for the YasGUI link they are rewritten
     * to a concrete instance so the browser-based editor can run them.
     */
    private static final String GENERIC_QUERY_SERVICE_PREFIX = "https://w3id.org/np/l/nanopub-query-1.1/";

    private final Form<Void> form;
    private final List<QueryParamField> paramFields;
    private final FeedbackPanel feedbackPanel;

    /**
     * {@inheritDoc}
     */
    @Override
    public String getMountPath() {
        return MOUNT_PATH;
    }

    @Override
    public boolean hasFullWidthContent() {
        return true;
    }

    /**
     * Constructor for the QueryPage.
     *
     * @param parameters The page parameters, which should include the query ID and any query parameters.
     */
    public QueryPage(final PageParameters parameters) {
        super(parameters);

        String id = parameters.get("id").toString();
        final String queryId = parameters.get("runquery").toString();
        if (id == null) id = queryId;

        // The query is resolved before anything is built, because there is no page to show
        // without it. Queries are published by anyone, so one that can't be loaded — a broken
        // identifier, a nanopublication that isn't there, invalid SPARQL — is a normal thing to
        // run into here, and saying what is wrong with it beats failing to build the page (#284).
        GrlcQuery q;
        try {
            q = GrlcQuery.load(id);
        } catch (QueryLoadException ex) {
            throw new RestartResponseException(ErrorPage.class, new PageParameters()
                    .set(ErrorPage.MESSAGE_PARAM, ex.getMessage())
                    .set(ErrorPage.KIND_PARAM, ex.getKind().getParamValue()));
        }
        if (!q.getQueryId().equals(id)) {
            throw new RestartResponseException(getClass(), parameters.set("id", q.getQueryId()));
        }

        final Multimap<String, String> queryParams = ArrayListMultimap.create();
        for (NamedPair param : parameters.getAllNamed()) {
            if (!param.getKey().startsWith("queryparam_")) continue;
            queryParams.put(param.getKey().replaceFirst("queryparam_", ""), param.getValue());
        }

        add(new TitleBar("titlebar", this));
        add(new Label("pagetitle", "Query Info" + titleSuffix()));
        add(new Label("querylabel", q.getLabel()));
        add(new BookmarkablePageLink<Void>("np", ExplorePage.class, new PageParameters().set("id", q.getNanopub().getUri().stringValue()))
                .add(NavigationContext.pageContextFallback()));
        // TODO Replace hard-coded domain with dynamic solution:
        add(new ExternalLink("openapi-this", "https://query.knowledgepixels.com/openapi/?url=spec/" + id));
        add(new ExternalLink("openapi-latest", "https://query.knowledgepixels.com/openapi/?url=spec/" + id + "%3Fapi-version=latest"));
        add(new Label("querydesc", q.getDescription()));
        // This page shows exactly the version it is asked for. Where the governing space of
        // the query has moved on, e.g. for a query that a space pinned at an earlier version,
        // the page points to the version that is in use now.
        GrlcQuery governed = q.getGovernedVersion();
        WebMarkupContainer newerVersion = new WebMarkupContainer("newerversion");
        newerVersion.setVisible(!governed.getQueryId().equals(q.getQueryId()));
        newerVersion.add(new BookmarkablePageLink<Void>("newerversion-link", QueryPage.class, new PageParameters().set("id", governed.getQueryId())));
        add(newerVersion);

        form = new NanodashForm<Void>("form") {

            @Override
            protected void onConfigure() {
                super.onConfigure();
                form.getFeedbackMessages().clear();
            }

            @Override
            protected void onSubmit() {
                try {
                    PageParameters params = new PageParameters();
                    params.set("runquery", q.getQueryId());
                    for (QueryParamField f : paramFields) {
                        for (String v : f.getValues()) {
                            params.add("queryparam_" + f.getParamName(), v);
                        }
                    }
                    setResponsePage(QueryPage.class, params);
                } catch (Exception ex) {
                    String message = ex.getClass().getName();
                    if (ex.getMessage() != null) message = ex.getMessage();
                    feedbackPanel.error(message);
                }
            }

            @Override
            protected void onValidate() {
                super.onValidate();
                for (QueryParamField f : paramFields) {
                    f.getFormComponent().processInput();
                    for (FeedbackMessage fm : f.getFormComponent().getFeedbackMessages()) {
                        form.getFeedbackMessages().add(fm);
                    }
                }
            }

        };
        form.setOutputMarkupId(true);

        WebMarkupContainer paramContainer = new WebMarkupContainer("params");

        paramFields = q.createParamFields("paramfield");
        for (QueryParamField f : paramFields) {
            for (StringValue parameter : parameters.getValues("queryparam_" + f.getParamName())) {
                f.putValue(parameter.toString().replaceFirst("\\s*$", ""));
            }
        }
        paramContainer.add(new ListView<QueryParamField>("paramfields", paramFields) {

            protected void populateItem(ListItem<QueryParamField> item) {
                item.add(item.getModelObject());
            }

        });
        paramContainer.setVisible(!paramFields.isEmpty());
        form.add(paramContainer);

        form.add(new AjaxButton("yasgui", form) {

            @Override
            protected void onSubmit(AjaxRequestTarget target) {
                IRequestParameters params = getRequest().getPostParameters();
                for (QueryParamField f : paramFields) {
                    StringValue input = params.getParameterValue(f.getFormComponent().getInputName());
                    f.clearValue();
                    if (!input.isNull() && !input.isEmpty()) {
                        f.putValue(input.toString());
                    }
                }
                String sparql = q.expandQuery(paramFields);
                boolean allSet = GrlcQuery.allMandatoryFieldsSet(paramFields);
                if (!allSet) {
                    sparql = "'auto_execution_blocker: Fill in placeholders below, then remove this line to run the query'\n\n" + sparql;
                }
                // Point the generic query-service URLs (e.g. SERVICE clauses) at a concrete
                // instance so they resolve in the browser-based YasGUI editor.
                String queryUrl = Utils.getMainQueryUrl();
                sparql = sparql.replace(GENERIC_QUERY_SERVICE_PREFIX, queryUrl);
                String editLink = q.getEndpoint().stringValue().replaceFirst("^.*/repo/", queryUrl + "tools/")
                    + "/yasgui.html#query=" + URLEncoder.encode(sparql, Charsets.UTF_8);
                // The endpoint is whatever the query nanopublication says it is, so it is opened
                // only if it is a web address, and written into the script fully escaped.
                if (Utils.isHttpUrl(editLink)) {
                    target.appendJavaScript("window.location.href=" + Utils.toJsString(editLink) + ";");
                }
            }

        }.setDefaultFormProcessing(false));

        add(form);

        feedbackPanel = new FeedbackPanel("feedback");
        feedbackPanel.setOutputMarkupId(true);
        add(feedbackPanel);

        if (queryId == null) {
            add(new Label("resulttable").setVisible(false));
        } else if (q.isConstructQuery()) {
            QueryRef constructQueryRef = new QueryRef(queryId, queryParams);
            Model rdfModel = ApiCache.retrieveRdfModelAsync(constructQueryRef);
            if (rdfModel != null) {
                add(new QueryResultRdf("resulttable", rdfModel));
            } else {
                add(new RdfResultComponent("resulttable", constructQueryRef) {
                    @Override
                    public Component getRdfResultComponent(String markupId, Model model) {
                        return new QueryResultRdf(markupId, model);
                    }
                });
            }
        } else {
            add(QueryResultTableBuilder.create("resulttable", new QueryRef(queryId, queryParams), new ViewDisplay(20)).plain(true).build());
        }
    }

    /**
     * <p>hasAutoRefreshEnabled.</p>
     *
     * @return a boolean
     */
    protected boolean hasAutoRefreshEnabled() {
        return true;
    }

    /**
     * {@inheritDoc}
     * <p>
     * A query's details, which its own nanopublication page covers.
     */
    @Override
    protected boolean isIndexable() {
        return false;
    }
}
