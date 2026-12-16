package com.knowledgepixels.nanodash.component;

import com.knowledgepixels.nanodash.FilteredQueryResultDataProvider;
import com.knowledgepixels.nanodash.NanodashPageRef;
import com.knowledgepixels.nanodash.NavigationContext;
import com.knowledgepixels.nanodash.QueryResult;
import com.knowledgepixels.nanodash.QueryResultDataProvider;
import com.knowledgepixels.nanodash.Utils;
import com.knowledgepixels.nanodash.ViewAnchors;
import com.knowledgepixels.nanodash.ViewDisplay;
import com.knowledgepixels.nanodash.component.menu.EntryActionMenu;
import com.knowledgepixels.nanodash.page.ExplorePage;
import org.apache.wicket.AttributeModifier;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.behavior.AttributeAppender;
import org.apache.wicket.markup.html.TransparentWebMarkupContainer;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.form.TextField;
import org.apache.wicket.markup.html.link.AbstractLink;
import org.apache.wicket.markup.html.link.BookmarkablePageLink;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.model.Model;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.nanopub.extra.services.ApiResponse;
import org.nanopub.extra.services.ApiResponseEntry;
import org.nanopub.extra.services.QueryRef;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Component for displaying query results in a list format.
 */
public class QueryResultPlainParagraph extends QueryResult {

    /**
     * The fewest titled paragraphs a view lists in an "On this page" contents beside them:
     * fewer are taken in at a glance.
     */
    static final int MIN_CONTENTS_ENTRIES = 4;

    private FilteredQueryResultDataProvider filteredDataProvider;
    private Model<String> filterModel = Model.of("");
    private WebMarkupContainer paragraphsContainer;
    private WebMarkupContainer contents;

    /**
     * What the anchors of this view's paragraphs start with: the slug of the view's title,
     * as its own section anchor has it before being made unique on the page (see
     * {@link ViewAnchors}).
     */
    private final String anchorPrefix;

    /**
     * Constructor for QueryResultList.
     *
     * @param markupId    the markup ID
     * @param queryRef    the query reference
     * @param response    the API response
     * @param viewDisplay the view display
     */
    QueryResultPlainParagraph(String markupId, QueryRef queryRef, ApiResponse response, ViewDisplay viewDisplay) {
        super(markupId, queryRef, response, viewDisplay);

        String label = grlcQuery.getLabel();
        if (viewDisplay.getTitle() != null) {
            label = viewDisplay.getTitle();
        }
        add(new Label("label", label).setVisible(label != null && !label.isEmpty()));
        setOutputMarkupId(true);
        String viewSlug = ViewAnchors.slugify(label);
        anchorPrefix = viewSlug.isEmpty() ? "section" : viewSlug;

        // The paragraphs are set in a column of readable width, and where there are enough
        // of them, their titles are listed beside it, wherever the panel is wide enough to
        // hold both (see .paragraph-view in style.css). Decided on all the paragraphs, so
        // that filtering them does not change the layout under the reader.
        TransparentWebMarkupContainer layout = new TransparentWebMarkupContainer("layout");
        if (paragraphAnchors(anchorPrefix, response.getData()).stream().filter(a -> a != null).count() >= MIN_CONTENTS_ENTRIES) {
            layout.add(AttributeAppender.append("class", "has-contents"));
        }
        add(layout);

        TextField<String> filterField = new TextField<>("filter", filterModel);
        filterField.setOutputMarkupId(true);
        filterField.add(new FilterUpdatingBehavior() {
            @Override
            protected void onUpdate(AjaxRequestTarget target) {
                if (filteredDataProvider != null && paragraphsContainer != null) {
                    filteredDataProvider.setFilterText(filterModel.getObject());
                    paragraphsContainer.addOrReplace(buildParagraphsView());
                    contents.addOrReplace(buildContentsView());
                    target.add(paragraphsContainer, contents);
                }
            }
        });
        filterField.setVisible(!fitsOnFirstPage());
        add(filterField);

        populateComponent();
    }

    @Override
    protected void populateComponent() {
        filteredDataProvider = new FilteredQueryResultDataProvider(new QueryResultDataProvider(response.getData()), response);

        paragraphsContainer = new WebMarkupContainer("paragraphs-container");
        paragraphsContainer.setOutputMarkupId(true);
        paragraphsContainer.add(buildParagraphsView());
        paragraphsContainer.add(new Label("no-records", emptyNote()) {
            @Override
            protected void onConfigure() {
                super.onConfigure();
                setVisible(filteredDataProvider.getFilteredData().isEmpty());
            }
        });
        add(paragraphsContainer);

        contents = new WebMarkupContainer("contents") {
            @Override
            protected void onConfigure() {
                super.onConfigure();
                setVisible(paragraphAnchors(anchorPrefix, response.getData()).stream().filter(a -> a != null).count() >= MIN_CONTENTS_ENTRIES
                        && !filteredDataProvider.getFilteredData().isEmpty());
            }
        };
        contents.setOutputMarkupPlaceholderTag(true);
        contents.add(buildContentsView());
        add(contents);
    }

