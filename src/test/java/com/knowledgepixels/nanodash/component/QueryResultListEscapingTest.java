package com.knowledgepixels.nanodash.component;

import com.knowledgepixels.nanodash.GrlcQuery;
import com.knowledgepixels.nanodash.ViewDisplay;
import com.knowledgepixels.nanodash.WicketApplication;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.nanopub.extra.services.ApiResponse;
import org.nanopub.extra.services.ApiResponseEntry;
import org.nanopub.extra.services.QueryRef;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

/**
 * The values a list view shows come out of nanopublications that anybody can publish, so no
 * value may reach the page as markup of its own: text is escaped, and what is given as HTML
 * goes through the sanitizer.
 */
class QueryResultListEscapingTest {

    private static final String QUERY_ID = "RAqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqq/get-items";

    private WicketTester tester;
    private MockedStatic<GrlcQuery> grlc;

    @BeforeEach
    void setUp() {
        tester = new WicketTester(new WicketApplication());
        GrlcQuery query = mock(GrlcQuery.class);
        when(query.getLabel()).thenReturn("Items");
        grlc = mockStatic(GrlcQuery.class);
        grlc.when(() -> GrlcQuery.get(any(QueryRef.class))).thenReturn(query);
    }

    @AfterEach
    void tearDown() {
        grlc.close();
        tester.destroy();
    }

    private String render(String value, String label) {
        ApiResponse response = new ApiResponse();
        response.setHeader(label == null ? new String[]{"title"} : new String[]{"title", "title_label"});
        ApiResponseEntry row = new ApiResponseEntry();
        row.add("title", value);
        if (label != null) row.add("title_label", label);
        response.add(row);
        tester.startComponentInPage(new QueryResultList("r", new QueryRef(QUERY_ID), response, new ViewDisplay(10)));
        return tester.getLastResponseAsString();
    }

    /**
     * A value that starts as text is not taken for HTML, so it is not sanitized; it used to be
     * written to the page as it was.
     */
    @Test
    void markupInAPlainValueIsEscaped() {
        String html = render("Call for papers <img src=x onerror=alert(1)><script>alert(2)</script>", null);
        assertFalse(html.contains("<img src=x"), html);
        assertFalse(html.contains("<script>alert(2)"), html);
        assertTrue(html.contains("Call for papers &lt;img src=x onerror=alert(1)&gt;&lt;script&gt;alert(2)&lt;/script&gt;"), html);
    }

    @Test
    void markupInALabelIsEscaped() {
        String html = render("some value", "A label <img src=x onerror=alert(1)>");
        assertFalse(html.contains("<img src=x"), html);
        assertTrue(html.contains("A label &lt;img src=x onerror=alert(1)&gt;"), html);
    }

    @Test
    void aValueGivenAsHtmlIsSanitized() {
        String html = render("<p>Some <b>bold</b> text<img src=\"https://example.org/x.png\" onerror=\"alert(1)\"><script>alert(2)</script></p>", null);
        assertTrue(html.contains("<b>bold</b>"), html);
        assertFalse(html.contains("onerror"), html);
        assertFalse(html.contains("alert(2)"), html);
    }

    @Test
    void plainTextIsShownAsItIs() {
        String html = render("Fish & chips, 3 > 2", null);
        assertTrue(html.contains("Fish &amp; chips, 3 &gt; 2"), html);
    }

}
