package com.knowledgepixels.nanodash.connector;

import java.util.ArrayList;
import java.util.List;

import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.image.Image;
import org.apache.wicket.markup.html.link.BookmarkablePageLink;
import org.apache.wicket.markup.html.link.ExternalLink;
import org.apache.wicket.markup.repeater.Item;
import org.apache.wicket.markup.repeater.data.DataView;
import org.apache.wicket.markup.repeater.data.ListDataProvider;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.request.resource.PackageResourceReference;
import org.eclipse.rdf4j.model.IRI;
import org.nanopub.Nanopub;
import org.nanopub.extra.services.ApiResponse;
import org.nanopub.extra.services.ApiResponseEntry;
import org.nanopub.extra.services.QueryRef;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.knowledgepixels.nanodash.ApiCache;
import com.knowledgepixels.nanodash.NanodashPreferences;
import com.knowledgepixels.nanodash.NanodashSession;
import com.knowledgepixels.nanodash.domain.User;
import com.knowledgepixels.nanodash.Utils;
import com.knowledgepixels.nanodash.component.TitleBar;
import com.knowledgepixels.nanodash.page.OrcidLoginPage;
import com.knowledgepixels.nanodash.page.PublishPage;

/**
 * Overview page for a connector journal.
 */
public class GenOverviewPage extends ConnectorPage {

    private static final Logger logger = LoggerFactory.getLogger(GenOverviewPage.class);

    /**
     * The mount path for this page.
     */
    public static final String MOUNT_PATH = "/connector";

    // How long the page waits for the query of one of its lists. The queries normally answer
    // well within a second; a list whose query takes longer than this, or fails, is shown
    // with a note in its place instead of keeping the request waiting.
    private static final long MAX_SECTION_WAIT_MS = 10 * 1000;

    private ConnectorConfig config;

