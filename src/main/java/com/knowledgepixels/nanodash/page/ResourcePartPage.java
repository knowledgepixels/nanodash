package com.knowledgepixels.nanodash.page;

import com.knowledgepixels.nanodash.NanodashPageRef;
import com.knowledgepixels.nanodash.NavigationContext;
import com.knowledgepixels.nanodash.Utils;
import com.knowledgepixels.nanodash.PartDefinition;
import com.knowledgepixels.nanodash.component.*;
import com.knowledgepixels.nanodash.domain.AbstractResourceWithProfile;
import com.knowledgepixels.nanodash.domain.IndividualAgent;
import com.knowledgepixels.nanodash.domain.MaintainedResource;
import com.knowledgepixels.nanodash.domain.User;
import com.knowledgepixels.nanodash.repository.MaintainedResourceRepository;
import com.knowledgepixels.nanodash.repository.SpaceRepository;
import com.knowledgepixels.nanodash.vocabulary.KPXL_TERMS;
import org.apache.wicket.Component;
import org.apache.wicket.RestartResponseException;
import org.apache.wicket.behavior.AttributeAppender;
import org.apache.wicket.extensions.ajax.markup.html.AjaxLazyLoadPanel;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.panel.EmptyPanel;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.LoadableDetachableModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.eclipse.rdf4j.model.IRI;
import org.eclipse.rdf4j.model.Literal;
import org.eclipse.rdf4j.model.Statement;
import org.eclipse.rdf4j.model.Value;
import org.eclipse.rdf4j.model.util.Values;
import org.eclipse.rdf4j.model.vocabulary.DCTERMS;
import org.eclipse.rdf4j.model.vocabulary.RDFS;
import org.nanopub.Nanopub;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * This class represents a page for a resource part in the context of a maintained resource, space, or user.
 */
public class ResourcePartPage extends NanodashPage {

    /**
     * The mount path for this page.
     */
    public static final String MOUNT_PATH = "/part";

    /**
     * {@inheritDoc}
     */
    @Override
    public String getMountPath() {
        return MOUNT_PATH;
    }

    // getContextId() is inherited: the context param holds the maintaining resource.
    @Override
    public boolean isContextPage() {
        return true;
    }

