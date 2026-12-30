package com.knowledgepixels.nanodash.connector;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import java.util.List;

import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.nanopub.extra.services.ApiResponse;

import com.knowledgepixels.nanodash.ApiCache;
import com.knowledgepixels.nanodash.NanodashSession;
import com.knowledgepixels.nanodash.WicketApplication;

/**
 * The connector overview page is built in one go, so it has to come out whole whatever its
 * queries do: a list whose query gives no response is shown with a note in its place.
 */
class GenOverviewPageTest {

    private static final String NOTE = "This list could not be loaded right now.";

    private WicketTester tester;

    @BeforeEach
    void setUp() {
        tester = new WicketTester(new WicketApplication());
    }

    private String render(ApiResponse responseOfEveryQuery) {
        try (MockedStatic<ApiCache> apiCache = mockStatic(ApiCache.class, CALLS_REAL_METHODS)) {
            apiCache.when(() -> ApiCache.retrieveResponseWithin(any(), anyLong())).thenReturn(responseOfEveryQuery);
            tester.startPage(GenOverviewPage.class, new PageParameters().set("journal", "ios/ds"));
        }
        tester.assertRenderedPage(GenOverviewPage.class);
        return tester.getLastResponseAsString();
    }

    private static int count(String text, String part) {
        return text.split(java.util.regex.Pattern.quote(part), -1).length - 1;
    }

    @Test
    void rendersWithANoteForEachListWithoutResponse() {
        String html = render(null);

        // The accepted ones, the candidates and the reactions are asked for in any case; the
        // visitor's own candidates only with a user, which a local profile can provide here.
        boolean hasUser = ((NanodashSession) tester.getSession()).getUserIri() != null;
        assertEquals(hasUser ? 4 : 3, count(html, NOTE), html);
    }

    @Test
    void showsNoNoteForAListThatIsMerelyEmpty() {
        ApiResponse empty = mock(ApiResponse.class);
        when(empty.getData()).thenReturn(List.of());

        String html = render(empty);

        assertFalse(html.contains(NOTE), html);
    }

}
