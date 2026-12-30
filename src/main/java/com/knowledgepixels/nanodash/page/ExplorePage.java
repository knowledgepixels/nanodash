package com.knowledgepixels.nanodash.page;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.knowledgepixels.nanodash.*;
import com.knowledgepixels.nanodash.component.*;
import com.knowledgepixels.nanodash.domain.AbstractResourceWithProfile;
import com.knowledgepixels.nanodash.domain.IndividualAgent;
import com.knowledgepixels.nanodash.domain.Space;
import com.knowledgepixels.nanodash.domain.User;
import com.knowledgepixels.nanodash.repository.MaintainedResourceRepository;
import com.knowledgepixels.nanodash.repository.SpaceRepository;
import org.nanopub.extra.services.GovernedVersions;
import org.nanopub.templates.Template;
import jakarta.servlet.http.HttpServletRequest;
import net.trustyuri.TrustyUriUtils;
import org.apache.wicket.RestartResponseException;
import org.apache.wicket.markup.head.IHeaderResponse;
import org.apache.wicket.markup.head.JavaScriptHeaderItem;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.link.BookmarkablePageLink;
import org.apache.wicket.markup.html.link.ExternalLink;
import org.apache.wicket.model.Model;
import org.apache.wicket.request.flow.RedirectToUrlException;
import org.apache.wicket.request.http.WebResponse;
import org.apache.wicket.request.http.flow.AbortWithHttpErrorCodeException;
import org.apache.wicket.request.mapper.parameter.INamedParameters.NamedPair;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.commonjava.mimeparse.MIMEParse;
import org.eclipse.rdf4j.model.IRI;
import org.eclipse.rdf4j.model.Statement;
import org.eclipse.rdf4j.model.vocabulary.DCTERMS;
import org.eclipse.rdf4j.model.vocabulary.RDF;
import org.eclipse.rdf4j.model.vocabulary.SKOS;
import org.nanopub.Nanopub;
import org.nanopub.NanopubUtils;
import org.nanopub.extra.security.SignatureUtils;
import org.nanopub.extra.services.ApiResponse;
import org.nanopub.extra.services.QueryRef;
import org.nanopub.vocabulary.KPXL_GRLC;
import org.nanopub.vocabulary.NTEMPLATE;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * ExplorePage is a page that allows users to explore a specific Nanopublication or Thing.
 */
public class ExplorePage extends NanodashPage {

    private static final Logger logger = LoggerFactory.getLogger(ExplorePage.class);

    /**
     * The mount path for this page.
     */
    public static final String MOUNT_PATH = "/explore";

    private static final String DESCRIBED_IN_VIEW = "https://w3id.org/np/RAMH_7qMY-jmgXr2jqqk5F_XW7t2k2n3NCB6LtoKEXDzY/described-in-view";
    private static final String CLASSES_VIEW = "https://w3id.org/np/RAHPtR1VriEW09tcvZhrM8Dr3vE1JnMWWi9-ajKJWNOJs/classes-view";
    private static final String INSTANCES_VIEW = "https://w3id.org/np/RABXfsNoT_RYlk8LpDmKfJ2poSlvIGk3jgq4DkR4YLAps/instances-view";
    private static final String TEMPLATES_VIEW = "https://w3id.org/np/RAP0-S9PUUVF1rQiqo8vq8z6XWsXkeGBUo60DJf8JsXsc/templates-view";

    /**
     * What the page says when even the references view finds nothing: the thing is not
     * mentioned anywhere, rather than this one view having come up empty.
     */
    private static final String NOTHING_KNOWN_NOTE = "No nanopublication mentions this yet.";

    /**
     * The part-of relation as it was written by the term-defining templates for a long time:
     * {@code http://purl.org/dc/terms/partOf}, a term DCMI never defined — the intended one is
     * {@link DCTERMS#IS_PART_OF} (#511). Nanopublications are immutable, so the hundreds of
     * term definitions already published with it stay that way whatever the templates go on to
     * do, and a reader that only accepts the correct term would stop recognising all of them.
     * Read both, write only {@code dct:isPartOf} — the same way the published queries spell it
     * as {@code (dct:partOf|dct:isPartOf)}.
     */
    private static final IRI LEGACY_PART_OF = Utils.vf.createIRI("http://purl.org/dc/terms/partOf");

    /**
     * Whether the given predicate puts its subject inside the resource it points at, and so
     * makes the subject a part of it: a part of a whole, a version of a versioned resource, or
     * a concept in a scheme. Includes {@link #LEGACY_PART_OF}, which is how the term-defining
     * templates wrote the part-of relation for a long time.
     *
     * @param predicate the predicate of a statement about the explored resource
     * @return true if it declares membership of the object resource
     */
    static boolean declaresMembership(IRI predicate) {
        return predicate.equals(DCTERMS.IS_PART_OF)
                || predicate.equals(LEGACY_PART_OF)
                || predicate.equals(DCTERMS.IS_VERSION_OF)
                || predicate.equals(SKOS.IN_SCHEME);
    }