    /**
     * Constructor for the overview page.
     *
     * @param params the page parameters, which should contain the journal ID
     */
    public GenOverviewPage(PageParameters params) {
        super(params);
        final String journalId = params.get("journal").toString();
        config = ConnectorConfig.get(journalId);

        add(new TitleBar("titlebar", this));
        add(new Image("logo", new PackageResourceReference(getConfig().getClass(), getConfig().getLogoFileName())));

        if (getConfig().getTechnicalEditorIds().contains(NanodashSession.get().getUserIri())) {
            WebMarkupContainer technicalEditorActions = new WebMarkupContainer("technical-editor-actions");

            technicalEditorActions.add(new BookmarkablePageLink<Void>("publish-article-metadata", PublishPage.class,
                    new PageParameters().set("template", "https://w3id.org/np/RA48p4Ct8tWL--rIc1Dcr2BcYpW_7X1pfuv_2LK3anolY")
                            .set("template-version", "latest")
                            .set("param_journal", getConfig().getJournalIssn())
                            .set("param_journal-title", getConfig().getJournalName())
                            .set("prtemplate", "https://w3id.org/np/RAekcN47h13fk6ZK4XiObgGgk-qB01sLOjyGyhMCq_jT4")
                            .set("pitemplate1", "https://w3id.org/np/RA5R_qv3VsZIrDKd8Mr37x3HoKCsKkwN5tJVqgQsKhjTE")
                            .set("piparam1_type", getConfig().getNanopubType() == null ? "" : getConfig().getNanopubType().stringValue())
                            .set("pitemplate2", "https://w3id.org/np/RA16U9Wo30ObhrK1NzH7EsmVRiRtvEuEA_Dfc-u8WkUCA")
                            .set("target-namespace", getConfig().getTargetNamespace() == null ? "https://w3id.org/np/" : getConfig().getTargetNamespace())
            ));
            add(technicalEditorActions);
        } else {
            add(new WebMarkupContainer("technical-editor-actions").setVisible(false));
        }

        try {

            final WebMarkupContainer c = new WebMarkupContainer("owncandidates-component");
            c.setOutputMarkupId(true);
            add(c);

            if (NanodashSession.get().getUserIri() != null) {
                QueryRef queryRef = new QueryRef(getConfig().getCandidateNanopubsApiCall(), "creator", NanodashSession.get().getUserIri().stringValue());
                // TODO Load this in an AJAX way:
                ApiResponse resp = ApiCache.retrieveResponseWithin(queryRef, MAX_SECTION_WAIT_MS);
                c.add(unavailableNote("owncandidates-unavailable", resp));

                final List<ApiResponseEntry> listData = new ArrayList<ApiResponseEntry>();
                final ArrayList<ApiResponseEntry> fullList = new ArrayList<>();
                for (ApiResponseEntry a : entriesOf(resp)) {
                    if (listData.size() < 10) listData.add(a);
                    // TODO This will become inefficient at some point:
                    fullList.add(a);
                }

                c.add(new DataView<ApiResponseEntry>("own", new ListDataProvider<ApiResponseEntry>(listData)) {

                    @Override
                    protected void populateItem(Item<ApiResponseEntry> item) {
                        ApiResponseEntry e = item.getModelObject();
                        PageParameters params = new PageParameters().set("journal", journalId).set("id", e.get("np")).set("mode", "author");
                        BookmarkablePageLink<Void> l = new BookmarkablePageLink<Void>("ownlink", GenNanopubPage.class, params);
                        l.add(new Label("ownlinktext", "\"" + e.get("label") + "\""));
                        item.add(l);
                        String pubkeyhash = Utils.createSha256HexHash(e.get("pubkey"));
                        String username = User.getShortDisplayNameForPubkeyhash(null, pubkeyhash);
                        item.add(new Label("ownnote", "by " + username + " on " + e.get("date").substring(0, 10)));
                    }

                });

                c.add(new AjaxLink<>("allowncandidates") {

                    @Override
                    public void onClick(AjaxRequestTarget target) {
                        try {
                            listData.clear();
                            listData.addAll(fullList);
                            target.add(c);
                            setVisible(false);
                            target.add(this);
                        } catch (Exception ex) {
                            logger.error("Error showing all candidates", ex);
                        }
                    }

                }.setVisible(fullList.size() > 10));

                add(new BookmarkablePageLink<Void>("create-new", GenSelectPage.class, params));
            } else {
                c.add(new Label("allowncandidates", "").setVisible(false));
                c.add(new Label("owncandidates-unavailable", "").setVisible(false));
                c.add(new Label("own", "").setVisible(false));
                if (NanodashPreferences.get().isOrcidLoginMode()) {
                    String loginUrl = OrcidLoginPage.getOrcidLoginUrl(getMountPath(), getPageParameters());
                    add(new ExternalLink("create-new", loginUrl, "Login to See More"));
                } else {
                    add(new ExternalLink("create-new", Utils.getUrlWithParameters(getMountPath(), getPageParameters()), "Complete Your Profile to See More"));
                }
            }
        } catch (Exception ex) {
            logger.error("Error in own candidates section", ex);
        }

        try {
            final WebMarkupContainer c = new WebMarkupContainer("candidates-component");
            c.setOutputMarkupId(true);
            add(c);

            QueryRef queryRef = new QueryRef(getConfig().getCandidateNanopubsApiCall());
            // TODO Load this in an AJAX way:
            ApiResponse resp = ApiCache.retrieveResponseWithin(queryRef, MAX_SECTION_WAIT_MS);
            c.add(unavailableNote("candidates-unavailable", resp));

            final List<ApiResponseEntry> listData = new ArrayList<ApiResponseEntry>();
            final ArrayList<ApiResponseEntry> fullList = new ArrayList<>();
            for (ApiResponseEntry a : entriesOf(resp)) {
                if (listData.size() < 10) listData.add(a);
                // TODO This will become inefficient at some point:
                fullList.add(a);
            }

            c.add(new DataView<ApiResponseEntry>("candidates", new ListDataProvider<ApiResponseEntry>(listData)) {

                @Override
                protected void populateItem(Item<ApiResponseEntry> item) {
                    ApiResponseEntry e = item.getModelObject();
                    PageParameters params = new PageParameters().set("journal", journalId).set("id", e.get("np")).set("mode", "candidate");
                    BookmarkablePageLink<Void> l = new BookmarkablePageLink<Void>("candidatelink", GenNanopubPage.class, params);
                    l.add(new Label("candidatelinktext", "\"" + e.get("label") + "\""));
                    item.add(l);
                    String pubkeyhash = Utils.createSha256HexHash(e.get("pubkey"));
                    String username = User.getShortDisplayNameForPubkeyhash(null, pubkeyhash);
                    item.add(new Label("candidatenote", "by " + username + " on " + e.get("date").substring(0, 10)));
                }

            });

            c.add(new AjaxLink<>("allcandidates") {

                @Override
                public void onClick(AjaxRequestTarget target) {
                    try {
                        listData.clear();
                        listData.addAll(fullList);
                        target.add(c);
                        setVisible(false);
                        target.add(this);
                    } catch (Exception ex) {
                        logger.error("Error in all candidates click", ex);
                    }
                }

            }.setVisible(fullList.size() > 10));

        } catch (Exception ex) {
            logger.error("Error in candidates section", ex);
        }

        if (getConfig().getAcceptedNanopubsApiCall() != null) {
            try {
                final WebMarkupContainer c = new WebMarkupContainer("accepted-component");
                c.setOutputMarkupId(true);
                add(c);

                QueryRef queryRef = new QueryRef(getConfig().getAcceptedNanopubsApiCall());
                // TODO Load this in an AJAX way:
                ApiResponse resp = ApiCache.retrieveResponseWithin(queryRef, MAX_SECTION_WAIT_MS);
                c.add(unavailableNote("accepted-unavailable", resp));

                final List<ApiResponseEntry> listData = new ArrayList<ApiResponseEntry>();
                final ArrayList<ApiResponseEntry> fullList = new ArrayList<>();
                for (ApiResponseEntry a : entriesOf(resp)) {
                    if (listData.size() < 10) listData.add(a);
                    // TODO This will become inefficient at some point:
                    fullList.add(a);
                }

                c.add(new DataView<ApiResponseEntry>("accepted", new ListDataProvider<ApiResponseEntry>(listData)) {

                    @Override
                    protected void populateItem(Item<ApiResponseEntry> item) {
                        ApiResponseEntry e = item.getModelObject();
                        PageParameters params = new PageParameters().set("journal", journalId).set("id", e.get("np")).set("mode", "final");
                        BookmarkablePageLink<Void> l = new BookmarkablePageLink<Void>("acceptedlink", GenNanopubPage.class, params);
                        l.add(new Label("acceptedlinktext", "\"" + e.get("label") + "\""));
                        item.add(l);
                        IRI firstAuthorIri = Utils.vf.createIRI(e.get("firstAuthor"));

                        // TODO Move this user name extraction to a helper method:
                        String username;
                        if (User.getName(firstAuthorIri) != null) {
                            username = User.getShortDisplayName(firstAuthorIri);
                        } else {
                            try {
                                Nanopub np = Utils.getAsNanopub(e.get("np"));
                                username = Utils.getFoafNameMap(np).get(e.get("firstAuthor"));
                            } catch (Exception ex) {
                                logger.error("Error getting FOAF name for {} in {}", e.get("firstAuthor"), e.get("np"), ex);
                                username = User.getShortDisplayName(firstAuthorIri);
                            }
                        }

                        item.add(new Label("acceptednote", "by " + username + " on " + e.get("date").substring(0, 10)));
                    }

                });

                c.add(new AjaxLink<>("allaccepted") {

                    @Override
                    public void onClick(AjaxRequestTarget target) {
                        try {
                            listData.clear();
                            listData.addAll(fullList);
                            target.add(c);
                            setVisible(false);
                            target.add(this);
                        } catch (Exception ex) {
                            logger.error("Error showing all accepted", ex);
                        }
                    }

                }.setVisible(fullList.size() > 10));

            } catch (Exception ex) {
                logger.error("Error in accepted section", ex);
            }
        }

        if (getConfig().getGeneralReactionsApiCall() != null) {
            try {
                final WebMarkupContainer c = new WebMarkupContainer("reactions-component");
                c.setOutputMarkupId(true);
                add(c);

                QueryRef queryRef = new QueryRef(getConfig().getGeneralReactionsApiCall());
                // TODO Load this in an AJAX way:
                ApiResponse resp = ApiCache.retrieveResponseWithin(queryRef, MAX_SECTION_WAIT_MS);
                c.add(unavailableNote("reactions-unavailable", resp));

                final List<ApiResponseEntry> listData = new ArrayList<ApiResponseEntry>();
                final ArrayList<ApiResponseEntry> fullList = new ArrayList<>();
                for (ApiResponseEntry a : entriesOf(resp)) {
                    if (listData.size() < 10) listData.add(a);
                    // TODO This will become inefficient at some point:
                    fullList.add(a);
                }

                c.add(new DataView<ApiResponseEntry>("reactions", new ListDataProvider<ApiResponseEntry>(listData)) {

                    @Override
                    protected void populateItem(Item<ApiResponseEntry> item) {
                        ApiResponseEntry e = item.getModelObject();
                        PageParameters params = new PageParameters().set("journal", journalId).set("id", e.get("ref_np")).set("mode", "candidate");
                        BookmarkablePageLink<Void> l = new BookmarkablePageLink<Void>("reactionlink", GenNanopubPage.class, params);
                        l.add(new Label("reactionlinktext", "\"" + e.get("comment") + "\""));
                        item.add(l);
                        String pubkeyhash = Utils.createSha256HexHash(e.get("pubkey"));
                        String username = User.getShortDisplayNameForPubkeyhash(null, pubkeyhash);
                        item.add(new Label("reactionnote", "by " + username + " on " + e.get("date").substring(0, 10)));
                    }

                });

                c.add(new AjaxLink<>("allreactions") {

                    @Override
                    public void onClick(AjaxRequestTarget target) {
                        try {
                            listData.clear();
                            listData.addAll(fullList);
                            target.add(c);
                            setVisible(false);
                            target.add(this);
                        } catch (Exception ex) {
                            logger.error("Error showing all reactions", ex);
                        }
                    }

                }.setVisible(fullList.size() > 10));

            } catch (Exception ex) {
                logger.error("Error in reactions section", ex);
            }
        }

        add(new Label("pagetitle", config.getJournalName() + "" + titleSuffix()));
        add(new Label("journal-name-title", config.getJournalName()));
        add(new ExternalLink("journal-link", config.getJournalUrl(), config.getJournalName()));
        add(new Label("extra-instructions", config.getExtraInstructions()).setEscapeModelStrings(false));

        if (getConfig().getGeneralReactionsApiCall() == null) {
            // TODO Fix this in OverviewPage code once refactoring is finished:
            add(new Label("reactions-component").setVisible(false));
        }
        add(new ExternalLink("support-link", "mailto:contact-project+knowledgepixels-support-desk@incoming.gitlab.com?subject=[" + config.getJournalAbbrev() + "%20general]%20my%20problem/question&body=type%20your%20problem/question%20here"));
    }

    /**
     * The entries to list for a query's response, which is none when there is no response.
     *
     * @param resp the response, or null if none could be retrieved
     * @return the entries of the response
     */
    static List<ApiResponseEntry> entriesOf(ApiResponse resp) {
        return resp == null ? List.of() : resp.getData();
    }

    /**
     * The note that stands in for a list whose query gave no response, so that such a list
     * is not mistaken for one with nothing in it.
     *
     * @param id   the markup id of the note
     * @param resp the response, or null if none could be retrieved
     * @return the note, visible only when there is no response
     */
    static Label unavailableNote(String id, ApiResponse resp) {
        Label note = new Label(id, "This list could not be loaded right now. Please try again later.");
        note.setVisible(resp == null);
        return note;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getMountPath() {
        return MOUNT_PATH;
    }

}
