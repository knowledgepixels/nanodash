package com.knowledgepixels.nanodash.component;

import com.knowledgepixels.nanodash.WicketApplication;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The link shows a value that can come straight from the address of the page, so it is a link
 * only for what is a URI in an allowed scheme.
 */
class ExternalLinkWithActionsPanelTest {

    private WicketTester tester;

    @BeforeEach
    void setUp() {
        tester = new WicketTester(new WicketApplication());
    }

    @AfterEach
    void tearDown() {
        tester.destroy();
    }

    private String render(String url) {
        tester.startComponentInPage(new ExternalLinkWithActionsPanel("link", Model.of(url)));
        return tester.getLastResponseAsString();
    }

    @Test
    void aWebAddressIsLinked() {
        String html = render("https://example.org/thing");
        assertTrue(html.contains("href=\"https://example.org/thing\""), html);
    }

    @Test
    void aScriptAddressIsNotLinked() {
        String html = render("javascript:alert(document.cookie)");
        assertFalse(html.contains("href=\"javascript:"), html);
        assertTrue(html.contains("href=\"\""), html);
        // Still shown, as the text it is.
        assertTrue(html.contains("javascript:alert(document.cookie)"), html);
    }

}