    /**
     * The fragment identifier of each of the given paragraphs, in order, or null for one
     * without a title, which has no heading to jump to. An anchor joins the view's prefix
     * and a slug of the paragraph's title with a double hyphen, which no slug contains, so
     * it can never equal the anchor of a view section or of the page chrome; repeated
     * titles within the view are numbered on, as repeated view titles are.
     *
     * @param prefix     what the anchors start with
     * @param paragraphs the paragraphs, as the query returned them
     * @return one anchor or null per paragraph
     */
    static List<String> paragraphAnchors(String prefix, List<ApiResponseEntry> paragraphs) {
        Set<String> used = new HashSet<>();
        List<String> anchors = new ArrayList<>(paragraphs.size());
        for (ApiResponseEntry paragraph : paragraphs) {
            String slug = ViewAnchors.slugify(paragraph.get("title"));
            if (slug.isEmpty()) {
                anchors.add(null);
                continue;
            }
            String base = prefix + "--" + slug;
            String anchor = base;
            int n = 2;
            while (!used.add(anchor)) {
                anchor = base + "-" + n++;
            }
            anchors.add(anchor);
        }
        return anchors;
    }

    /**
     * The "On this page" entries: a link to each titled paragraph shown.
     */
    private ListView<ApiResponseEntry> buildContentsView() {
        List<ApiResponseEntry> shown = filteredDataProvider.getFilteredData();
        List<String> anchors = paragraphAnchors(anchorPrefix, shown);
        List<ApiResponseEntry> titled = new ArrayList<>();
        List<String> titledAnchors = new ArrayList<>();
        for (int i = 0; i < shown.size(); i++) {
            if (anchors.get(i) != null) {
                titled.add(shown.get(i));
                titledAnchors.add(anchors.get(i));
            }
        }
        return new ListView<>("entries", titled) {
            @Override
            protected void populateItem(ListItem<ApiResponseEntry> item) {
                item.add(AttributeModifier.replace("href", "#" + titledAnchors.get(item.getIndex())));
                item.add(new Label("title", item.getModelObject().get("title")));
            }
        };
    }

    private ListView<ApiResponseEntry> buildParagraphsView() {
        List<ApiResponseEntry> shown = filteredDataProvider.getFilteredData();
        List<String> anchors = paragraphAnchors(anchorPrefix, shown);
        return new ListView<>("paragraphs", shown) {
            @Override
            protected void populateItem(ListItem<ApiResponseEntry> item) {
                // The target of its entry in the contents, and a link to the paragraph
                // within the page (nanodash.js scrolls to it once the view has loaded).
                String anchor = anchors.get(item.getIndex());
                if (anchor != null) item.add(AttributeModifier.replace("id", anchor));
                String title = item.getModelObject().get("title");
                boolean hasTitle = title != null && !title.isBlank();
                // A row whose query names the paragraph's own IRI (a "paragraph" column)
                // gets a way to its part page (issue #701): the heading becomes a link and
                // the row menu gains an "open" entry. The body stays prose, never a link.
                // Without a navigation context there is no part page to link to, so the
                // heading stays plain.
                String paragraphId = item.getModelObject().get("paragraph");
                NanodashPageRef partRef = paragraphId != null && Utils.isUriValue(paragraphId)
                        ? partPageRef(paragraphId, hasTitle ? title : null) : null;
                // For a title-less paragraph (e.g. a space description) hide the
                // empty heading and float the source link into the corner (via
                // the "no-title" class) so the header takes no vertical line.
                WebMarkupContainer header = new WebMarkupContainer("header");
                if (!hasTitle) header.add(new AttributeAppender("class", " no-title"));
                WebMarkupContainer heading = new WebMarkupContainer("heading");
                heading.setVisible(hasTitle);
                heading.add(new Label("title", title).setVisible(partRef == null));
                if (partRef == null) {
                    heading.add(new WebMarkupContainer("title-link").setVisible(false));
                } else {
                    heading.add(partRef.createComponent("title-link", title));
                }
                header.add(heading);
                // The view's entry actions, followed by the "open" entry to the row's own
                // part page where there is one, and the former "^" source link as a
                // "source" entry, bundled into a per-paragraph dropdown as in the other
                // view types.
                List<AbstractLink> links = ViewActionMappings.buildEntryActionLinks(viewDisplay.getView(),
                        item.getModelObject(), queryRef,
                        resourceWithProfile != null ? resourceWithProfile : pageResource,
                        contextId, partId, refRoot, postPublishTab);
                if (partRef != null) {
                    BookmarkablePageLink<Void> openLink = new BookmarkablePageLink<>("link", partRef.getPageClass(), partRef.getParameters());
                    openLink.setBody(Model.of("<span class=\"actionmenu-icon\">📄</span>open")).setEscapeModelStrings(false);
                    links.add(openLink);
                }
                String npId = item.getModelObject().get("np");
                if (npId != null && !npId.isBlank()) {
                    BookmarkablePageLink<Void> sourceLink = new BookmarkablePageLink<>("link", ExplorePage.class,
                            new PageParameters().set("id", npId));
                    sourceLink.add(NavigationContext.pageContextFallback());
                    sourceLink.setBody(Model.of("<span class=\"actionmenu-icon\">↗︎</span>source")).setEscapeModelStrings(false);
                    links.add(sourceLink);
                }
                if (links.isEmpty()) {
                    header.add(new Label("pnp").setVisible(false));
                } else {
                    header.add(new EntryActionMenu("pnp", links));
                }
                item.add(header);
                String content = item.getModelObject().get("content");
                item.add(new Label("content", content == null ? null : cellHtml(content)).setEscapeModelStrings(false));
            }
        };
    }

}
