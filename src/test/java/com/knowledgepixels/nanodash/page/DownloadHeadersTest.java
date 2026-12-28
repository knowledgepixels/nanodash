package com.knowledgepixels.nanodash.page;

import com.knowledgepixels.nanodash.Utils;
import com.knowledgepixels.nanodash.WicketApplication;
import com.knowledgepixels.nanodash.export.DocumentModel;
import com.knowledgepixels.nanodash.export.DocumentModel.Paragraph;
import com.knowledgepixels.nanodash.export.DocumentModel.Section;
import com.knowledgepixels.nanodash.export.DocumentModelBuilder;
import com.knowledgepixels.nanodash.utils.TestUtils;
import org.apache.wicket.protocol.http.mock.MockHttpServletResponse;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.nanopub.Nanopub;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockStatic;

/**
 * The downloads are made from what is in nanopublications, which anybody can publish, and
 * some are shown in the browser under the address of this site. The headers they are sent with
 * keep such a document from doing anything there as the user who looks at it.
 */
class DownloadHeadersTest {

    private WicketTester tester;

    @BeforeEach
    void setUp() {
        tester = new WicketTester(new WicketApplication());
    }

    @AfterEach
    void tearDown() {
        tester.destroy();
    }

    private static void assertContentIsConfined(MockHttpServletResponse response) {
        assertEquals("nosniff", response.getHeader("X-Content-Type-Options"));
        assertEquals("sandbox", response.getHeader("Content-Security-Policy"));
        assertEquals("noindex", response.getHeader("X-Robots-Tag"));
    }

    @Test
    void rdfIsServedAsItsTypeAndSandboxed() throws Exception {
        Nanopub np = TestUtils.createNanopub();
        // Answers for the one method; stubbing it on a mock that calls the real methods
        // would call the real one once, which looks the nanopublication up on the web.
        try (MockedStatic<Utils> utils = mockStatic(Utils.class, invocation ->
                "getAsNanopub".equals(invocation.getMethod().getName()) ? np : invocation.callRealMethod())) {
            tester.executeUrl("download-rdf?type=np&id=" + Utils.urlEncode(np.getUri().stringValue()));
        }
        MockHttpServletResponse response = tester.getLastResponse();
        assertEquals(200, response.getStatus());
        assertContentIsConfined(response);
        assertTrue(response.getHeader("Content-Disposition").startsWith("inline"), response.getHeader("Content-Disposition"));
        assertTrue(response.getDocument().contains(np.getUri().stringValue()));
    }

    private static DocumentModel document() {
        return new DocumentModel("A title", "https://example.org/resource",
                List.of(new Section("Section", "A description", List.of(Paragraph.of("Some text.")))));
    }

    @Test
    void theHtmlDocumentIsShownSandboxed() {
        try (MockedStatic<DocumentModelBuilder> builder = mockStatic(DocumentModelBuilder.class)) {
            builder.when(() -> DocumentModelBuilder.build(anyString(), anyString(), any())).thenReturn(document());
            tester.executeUrl("download-doc?type=space&id=https%3A%2F%2Fexample.org%2Fresource&format=html");
        }
        MockHttpServletResponse response = tester.getLastResponse();
        assertEquals(200, response.getStatus());
        assertContentIsConfined(response);
        assertTrue(response.getHeader("Content-Disposition").startsWith("inline"), response.getHeader("Content-Disposition"));
    }

    @Test
    void theRtfDocumentIsAFileToSave() {
        try (MockedStatic<DocumentModelBuilder> builder = mockStatic(DocumentModelBuilder.class)) {
            builder.when(() -> DocumentModelBuilder.build(anyString(), anyString(), any())).thenReturn(document());
            tester.executeUrl("download-doc?type=space&id=https%3A%2F%2Fexample.org%2Fresource&format=rtf");
        }
        MockHttpServletResponse response = tester.getLastResponse();
        assertEquals(200, response.getStatus());
        assertContentIsConfined(response);
        assertTrue(response.getHeader("Content-Disposition").startsWith("attachment"), response.getHeader("Content-Disposition"));
    }

}