    /**
     * Whether an id can be explored: an absolute IRI, or a nanopublication's artifact code,
     * optionally followed by a suffix. w3id.org forwards a sub-IRI of a nanopublication such as
     * {@code https://w3id.org/np/RA…/declaration} as {@code RA…/declaration}, so the suffix
     * must be allowed (see issue #780); bare strings like {@code download-rdf} are not.
     *
     * @param id the id parameter of an explore URL
     * @return true if it names something to explore
     */
    public static boolean isExplorableId(String id) {
        return id != null && (id.contains("://") || id.matches("^RA[A-Za-z0-9-_]{43}.*"));
    }

    /**
     * Forwards to the page a resource has of its own — a space, a maintained resource, a user —
     * if the given id names one, so that a known resource is shown there (on its default Content
     * tab) rather than as a generic explored IRI.
     * <p>
     * Called twice, because an id can arrive in a form no repository is keyed on. The resource
     * repositories hold full IRIs, while a nanopublication sub-IRI reaches us as the
     * artifact-code form {@code RA…/templateKind}: that is what w3id.org redirects
     * {@code https://w3id.org/np/RA…/templateKind} to, and it is the form every real visit to a
     * maintained version-independent IRI arrives in. The second call therefore comes once {@code initPage} has
     * expanded such an id to the nanopublication's own namespace, which is what finally makes a
     * governed template or view registered as a maintained resource land on its page under
     * the space (issue #780). The first call keeps the already-canonical ids on the fast path,
     * before any lookup over the network.
     * <p>
     * Thrown from, rather than returning, the forward: the page being built is discarded, as with
     * the part-page forwards further down {@code initPage}, so it is safe to call after components
     * have been added.
     *
     * @param id the explored id, as it arrived or once expanded
     */
    private void forwardIfOwnPageExists(String id) {
        // A just-published nanopublication is shown as published, whatever it introduces.
        if (publishedNanopub != null) return;
        if (SpaceRepository.get().findById(id) != null) {
            throw new RestartResponseException(SpacePage.class, new PageParameters().set("id", id));
        } else if (MaintainedResourceRepository.get().findById(id) != null) {
            throw new RestartResponseException(MaintainedResourcePage.class, new PageParameters().set("id", id));
        } else if (User.getUserData().isUser(id)) {
            throw new RestartResponseException(UserPage.class, new PageParameters().set("id", id));
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getMountPath() {
        return MOUNT_PATH;
    }

    private Nanopub publishedNanopub = null;

    private RdfSource rdfSource = null;
    private String canonicalId = null;
    private boolean indexable = true;

    // Whether the Content/Explore tab strip was shown. It is not for a plain term, whose
    // single page now holds both what the strip used to split; the "tab" parameter is then
    // dropped from the canonical URL so that ?tab=explore does not canonicalise to itself.
    private boolean tabsShown = false;

    /**
     * Constructor for ExplorePage.
     *
     * @param parameters Page parameters containing the ID of the Nanopublication or Thing to explore.
     */
    public ExplorePage(final PageParameters parameters) {
        super(parameters);
        add(new Label("publish-confirm-panel").setVisible(false));
        initPage();
    }

    public ExplorePage(final Nanopub publishedNanopub, final PageParameters parameters) {
        // Flag the just-published nanopub so the uniform "successfully published"
        // message (and the "missing introduction" hint) render in the title bar; see
        // JustPublishedMessagePanel.
        super(parameters.set("id", publishedNanopub.getUri()).set("just-published", publishedNanopub.getUri().stringValue()));
        this.publishedNanopub = publishedNanopub;

        // The success confirmation now lives in the title bar. The "publish another
        // with same template" buttons below are kept here for possible later
        // reactivation, but are not currently shown.
        WebMarkupContainer publishConfirmPanel = new WebMarkupContainer("publish-confirm-panel");
        publishConfirmPanel.setVisible(false);
        WebMarkupContainer missingIntroWarning = new WebMarkupContainer("missing-intro-warning");
        missingIntroWarning.add(new ExternalLink("profile-link", "."));
        publishConfirmPanel.add(missingIntroWarning);

        PageParameters plainLinkParams = new PageParameters();
        plainLinkParams.set("template", parameters.get("template"));
        if (!parameters.get("template-version").isEmpty()) {
            plainLinkParams.set("template-version", parameters.get("template-version"));
        }
        publishConfirmPanel.add(new BookmarkablePageLink<Void>("publish-another-link", PublishPage.class, plainLinkParams));

        PageParameters linkParams = new PageParameters(parameters);
        linkParams.remove("supersede");
        linkParams.remove("supersede-a");
        linkParams.remove("just-published");
        boolean publishAnotherFilledLinkVisible = false;
        for (NamedPair n : linkParams.getAllNamed()) {
            if (n.getKey().matches("(param|prparam|piparam[1-9][0-9]*)_.*")) {
                publishAnotherFilledLinkVisible = true;
                break;
            }
        }
        if (publishAnotherFilledLinkVisible) {
            publishConfirmPanel.add(new BookmarkablePageLink<Void>("publish-another-filled-link", PublishPage.class, linkParams));
        } else {
            publishConfirmPanel.add(new Label("publish-another-filled-link", "").setVisible(false));
        }
        add(publishConfirmPanel);

        initPage();
    }

    private void initPage() {
        PageParameters parameters = getPageParameters();

        // This page answers the same URL with HTML or with the nanopublication's RDF,
        // depending on the Accept header (see below), so a cache in between must keep the two
        // apart rather than serving one client the other's answer (issue #804).
        if (getResponse() instanceof WebResponse webResponse) {
            webResponse.setHeader("Vary", "Accept");
        }

        String tempRef = parameters.get("id").toString("");
        // Sometimes these Wicket session IDs end up here and they can mess up the query cache:
        tempRef = tempRef.replaceFirst(";jsessionid.*$", "");
        // There is nothing to explore without an id. Answering that plainly keeps a request
        // that lost the parameter -- a stale link, or an Ajax call to a page that is no longer
        // in the page store -- from failing as a server error.
        if (tempRef.isEmpty()) {
            throw new AbortWithHttpErrorCodeException(400, "Parameter 'id' is required");
        }
        if (!isExplorableId(tempRef)) {
            throw new AbortWithHttpErrorCodeException(400, "Not a valid IRI: " + tempRef);
        }

        String contextId = parameters.get("context").toString("");

        forwardIfOwnPageExists(tempRef);
        // Note: forwarding to the part page when the context is a maintained
        // resource is handled further down (after np resolution), gated on
        // actual part membership rather than the context type alone.

        ResourceTabs.Tab activeTab = ResourceTabs.activeFromParam(parameters);
        TitleBar titleBar = new TitleBar("titlebar", this);
        add(titleBar);

        WebMarkupContainer raw = new WebMarkupContainer("raw");
        add(raw);

        Map<String, String> nanopubParams = new HashMap<>();
        nanopubParams.put("ref", tempRef);
        Nanopub np = resolveNanopub(tempRef);
        boolean isNanopubId = (np != null);
        // An IRI minted with the ~~~ARTIFACTCODE~~~ marker outside the nanopublication's own
        // namespace, such as https://w3id.org/iadopt/variable/RA..., ends in the artifact code
        // just as the nanopublication's IRI does, but names the thing the nanopublication
        // introduces. It is shown as that thing, in its latest version, rather than as the
        // first version it was minted in -- which also keeps its own references on the
        // Explore tab instead of those of that nanopublication.
        if (isNanopubId && isMintedIn(np, tempRef)) {
            isNanopubId = false;
            np = getLatestThingNanopub(tempRef, np);
        }
        if (isNanopubId) {
            tempRef = np.getUri().stringValue();
        }
        if (np == null && tempRef.matches("^(.*[^A-Za-z0-9-_])?RA[A-Za-z0-9-_]{43}[^A-Za-z0-9-_].*$")) {
            np = Utils.getAsNanopub(tempRef.replaceFirst("^(.*[^A-Za-z0-9-_])?(RA[A-Za-z0-9-_]{43})[^A-Za-z0-9-_].*$", "$2"));
            if (np != null) {
                String npId = np.getUri().stringValue();
                tempRef = npId + tempRef.replaceFirst("^(.*[^A-Za-z0-9-_])?(RA[A-Za-z0-9-_]{43})([^A-Za-z0-9-_].*)$", "$3");
                // Now that the id carries the nanopublication's own namespace, it is one the
                // resource repositories are keyed on -- which the id as it arrived was not
                // (issue #780). Asked before the latest-version query below, whose answer a
                // forwarded request would only discard.
                forwardIfOwnPageExists(tempRef);
                np = getLatestThingNanopub(tempRef, np);
            }
        }

        // A governed definition -- a template or view, say -- is governed by a space, and
        // nothing else on this page leads there. Only reached while that space does not list its
        // version-independent IRI as a maintained resource yet: once it does, the forward above has already taken the
        // reader to that IRI's page under the space. Read straight off the nanopublication, so it
        // costs no query, and offered for the version-independent IRI, the governed instance and the nanopublication
        // alike, since all three are dead ends here for the same reason (issue #780).
        GovernedVersions.GovernedRef governedRef = GovernedVersions.findGovernedRef(np);
        Space governingSpace = governedRef == null ? null : SpaceRepository.get().findByIdOrAltId(governedRef.getSpace());
        if (governingSpace != null) {
            add(new BookmarkablePageLink<Void>("to-specific-page-link", SpacePage.class,
                    new PageParameters().set("id", governingSpace.getId())).setBody(Model.of("go to governing Space")));
        } else if (User.getUserData().isUser(tempRef)) {
            add(new BookmarkablePageLink<Void>("to-specific-page-link", UserPage.class, parameters).setBody(Model.of("go to user page")));
        } else if (SpaceRepository.get().findById(tempRef) != null) {
            add(new BookmarkablePageLink<Void>("to-specific-page-link", SpacePage.class, parameters).setBody(Model.of("go to Space page")));
        } else {
            add(new Label("to-specific-page-link").setVisible(false));
        }

        // Forward to the part page when the explored resource actually qualifies as a
        // part of the context: either explicitly requested via forward-to-part, or
        // whenever the context is a maintained resource. In both cases the membership
        // is verified below (dct:isPartOf, incl. its legacy spelling / dct:isVersionOf /
        // skos:inScheme or
        // view-display applicability) rather than assumed from the context type.
        boolean contextIsMaintainedResource = !contextId.isEmpty() && MaintainedResourceRepository.get().findById(contextId) != null;
        if ((parameters.get("forward-to-part").toString("").equals("true") || contextIsMaintainedResource) && !contextId.isEmpty() && publishedNanopub == null) {
            parameters.remove("forward-to-part");
            AbstractResourceWithProfile contextResource = AbstractResourceWithProfile.get(contextId);
            if (contextResource instanceof IndividualAgent && !IndividualAgent.isUser(contextId)) {
                contextResource = null;
            }
            // A plain (non-trusty) term IRI doesn't resolve to a nanopub by itself; take
            // the nanopub the context accepts as its definition, the same way
            // ResourcePartPage does. Resolved once here, for this and for the forwarding
            // decision below, and only when one of the two needs it.
            PartDefinition definition = null;
            Nanopub termNp = np;
            if (termNp == null && contextResource != null) {
                definition = PartDefinition.resolve(tempRef, contextId, contextResource);
                termNp = definition.nanopub();
            }
            if (termNp != null) {
                Set<String> introducedIds = NanopubUtils.getIntroducedIriIds(termNp);
                if (introducedIds.size() == 1 && introducedIds.iterator().next().equals(tempRef)) {
                    for (Statement st : termNp.getAssertion()) {
                        if (!st.getSubject().stringValue().equals(tempRef)) continue;
                        if (declaresMembership(st.getPredicate())) {
                            String resourceId = st.getObject().stringValue();
                            if (MaintainedResourceRepository.get().findById(resourceId) == null) continue;
                            throw new RestartResponseException(ResourcePartPage.class, parameters);
                        }
                    }
                }
            }
            // Forward only where the part page would render a view: with the definition the
            // context accepts for the part and the displays accepting its signer, as the part
            // page resolves them (PartDefinition). Reading the classes off the nanopub that
            // minted the IRI instead forwarded contributions by people without a role in the
            // context to a part page that then found no definition and showed nothing.
            if (contextResource != null) {
                if (definition == null) {
                    definition = PartDefinition.resolve(tempRef, contextId, contextResource);
                }
                Set<IRI> partClasses = PartDefinition.declaredClassesOf(definition.nanopub(), tempRef);
                if (contextResource.appliesTo(tempRef, partClasses, definition.signerRank())) {
                    throw new RestartResponseException(ResourcePartPage.class, parameters);
                }
            }
        }

        // Lowest-priority rule: a plain term whose namespace is declared by a maintained
        // resource is shown as a part of that resource. Applies only once the earlier
        // rules (known resource, explicit part membership of the given context) have not
        // matched; the incoming context here is typically just the space the user came
        // from, not the resource that owns the term. Never for nanopub identifiers.
        if (publishedNanopub == null && !isNanopubId) {
            ResourcePartPage.forwardToContainingResource(new PageParameters(parameters).set("id", tempRef));
        }

        // A site has nothing to say about what is not its own (issue #692): for a term that
        // none of the rules above placed in the site, the page shows the term's address and
        // says so, and none of what the network knows about the term. Links from a site's
        // views come here for exactly this decision, since at link time nothing can tell a
        // part of the site (which the rules above forward) from a foreign resource.
        boolean outsideSite = publishedNanopub == null && !isNanopubId && SiteMode.isEnabled() && !SiteMode.belongsToSite(tempRef);
        // A just-published nanopublication is shown as a confirmation, and a thing outside
        // this site is shown with a notice instead of its content: neither is this page's own
        // subject to put in a search index (issue #804).
        indexable = publishedNanopub == null && !outsideSite;

        WebMarkupContainer nanopubSection = new WebMarkupContainer("nanopub-section");

        if (np == null) {
            nanopubSection.setVisible(false);
            nanopubSection.add(new Label("nanopub-header", ""));
            nanopubSection.add(new Label("nanopub", ""));
            raw.setVisible(false);
            nanopubSection.add(raw);
            nanopubSection.add(new WebMarkupContainer("use-template").setVisible(false));
            nanopubSection.add(new WebMarkupContainer("run-query").setVisible(false));
        } else {

            // Check whether we should redirect to Nanopub Registry for machine-friendly formats:
            String mimeType = Utils.TYPE_HTML;
            try {
                HttpServletRequest httpRequest = (HttpServletRequest) getRequest().getContainerRequest();
                mimeType = MIMEParse.bestMatch(Utils.SUPPORTED_TYPES_LIST, httpRequest.getHeader("Accept"));
            } catch (Exception ex) {
                logger.info("Error determining MIME type from Accept header.", ex);
            }
            if (!mimeType.equals(Utils.TYPE_HTML)) {
                logger.info("Non-HTML content type: {}", mimeType);
                // TODO Make this registry URL configurable/dynamic:
                String redirectUrl = Utils.getMainRegistryUrl() + "np/" + TrustyUriUtils.getArtifactCode(np.getUri().stringValue());
                logger.info("Redirecting to: {}", redirectUrl);
                throw new RedirectToUrlException(redirectUrl, 302);
            }

            String nanopubHeaderLabel = "<h4>%s</h4>";
            if (isNanopubId) {
                nanopubHeaderLabel = String.format(nanopubHeaderLabel, "📌 Nanopublication");
            } else {
                nanopubHeaderLabel = String.format(nanopubHeaderLabel, "🚩 Minted in Nanopublication");
            }
            nanopubSection.add(new Label("nanopub-header", nanopubHeaderLabel).setEscapeModelStrings(false));
            nanopubSection.add(new NanopubItem("nanopub", NanopubElement.get(np)));
            String url = Utils.getMainRegistryUrl() + "np/" + TrustyUriUtils.getArtifactCode(np.getUri().stringValue());
            raw.add(new ExternalLink("trig-txt", url + ".trig.txt"));
            raw.add(new ExternalLink("jsonld-txt", url + ".jsonld.txt"));
            raw.add(new ExternalLink("nq-txt", url + ".nq.txt"));
            raw.add(new ExternalLink("xml-txt", url + ".xml.txt"));
            raw.add(new ExternalLink("trig", url + ".trig"));
            raw.add(new ExternalLink("jsonld", url + ".jsonld"));
            raw.add(new ExternalLink("nq", url + ".nq"));
            raw.add(new ExternalLink("xml", url + ".xml"));
            String npUri = np.getUri().stringValue();
            raw.add(createAssertionLink("a-turtle", npUri, "turtle", false));
            raw.add(createAssertionLink("a-turtle-txt", npUri, "turtle", true));
            raw.add(createAssertionLink("a-jsonld", npUri, "jsonld", false));
            raw.add(createAssertionLink("a-jsonld-txt", npUri, "jsonld", true));
            raw.add(createAssertionLink("a-nt", npUri, "nt", false));
            raw.add(createAssertionLink("a-nt-txt", npUri, "nt", true));
            raw.add(createAssertionLink("a-rdfxml", npUri, "rdfxml", false));
            raw.add(createAssertionLink("a-rdfxml-txt", npUri, "rdfxml", true));
            nanopubSection.add(raw);
            // The type check alone also matches nanopubs that merely introduce a resource typed as a
            // template (e.g. the registration of a template's version-independent IRI), which have no form to fill in:
            if (Utils.isNanopubOfClass(np, NTEMPLATE.ASSERTION_TEMPLATE) && Template.hasFullTemplateDefinition(np)) {
                nanopubSection.add(new WebMarkupContainer("use-template").add(new BookmarkablePageLink<Void>("template-link", PublishPage.class,
                        NavigationContext.withContext(new PageParameters().set("template", np.getUri()), getContextId()))));
            } else {
                nanopubSection.add(new WebMarkupContainer("use-template").setVisible(false));
            }
            if (Utils.isNanopubOfClass(np, KPXL_GRLC.GRLC_QUERY)) {
                nanopubSection.add(new WebMarkupContainer("run-query").add(new BookmarkablePageLink<Void>("query-link", QueryPage.class, new PageParameters().set("id", np.getUri()))));
            } else {
                nanopubSection.add(new WebMarkupContainer("run-query").setVisible(false));
            }
        }
        add(nanopubSection);

        final String ref = tempRef;
        canonicalId = (np != null && isNanopubId) ? np.getUri().stringValue() : ref;
        // JSON document URIs (e.g. ro-crate-metadata.json) are not RDF entities: the
        // nanopub query API returns JSON for them, which causes RDF parse errors in
        // ApiCache on every cache refresh. Skip all entity queries for such URIs.
        final boolean looksLikeJsonDocument = ref.endsWith(".json");
        final String shortName;
        // Prefer the resolved nanopub's own (full) label whenever we are exploring the
        // nanopub itself — this avoids showing the truncated/ellipsised value carried in
        // the incoming "label" param as the page title. The param is only used as a
        // fallback for things we cannot resolve here (e.g. plain terms).
        // The same goes for a thing whose IRI ends in an artifact code, which would otherwise
        // be titled by that code: when it is the one resource its nanopublication introduces,
        // the nanopublication's label is normally that thing's.
        boolean titledByNp = np != null && (publishedNanopub != null || ref.equals(np.getUri().stringValue())
                || (NanopubLookup.isPotentialNanopubId(ref) && NanopubUtils.getIntroducedIriIds(np).equals(Set.of(ref))));
        String npLabel = titledByNp ? NanopubUtils.getLabel(np) : null;
        if (npLabel != null && !npLabel.isBlank()) {
            shortName = npLabel;
        } else if (parameters.get("label").isEmpty()) {
            shortName = Utils.getShortNameFromURI(ref);
        } else {
            shortName = parameters.get("label").toString();
        }
        add(new Label("pagetitle", shortName + " (explore)" + titleSuffix()));
        if (np != null && !outsideSite) describeNanopubToSearchEngines(np, ref);
        add(new Label("termname", shortName));
        add(new Label("outside-notice", outsideSite
                ? "This is not part of " + SiteMode.getName() + ". Follow the address above to open it."
                : "").setVisible(outsideSite));

        //add(new ExternalLink("urilink", ref, ref));
        add(new ExternalLinkWithActionsPanel("urilink", Model.of(ref)));

        if (publishedNanopub != null) {
            add(new Label("statusLine").setVisible(false));
        } else if (np != null && SignatureUtils.seemsToHaveSignature(np)) {
            add(StatusLine.createComponent("statusLine", np));
        } else {
            add(new Label("statusLine").setVisible(false));
        }
        boolean hasNanopub = (np != null);
        // A nanopublication (or a thing minted in one) shows itself on the Content tab and
        // keeps its references on the Explore tab; a plain term has only the one page, so it
        // shows both what is known about it and where it is mentioned. Note that
        // publishedNanopub != null implies np != null, so "has a nanopublication to show"
        // covers the just-published case too.
        boolean showTermViews = !outsideSite && !hasNanopub && !looksLikeJsonDocument;
        // The tab strip only has something to split where there is a nanopublication to put
        // on one side of it. A plain term gets a single page instead, so an old ?tab=explore
        // link lands on that page rather than on a tab that is no longer there.
        tabsShown = !outsideSite && hasNanopub;
        if (!tabsShown) activeTab = ResourceTabs.Tab.CONTENT;
        boolean contentTab = (activeTab == ResourceTabs.Tab.CONTENT);
        // Shown wherever the tabs are not holding them back: on a plain term's single page,
        // and on a nanopublication's Explore tab.
        boolean showReferences = !outsideSite && (!hasNanopub || !contentTab);

        // Everything the network knows about the explored thing, in one section: the term
        // views that find anything, and the nanopublications mentioning it. Keeping them
        // together is what stops the section from ever being an empty grey band -- the
        // references view is always in it, and always renders either rows or one line.
        WebMarkupContainer exploreSection = new WebMarkupContainer("explore-section");
        WebMarkupContainer termViews = new WebMarkupContainer("term-views");
        if (showTermViews) {
            // Each of these is marked hiddenWhenEmpty: a term that is in no class, described
            // nowhere, has no instances and no templates used to get four boxes all saying
            // "(nothing found)", which was the whole page.
            View classesView = View.get(CLASSES_VIEW);
            QueryRef classesQueryRef = new QueryRef(classesView.getQuery().getQueryId(), "thing", ref);
            termViews.add(QueryResultListBuilder.create("classes-panel", classesQueryRef, new ViewDisplay(classesView).hiddenWhenEmpty()).build());

            View describedInView = View.get(DESCRIBED_IN_VIEW);
            QueryRef describedInQueryRef = new QueryRef(describedInView.getQuery().getQueryId(), "term", ref);
            termViews.add(QueryResultNanopubSetBuilder.create("definitions-panel", describedInQueryRef, new ViewDisplay(describedInView).hiddenWhenEmpty()).build());

            View instancesView = View.get(INSTANCES_VIEW);
            QueryRef instancesQueryRef = new QueryRef(instancesView.getQuery().getQueryId(), "class", ref);
            termViews.add(QueryResultListBuilder.create("instances-panel", instancesQueryRef, new ViewDisplay(instancesView).hiddenWhenEmpty()).build());

            View templatesView = View.get(TEMPLATES_VIEW);
            QueryRef templatesQueryRef = new QueryRef(templatesView.getQuery().getQueryId(), "thing", ref);
            termViews.add(QueryResultListBuilder.create("templates-panel", templatesQueryRef, new ViewDisplay(templatesView).hiddenWhenEmpty()).build());
        } else {
            termViews.add(new Label("classes-panel").setVisible(false));
            termViews.add(new Label("definitions-panel").setVisible(false));
            termViews.add(new Label("instances-panel").setVisible(false));
            termViews.add(new Label("templates-panel").setVisible(false));
        }
        termViews.setVisible(showTermViews);
        exploreSection.add(termViews);

        // References to the explored thing (the References view, moved here from the About
        // pages). Built even where it is not shown, so a nanopublication's Content tab warms
        // the query its Explore tab is about to need.
        //
        // It also carries the empty state for the whole page: its query matches the IRI in
        // subject, predicate or object across every graph of every nanopublication, so it
        // finds everything the four term views above could find and more. If it is empty,
        // they are empty too -- hence a note about the thing rather than about this view.
        // (The queries are separately published nanopubs that can be superseded without
        // touching this code, which is why the note says only what this query tested.)
        if (!looksLikeJsonDocument) {
            View refView = View.get(ReferencesPage.REFERENCES_VIEW);
            QueryRef refQueryRef = new QueryRef(refView.getQuery().getQueryId(), "ref", ref);
            exploreSection.add(QueryResultTableBuilder.create("references", refQueryRef,
                    new ViewDisplay(refView).withEmptyMessage(NOTHING_KNOWN_NOTE)).build());
        } else {
            exploreSection.add(new Label("references").setVisible(false));
        }

        // Written as a disjunction although the first implies the second, so that a later
        // change to either cannot quietly leave an empty striped band behind.
        exploreSection.setVisible(showTermViews || showReferences);
        add(exploreSection);

        if (tabsShown) titleBar.setTabs(new ResourceTabs("tabs", exploreTabParams(ref, contextId, parameters), activeTab));
        nanopubSection.setVisible(contentTab && hasNanopub);
    }

    /**
     * Tells whether the given IRI, which resolved to the given nanopublication by the
     * artifact code it ends in, names a thing minted in that nanopublication rather than
     * the nanopublication itself: one it introduces or embeds under exactly that IRI. The
     * nanopublication's own IRI, in whichever spelling, is never among those.
     *
     * @param np  the nanopublication the IRI resolved to
     * @param iri the explored IRI
     * @return true if the IRI names a thing minted in the nanopublication
     */
    static boolean isMintedIn(Nanopub np, String iri) {
        if (iri.equals(np.getUri().stringValue())) return false;
        return NanopubUtils.getIntroducedIriIds(np).contains(iri) || NanopubUtils.getEmbeddedIriIds(np).contains(iri);
    }

    /**
     * Returns the latest version of the nanopublication defining the given thing, following
     * the same-key supersedes chain from the given one. Falls back to the given one when no
     * later version is known.
     *
     * @param thingId the thing minted in the nanopublication
     * @param np      the nanopublication the thing was found in
     * @return the latest version, never null
     */
    private static Nanopub getLatestThingNanopub(String thingId, Nanopub np) {
        Multimap<String, String> params = ArrayListMultimap.create();
        params.put("thing", thingId);
        params.put("np", np.getUri().stringValue());
        ApiResponse resp = ApiCache.retrieveResponseSync(new QueryRef(QueryApiAccess.GET_LATEST_THING_NANOPUB, params), false);
        if (resp == null || resp.getData().isEmpty()) return np;
        // TODO We take the most recent in case more than one latest version exists. Make other latest versions visible too.
        Nanopub latest = Utils.getAsNanopub(resp.getData().getFirst().get("latestVersion"));
        return latest == null ? np : latest;
    }

    /**
     * Resolves the explored reference to the nanopublication it denotes, if it denotes
     * one. Plain term IRIs resolve to null and are then shown as things rather than as
     * nanopublications. A reference that is meant to denote a nanopublication but doesn't
     * resolve leaves nothing to show, so it is sent to the "not found" page instead —
     * or, when the identifier itself is broken, to the error page telling the user what
     * is wrong with it.
     *
     * @param ref the explored reference
     * @return the nanopublication, or null if the reference doesn't denote one
     */
    private Nanopub resolveNanopub(String ref) {
        // A nanopublication published a moment ago is at hand already, and isn't
        // necessarily retrievable from the network yet:
        if (publishedNanopub != null) return publishedNanopub;
        if (NanopubLookup.isPotentialNanopubId(ref)) {
            NanopubLookup lookup = NanopubLookup.lookUp(ref);
            if (lookup.isFound()) return lookup.getNanopub();
            NanopubNotFoundPage.forwardFor(lookup);
        } else if (NanopubLookup.looksLikeMalformedNanopubId(ref)) {
            // Apparently a nanopublication link that got mangled on the way; the lookup
            // reports what is wrong with it without going to the network.
            NanopubNotFoundPage.forwardFor(NanopubLookup.lookUp(ref));
        }
        return null;
    }

    /**
     * Gives the page what search engines and link previews read about the nanopublication
     * it shows (issue #168): a description of its own instead of the one describing
     * Nanodash, and the nanopublication's assertion as embedded JSON-LD.
     *
     * @param np         the nanopublication the page shows
     * @param exploredId the IRI the page is about: the nanopublication's own, or that of a
     *                   resource minted in it
     */
    private void describeNanopubToSearchEngines(Nanopub np, String exploredId) {
        setMetaDescription(NanopubMetaDescription.describe(np, exploredId, User::getDisplayName));
        rdfSource = new RdfSource("np", np.getUri().stringValue(), null, List.of(np));
    }

    /**
     * {@inheritDoc}
     * <p>
     * A nanopublication's page offers the nanopublication itself; a page about anything
     * else offers nothing.
     */
    @Override
    protected RdfSource getRdfSource() {
        return rdfSource;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected boolean isIndexable() {
        return indexable && super.isIndexable();
    }

    /**
     * {@inheritDoc}
     * <p>
     * One URL per nanopublication, spelled as the nanopublication's own IRI (issue #804).
     * The same nanopublication is reached under its bare artifact code — which is what
     * w3id.org forwards to — and under its full IRI, which is what links inside Nanodash
     * use; without this the two are indexed as separate pages. The resolved id is used, so
     * that an id naming an older version canonicalises to the version actually shown.
     */
    @Override
    protected PageParameters getCanonicalParameters() {
        PageParameters params = super.getCanonicalParameters();
        if (canonicalId != null) params.set("id", canonicalId);
        // Without the tab strip there is only one page, so an old ?tab=explore link
        // canonicalises to it rather than pointing at itself.
        if (!tabsShown) params.remove("tab");
        return params;
    }

    /**
     * Builds the parameter set carried across the Content/Explore tabs: the
     * resolved thing id, plus the optional context and label, so tab switches
     * stay on the same resolved thing without dragging publish-only parameters.
     */
    private static PageParameters exploreTabParams(String ref, String contextId, PageParameters parameters) {
        PageParameters p = new PageParameters().set("id", ref);
        if (!contextId.isEmpty()) p.set("context", contextId);
        if (!parameters.get("label").isEmpty()) p.set("label", parameters.get("label").toString());
        return p;
    }

    @Override
    protected void onBeforeRender() {
        // The redirect target comes with the request, so it is followed only if it is a path
        // here or a web address; otherwise the published nanopublication is shown here as usual.
        if (publishedNanopub != null && Utils.isRedirectUrl(getPageParameters().get("postpub-redirect-url").toString())) {
            String forwardUrl = getPageParameters().get("postpub-redirect-url").toString();
            if (forwardUrl.contains("?")) {
                // TODO: Add here URI of created nanopublication too?
                throw new RedirectToUrlException(forwardUrl);
            } else {
                Set<String> introducedIds = NanopubUtils.getIntroducedIriIds(publishedNanopub);
                String redirectId = introducedIds.size() == 1 ? introducedIds.iterator().next() : publishedNanopub.getUri().stringValue();
                String paramString = Utils.getPageParametersAsString(new PageParameters().set("id", redirectId));
                throw new RedirectToUrlException(forwardUrl + "?" + paramString);
            }
        }
        super.onBeforeRender();
    }

    private BookmarkablePageLink<Void> createAssertionLink(String wicketId, String npUri, String format, boolean txt) {
        PageParameters params = new PageParameters()
                .set("type", "np")
                .set("id", npUri)
                .set("format", format)
                .set("assertions", "");
        if (txt) {
            params.set("txt", "");
        }
        return new BookmarkablePageLink<>(wicketId, DownloadRdfPage.class, params);
    }

    /**
     * {@inheritDoc}
     * <p>
     * A fragment (the part of an address after "#") never reaches the server, so a script
     * sends the browser on to the address that carries it encoded.
     */
    @Override
    public void renderHead(IHeaderResponse response) {
        response.render(JavaScriptHeaderItem.forScript(
                "if (window.location.hash) {"
                + " window.location.replace(location.href.replace(location.hash, \"\") + encodeURIComponent(window.location.hash));"
                + " }",
                "explore-hash-redirect"));
        super.renderHead(response);
    }

}