    /**
     * This page's own resource is the part links out of it should point back to
     * (issue #697), not the maintaining resource the {@code context} param names.
     */
    @Override
    public String getPartId() {
        return getPageParameters().get("id").toString();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getPartLabel() {
        return partLabel;
    }

    /**
     * {@inheritDoc}
     * <p>
     * The nanopublication defining the part declares it; a part without one has nothing
     * to embed, but its download still lists what the views show about it.
     */
    @Override
    protected RdfSource getRdfSource() {
        Nanopub definition = Utils.getAsNanopub(definitionNanopubId);
        List<Nanopub> declarations = definition == null ? List.of() : List.of(definition);
        return new RdfSource("part", getPartId(), getPageParameters().get("context").toString(), declarations);
    }

    /**
     * Resource with profile (Space or MaintainedResource) object with the data shown on this page.
     */
    private AbstractResourceWithProfile resourceWithProfile;

    /**
     * The same resource as a model, for the components that keep it beyond this request (issue #459).
     */
    private IModel<AbstractResourceWithProfile> resourceWithProfileModel;

    /**
     * The nanopublication defining this part, or null when none is known.
     */
    private String definitionNanopubId;

    /**
     * The part's label as resolved for the title, handed to links out of this page so
     * their back-link can name the part.
     */
    private String partLabel;

    /**
     * If the {@code id} in the given parameters falls under a namespace declared by a
     * maintained resource, forward to this page with that resource set as the
     * {@code context}. Does nothing if no maintained resource declares the namespace.
     *
     * @param parameters page parameters containing the {@code id} to resolve
     * @throws RestartResponseException if a containing maintained resource is found
     */
    public static void forwardToContainingResource(PageParameters parameters) {
        String id = parameters.get("id").toString();
        MaintainedResource containingResource = MaintainedResourceRepository.get().findByNamespace(MaintainedResource.getNamespace(id));
        if (containingResource != null) {
            PageParameters partParameters = new PageParameters(parameters);
            partParameters.set("context", containingResource.getId());
            throw new RestartResponseException(ResourcePartPage.class, partParameters);
        }
    }

    /**
     * Whether the given predicate is schema.org's {@code title}, in either of its
     * spellings.
     */
    static boolean isSchemaTitle(IRI predicate) {
        String p = predicate.stringValue();
        return p.equals("http://schema.org/title") || p.equals("https://schema.org/title");
    }

    /**
     * Whether the given predicate names what a part belongs to: {@code dct:isPartOf}, or
     * schema.org's {@code about} in either of its spellings, which parts published before
     * the hierarchy was stated with {@code dct:isPartOf} use instead.
     */
    static boolean isParentPredicate(IRI predicate) {
        return predicate.equals(DCTERMS.IS_PART_OF) || isSchemaAbout(predicate);
    }

    /**
     * Whether the given predicate is schema.org's {@code about}, in either of its spellings.
     */
    private static boolean isSchemaAbout(IRI predicate) {
        String p = predicate.stringValue();
        return p.equals("http://schema.org/about") || p.equals("https://schema.org/about");
    }

    /**
     * The label the given nanopublication declares for a resource: its {@code rdfs:label},
     * else its {@code schema:title} (issue #701), else its {@code dct:title}.
     * <p>
     * {@code dct:title} comes last so that no page whose title already resolved keeps a
     * different one. It is needed because a vocabulary may state a resource's name with
     * {@code dct:title} and nothing else: the MIRA schema does, and its shapes are closed,
     * so an {@code rdfs:label} cannot simply be added alongside. Without this fallback such
     * a part page is headed by the tail of its IRI.
     * <p>
     * A resource may carry several {@code rdfs:label}s, one per language: a vocabulary term
     * with its translations does. Nanodash is in English, so an English label is preferred,
     * then one without a language tag, then any other; among equals, the first one stated.
     *
     * @param nanopub    the nanopublication defining the resource
     * @param resourceId the resource whose label to look up
     * @return the declared label, or null if the nanopublication declares none
     */
    static String getDeclaredLabel(Nanopub nanopub, String resourceId) {
        String label = null;
        int labelRank = Integer.MAX_VALUE;
        String schemaTitle = null;
        String dctTitle = null;
        for (Statement st : nanopub.getAssertion()) {
            if (!st.getSubject().stringValue().equals(resourceId)) {
                continue;
            }
            if (st.getPredicate().equals(RDFS.LABEL)) {
                int rank = languageRank(st.getObject());
                if (rank < labelRank) {
                    label = st.getObject().stringValue();
                    labelRank = rank;
                }
                continue;
            }
            if (st.getObject().stringValue().isBlank()) {
                continue;
            }
            if (schemaTitle == null && isSchemaTitle(st.getPredicate())) {
                schemaTitle = st.getObject().stringValue();
            }
            if (dctTitle == null && st.getPredicate().equals(DCTERMS.TITLE)) {
                dctTitle = st.getObject().stringValue();
            }
        }
        if (label != null) {
            return label;
        }
        return schemaTitle != null ? schemaTitle : dctTitle;
    }

    /**
     * The description the given nanopublication declares for a resource: its
     * {@code dct:description}, else its {@code schema:description} in either spelling. As
     * for labels, an English one is preferred, then one without a language tag, then any
     * other; among equals, the first one stated.
     *
     * @param nanopub    the nanopublication defining the resource
     * @param resourceId the resource whose description to look up
     * @return the declared description, or null if the nanopublication declares none
     */
    static Literal getDeclaredDescription(Nanopub nanopub, String resourceId) {
        Literal description = null;
        int bestRank = Integer.MAX_VALUE;
        for (Statement st : nanopub.getAssertion()) {
            if (!st.getSubject().stringValue().equals(resourceId) || !(st.getObject() instanceof Literal literal)
                    || literal.stringValue().isBlank()) {
                continue;
            }
            int predicateRank;
            if (st.getPredicate().equals(DCTERMS.DESCRIPTION)) {
                predicateRank = 0;
            } else if (isSchemaDescription(st.getPredicate())) {
                predicateRank = 1;
            } else {
                continue;
            }
            int rank = predicateRank * 3 + languageRank(literal);
            if (rank < bestRank) {
                description = literal;
                bestRank = rank;
            }
        }
        return description;
    }

    /**
     * Whether the given predicate is schema.org's {@code description}, in either of its
     * spellings.
     */
    private static boolean isSchemaDescription(IRI predicate) {
        String p = predicate.stringValue();
        return p.equals("http://schema.org/description") || p.equals("https://schema.org/description");
    }

    /**
     * The lead under a part page's heading: the description the part's definition declares,
     * as HTML where it is HTML and as plain text otherwise, or nothing where it declares none.
     *
     * @param markupId    the component id
     * @param description the declared description, or null
     * @return the component, hidden where there is no description
     */
    static Label descriptionLead(String markupId, Literal description) {
        if (description == null) {
            return (Label) new Label(markupId).setVisible(false);
        }
        String text = description.stringValue();
        if (Utils.isHtmlLiteral(description) || Utils.looksLikeHtml(text)) {
            return (Label) new Label(markupId, Utils.sanitizeHtml(text)).setEscapeModelStrings(false);
        }
        Label lead = new Label(markupId, text);
        lead.add(new AttributeAppender("class", " plain-text"));
        return lead;
    }

    /**
     * How well a label's language suits the English interface: lower is better.
     *
     * @param label the label value
     * @return 0 for English, 1 for no language tag (or a non-literal), 2 for another language
     */
    private static int languageRank(Value label) {
        if (!(label instanceof Literal literal) || literal.getLanguage().isEmpty()) {
            return 1;
        }
        String language = literal.getLanguage().get().toLowerCase(Locale.ROOT);
        return language.equals("en") || language.startsWith("en-") ? 0 : 2;
    }

    /**
     * The resources a part's defining nanopublication declares it to be about or part of,
     * in the order they are stated, leaving out the part itself and the context it is
     * shown under. These are only candidates: whether one is itself a part of the context
     * has to be checked separately.
     *
     * @param nanopub   the nanopublication defining the part
     * @param partId    the part resource id
     * @param contextId the context resource id the part is shown under
     * @return the candidate parent ids, possibly empty
     */
    static List<String> getDeclaredParentCandidates(Nanopub nanopub, String partId, String contextId) {
        Set<String> declared = new LinkedHashSet<>();
        Set<String> aboutOnly = new LinkedHashSet<>();
        for (Statement st : nanopub.getAssertion()) {
            if (!st.getSubject().stringValue().equals(partId) || !isParentPredicate(st.getPredicate())
                    || !(st.getObject() instanceof IRI parent)) {
                continue;
            }
            String parentId = parent.stringValue();
            if (parentId.equals(partId) || parentId.equals(contextId)) {
                continue;
            }
            (isSchemaAbout(st.getPredicate()) ? aboutOnly : declared).add(parentId);
        }
        declared.addAll(aboutOnly);
        return new ArrayList<>(declared);
    }

    /**
     * The most ancestors a part page's breadcrumb shows. The hierarchy is followed as deep
     * as it goes, but parts of parts need not form a tree, so a bound keeps a long or
     * malformed chain from making the page resolve parts without end.
     */
    static final int MAX_ANCESTORS = 20;

    /**
     * A part resolved while walking up its ancestors: its id, the label to show for it,
     * and the nanopublication defining it, if one was found.
     *
     * @param id         the part resource id
     * @param label      the label to show, or null to fall back to the part's short name
     * @param definition the nanopublication defining the part, or null if none was found
     */
    record AncestorPart(String id, String label, Nanopub definition) {
    }

    /**
     * The breadcrumbs between the context and this page's part, top-down (issue #718): the
     * hierarchy the parts themselves declare, not the path the reader took to get here, so
     * a part reads the same wherever it was opened from. It starts at the part this one
     * declares to belong to and follows each part's own declared parent upwards, as deep as
     * the hierarchy goes, stopping when a part declares none, when a part would repeat
     * (parts of parts need not form a tree), or at {@link #MAX_ANCESTORS}.
     *
     * @param definition      the nanopublication defining this page's part, or null if none is known
     * @param partId          this page's part resource id
     * @param contextId       the context resource id this page is shown under
     * @param partDefinitions returns the nanopublication defining a resource as a part of the context, or null if it is none
     * @return the ancestors' page references, top-down, possibly empty
     */
    static List<NanodashPageRef> getAncestorRefs(Nanopub definition, String partId, String contextId,
                                                 Function<String, Nanopub> partDefinitions) {
        Set<String> visited = new HashSet<>(List.of(partId, contextId));
        List<NanodashPageRef> ancestors = new ArrayList<>();
        AncestorPart ancestor = getDeclaredParent(definition, partId, contextId, visited, partDefinitions);
        while (ancestor != null && ancestors.size() < MAX_ANCESTORS) {
            visited.add(ancestor.id());
            ancestors.add(0, NavigationContext.getPartPageRef(ancestor.id(), ancestor.label(), contextId));
            ancestor = getDeclaredParent(ancestor.definition(), ancestor.id(), contextId, visited, partDefinitions);
        }
        return ancestors;
    }

    /**
     * The first part the given part declares to belong to (see
     * {@link #getDeclaredParentCandidates}) that is itself a part of the context and not
     * already in the chain.
     *
     * @param definition      the nanopublication defining the given part, or null if none is known
     * @param childId         the part whose parent to find
     * @param contextId       the context resource id the chain is shown under
     * @param visited         the ids that may not appear again in the chain
     * @param partDefinitions returns the nanopublication defining a resource as a part of the context, or null if it is none
     * @return the declared parent, or null if there is none
     */
    private static AncestorPart getDeclaredParent(Nanopub definition, String childId, String contextId, Set<String> visited,
                                                  Function<String, Nanopub> partDefinitions) {
        if (definition == null) {
            return null;
        }
        for (String parentId : getDeclaredParentCandidates(definition, childId, contextId)) {
            if (visited.contains(parentId)) {
                continue;
            }
            Nanopub parentDefinition = partDefinitions.apply(parentId);
            if (parentDefinition != null) {
                return new AncestorPart(parentId, getDeclaredLabel(parentDefinition, parentId), parentDefinition);
            }
        }
        return null;
    }

    /**
     * The nanopublication defining the given resource as a part of the given context, as
     * resolved for the part page itself.
     *
     * @param resourceId the resource to resolve
     * @param contextId  the context resource id
     * @param resource   the resolved context resource
     * @return the defining nanopublication, or null if the resource is not a part of the context
     */
    private static Nanopub getPartDefinition(String resourceId, String contextId, AbstractResourceWithProfile resource) {
        // A space or maintained resource has a page of its own and is a part of nothing, even
        // where the context's role-holders defined it: an ontology the same space maintains,
        // which its classes declare to belong to, is no part of the space's docs.
        if (PartDefinition.isSpaceOrMaintainedResource(resourceId)) {
            return null;
        }
        // Through the same resolution as the page's own part, so that a parent the context
        // takes as its part only because a display opens itself to a lower tier -- a
        // contribution by someone without a role there, say -- is an ancestor all the same.
        return PartDefinition.resolve(resourceId, contextId, resource).nanopub();
    }

    /**
     * Whether the given id names an individual agent: a known user or software agent, or a
     * well-formed ORCID that is not (yet) one. The same pair of checks decides elsewhere
     * that a link to an agent belongs on its user page (see {@code NanodashLink}).
     *
     * @param id the resource id to check
     * @return true if the id names an individual agent
     */
    static boolean isIndividualAgent(String id) {
        return IndividualAgent.isAgentId(id);
    }

    /**
     * The classes a part is an instance of: those its defining nanopublication states with
     * {@code rdf:type}, plus {@code gen:IndividualAgent} when the part is an agent.
     * <p>
     * An agent is typed here rather than read out of the data because nothing in the data
     * says it. An agent's defining nanopublication is its key introduction, whose assertion
     * holds a {@code foaf:name} and its key declarations and gives the agent IRI no type at
     * all. The agent's own page does not consult the data either —
     * {@code IndividualAgent.getOwnClasses()} returns {@code gen:IndividualAgent} outright,
     * as {@code Space} and {@code MaintainedResource} do for their kinds. Without this, a
     * view targeting {@code gen:IndividualAgent} could render on a user page and never on a
     * part page, so a person clicked in a space's diagram opened a page with nothing on it.
     *
     * @param definition        the nanopublication defining the part, or null if none is known
     * @param partId            the part resource id
     * @param isIndividualAgent tells whether an id names an agent
     * @return the part's classes, possibly empty
     */
    static Set<IRI> getPartClasses(Nanopub definition, String partId, Predicate<String> isIndividualAgent) {
        Set<IRI> classes = PartDefinition.declaredClassesOf(definition, partId);
        if (isIndividualAgent.test(partId)) {
            classes.add(KPXL_TERMS.INDIVIDUAL_AGENT);
        }
        return classes;
    }

    /**
     * Resolves the maintained resource, space or user the given context id names.
     *
     * @param contextId the id of the resource this page's part belongs to
     * @return the resource, or null when the id names none of the three
     */
    private static AbstractResourceWithProfile resolveResourceWithProfile(String contextId) {
        AbstractResourceWithProfile resource = MaintainedResourceRepository.get().findById(contextId);
        if (resource != null) return resource;
        resource = SpaceRepository.get().findById(contextId);
        if (resource != null) return resource;
        return IndividualAgent.isUser(contextId) ? IndividualAgent.get(contextId) : null;
    }

    /**
     * {@inheritDoc}
     * <p>
     * A part is identified by its own IRI together with the resource maintaining it: the
     * {@code context} here is not a record of where the visitor came from but half of what
     * the page is about, so it stays in the canonical URL (issue #804).
     */
    @Override
    protected PageParameters getCanonicalParameters() {
        PageParameters params = super.getCanonicalParameters();
        String contextId = getPageParameters().get(NavigationContext.CONTEXT_PARAM).toString("");
        if (!contextId.isEmpty()) params.set(NavigationContext.CONTEXT_PARAM, contextId);
        return params;
    }

    public ResourcePartPage(final PageParameters parameters) {
        super(parameters);

        final String id = parameters.get("id").toString();
        final String contextId = parameters.get("context").toString();
        final String nanopubId;
        String label = parameters.get("label").isEmpty() ? Utils.getShortNameFromURI(id) : parameters.get("label").toString();
        final Set<IRI> classes;
        Nanopub definition = null;

        resourceWithProfile = resolveResourceWithProfile(contextId);
        if (resourceWithProfile == null) {
            throw new IllegalArgumentException("Not a resource, space, or user: " + contextId);
        }
        resourceWithProfileModel = new LoadableDetachableModel<AbstractResourceWithProfile>() {

            @Override
            protected AbstractResourceWithProfile load() {
                return resolveResourceWithProfile(contextId);
            }

        };
        redirectIfRdfRequested(new RdfSource("part", id, contextId, List.of()));

        // Which definition the owning resource accepts depends on its view displays, which it
        // loads asynchronously. Asking starts that load and waits briefly for the displays to
        // be seeded from the cache; where they are still not there, what is resolved now can
        // only follow the resource's own rule, and the panels below resolve again once they
        // are built, by which time the displays have arrived. The heading stays as resolved
        // here until the page is next requested.
        final boolean displaysLoaded = resourceWithProfile.isDataInitialized();
        // The definition the owning resource accepts for this part, and how highly its signer
        // ranks there: what decides which part-level views render (see PartDefinition).
        PartDefinition partDefinition = PartDefinition.resolve(id, contextId, resourceWithProfile);
        nanopubId = partDefinition.nanopubId();
        definition = partDefinition.nanopub();
        if (definition != null) {
            String declaredLabel = getDeclaredLabel(definition, id);
            if (declaredLabel != null) {
                label = declaredLabel;
            }
        }
        final int definitionRank = partDefinition.signerRank();
        final List<String> definitionPubkeys = partDefinition.pubkeys();
        classes = getPartClasses(definition, id, ResourcePartPage::isIndividualAgent);
        // An agent's key introduction declares a foaf:name and no rdfs:label, so the name we
        // already know is what names the page; a caller's label (an ORCID number, say) is kept
        // only where we know none. This is the precedence a link to an agent uses elsewhere.
        if (classes.contains(KPXL_TERMS.INDIVIDUAL_AGENT) && User.getName(Values.iri(id)) != null) {
            label = User.getShortDisplayName(Values.iri(id));
        }
        definitionNanopubId = nanopubId;
//        if (getDefResp == null || getDefResp.getData().isEmpty()) {
//            throw new RestartResponseException(ExplorePage.class, parameters);
//        }

        partLabel = label;

        List<NanodashPageRef> breadCrumb;
        if (resourceWithProfile.getSpace() != null) {
            List<AbstractResourceWithProfile> superSpaces = resourceWithProfile.getSpace().getAllSuperSpacesUntilRoot();
            if (resourceWithProfile instanceof MaintainedResource) {
                superSpaces.add(resourceWithProfile.getSpace());
            }
            superSpaces.add(resourceWithProfile);
            breadCrumb = new ArrayList<>(superSpaces.stream().map(ss -> new NanodashPageRef(SpacePage.class, new PageParameters().add("id", ss.getId()), ss.getLabel())).toList());
        } else {
            breadCrumb = new ArrayList<>();
            breadCrumb.add(new NanodashPageRef(UserPage.class, new PageParameters().add("id", contextId), resourceWithProfile.getLabel()));
        }
        breadCrumb.addAll(getAncestorRefs(definition, id, contextId,
                resourceId -> getPartDefinition(resourceId, contextId, resourceWithProfile)));
        breadCrumb.add(new NanodashPageRef(ResourcePartPage.class, new PageParameters().add("id", id).add("context", contextId).add("label", label), label));
        NanodashPageRef[] breadCrumbArray = breadCrumb.toArray(new NanodashPageRef[0]);
        ResourceTabs.Tab activeTab = ResourceTabs.activeFromParam(parameters);
        add(new TitleBar("titlebar", this,
                breadCrumbArray
        ).setTabs(new ResourceTabs("tabs", "part", id, contextId, activeTab)));

        // The heading names the resource; what makes a person's page that person *here* is
        // the context, which the breadcrumb states and the views imply ("Role in this
        // space") but their name did not. Said once, in the grey the tab name already uses,
        // and only for a person -- see TitleBar.contextSuffix.
        String contextSuffix = TitleBar.contextSuffix(id, resourceWithProfile);
        add(new Label("pagetitle", label + contextSuffix + titleSuffix()));
        // A part that is a person is shown with the same face as their own page, so the
        // two read as one resource seen from two sides.
        add(UserIcon.ofPerson("userIcon", id));
        add(new Label("name", label));
        add(new Label("titlesuffix", contextSuffix + ResourceTabs.titleSuffix(activeTab)));
        add(PageTitleMenu.forResource("titlemenu", resourceWithProfile));
        add(new ExternalLinkWithActionsPanel("id", Model.of(id), Model.of(label), nanopubId == null ? Values.iri(id) : Values.iri(nanopubId)));
        add(OwnPageLink.of("ownpagelink", id, label, resourceWithProfile));
        // What the part is, in its definition's own words, leads into the page: a docs topic
        // says here what its paragraphs below cover. It is also what search results show.
        Literal description = definition == null ? null : getDeclaredDescription(definition, id);
        add(descriptionLead("description", description));
        if (description != null) setMetaDescription(description.stringValue());

        final String nanopubRef = partDefinition.nanopubRef();
        WebMarkupContainer contentContainer = new WebMarkupContainer("contentContainer");
        add(contentContainer);
        if (activeTab == ResourceTabs.Tab.ABOUT) {
            contentContainer.setVisible(false);
            // The panel constructor resolves view nanopubs over the network when they
            // aren't freshly cached, which would block the initial page render; the
            // view-id list must mirror the panel's View.get calls.
            add(LazyContentPanel.of("otherTab", markupId -> {
                        if (displaysLoaded) {
                            return new AboutPartPanel(markupId, resourceWithProfile, id, classes, definitionPubkeys);
                        }
                        PartDefinition late = PartDefinition.resolve(id, contextId, resourceWithProfile);
                        return new AboutPartPanel(markupId, resourceWithProfile, id,
                                getPartClasses(late.nanopub(), id, ResourcePartPage::isIndividualAgent), late.pubkeys());
                    },
                    AboutPartPanel.REQUIRED_VIEWS));
        } else if (activeTab == ResourceTabs.Tab.EXPLORE) {
            contentContainer.setVisible(false);
            // The panel constructor resolves a view nanopub over the network when
            // it isn't freshly cached, which would block the initial page render.
            add(LazyContentPanel.of("otherTab", markupId -> new ExplorePanel(markupId, id),
                    ReferencesPage.REFERENCES_VIEW));
        } else if (activeTab == ResourceTabs.Tab.DOWNLOAD) {
            contentContainer.setVisible(false);
            add(new DownloadLinks("otherTab", "part", id, resourceWithProfile.getId()));
        } else {
            add(new EmptyPanel("otherTab").setVisible(false));
            // Built with the definition resolved above, or, where the displays were not
            // loaded then, with one resolved when the list is built.
            final LazyContentPanel.ContentFactory viewList = markupId -> {
                if (displaysLoaded) {
                    return new ViewList(markupId, resourceWithProfileModel, id, nanopubRef, classes, definitionRank);
                }
                PartDefinition late = PartDefinition.resolve(id, contextId, resourceWithProfileModel.getObject());
                return new ViewList(markupId, resourceWithProfileModel, id, late.nanopubRef(),
                        getPartClasses(late.nanopub(), id, ResourcePartPage::isIndividualAgent), late.signerRank());
            };
            if (resourceWithProfile.isDataInitialized()) {
                contentContainer.add(RefreshingStructurePanel.of("views", resourceWithProfile, viewList));
            } else {
                contentContainer.add(new LazyContentPanel("views", viewList) {

                    @Override
                    protected boolean isContentReady() {
                        return resourceWithProfile.isDataInitialized();
                    }

                    @Override
                    public Component getLoadingComponent(String id) {
                        return new Label(id, ResultComponent.getSectionWaitHtml()).setEscapeModelStrings(false);
                    }

                });
            }
        }
    }

    /**
     * Checks if auto-refresh is enabled for this page.
     *
     * @return true if auto-refresh is enabled, false otherwise
     */
    protected boolean hasAutoRefreshEnabled() {
        return true;
    }

}
