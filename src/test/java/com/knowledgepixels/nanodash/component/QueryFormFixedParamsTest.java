package com.knowledgepixels.nanodash.component;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.knowledgepixels.nanodash.GrlcQuery;
import com.knowledgepixels.nanodash.View;
import com.knowledgepixels.nanodash.ViewDisplay;
import com.knowledgepixels.nanodash.WicketApplication;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * On a resource page, a query-form view's form leaves out the parameters the page fills in
 * from its resource, such as the space to search in. The results page the form leads to
 * shows the form again; it must leave them out too, and not offer them as fields to edit.
 */
class QueryFormFixedParamsTest {

    private static final String SPACE = "https://w3id.org/spaces/cra-vocs";

    private WicketTester tester;

    @BeforeEach
    void setUp() {
        tester = new WicketTester(new WicketApplication());
    }

    @AfterEach
    void tearDown() {
        tester.destroy();
    }

    @Test
    void parametersFilledByResourcePage() {
        assertTrue(QueryFormPanel.isFilledByResourcePage("space", "space"));
        assertTrue(QueryFormPanel.isFilledByResourcePage("spaceNamespace", "space"));
        assertTrue(QueryFormPanel.isFilledByResourcePage("spaceNp", "space"));
        assertTrue(QueryFormPanel.isFilledByResourcePage("context", "space"));
        assertTrue(QueryFormPanel.isFilledByResourcePage("root_np", null));
        assertFalse(QueryFormPanel.isFilledByResourcePage("search", "space"));
        assertFalse(QueryFormPanel.isFilledByResourcePage("space", null));
        assertFalse(QueryFormPanel.isFilledByResourcePage(null, "space"));
    }

    @Test
    void filledByResourcePageKeepsAllValuesOfThoseParameters() {
        Multimap<String, String> params = ArrayListMultimap.create();
        params.put("space", SPACE);
        params.put("space", "https://w3id.org/spaces/cra-vocs-alt");
        params.put("search", "bloed");

        Multimap<String, String> fixed = QueryFormPanel.filledByResourcePage(params, "space");

        assertEquals(List.of(SPACE, "https://w3id.org/spaces/cra-vocs-alt"), fixed.get("space"));
        assertFalse(fixed.containsKey("search"));
    }

    @Test
    void resultsPageFormShowsOnlyTheFieldsTheUserFilledIn() {
        GrlcQuery query = mock(GrlcQuery.class);
        when(query.getPlaceholdersList()).thenReturn(List.of("_space_multi_iri", "_search"));
        View view = mock(View.class);
        when(view.getQuery()).thenReturn(query);
        when(view.getQueryField()).thenReturn("space");
        ViewDisplay viewDisplay = mock(ViewDisplay.class);
        when(viewDisplay.getView()).thenReturn(view);
        when(viewDisplay.getTitle()).thenReturn("Search the vocabularies");

        // The parameters as the results page gets them from its URL.
        Multimap<String, String> queryParams = ArrayListMultimap.create();
        queryParams.put("space", SPACE);
        queryParams.put("search", "bloed");

        tester.startComponentInPage(new QueryFormPanel("queryform", viewDisplay,
                QueryFormPanel.filledByResourcePage(queryParams, "space"), queryParams, null));

        String html = tester.getLastResponseAsString();
        assertTrue(html.contains("value=\"bloed\""), "the search text is a field, filled with what was searched");
        assertFalse(html.contains(SPACE), "the space is no field");
    }

}
