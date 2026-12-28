package com.knowledgepixels.nanodash;

import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A request that makes a page do something is only followed if it comes from a page of this
 * instance, and a form only if it is submitted with its own method. Otherwise a page anywhere
 * on the web, or just the address of an image in a nanopublication, could act as whoever looks
 * at it: publish with their key, above all.
 */
class RequestOriginTest {

    private WicketTester tester;

    @BeforeEach
    void setUp() {
        tester = new WicketTester(new WicketApplication());
        tester.getApplication().mountPage("/request-origin-test", RequestOriginTestPage.class);
        RequestOriginTestPage.submissions = 0;
        RequestOriginTestPage.clicks = 0;
        RequestOriginTestPage.submittedValue = null;
    }

    @AfterEach
    void tearDown() {
        tester.destroy();
    }

    @Test
    void aFormPostedFromItsOwnPageIsProcessed() {
        tester.startPage(RequestOriginTestPage.class);
        FormTester form = tester.newFormTester("form");
        form.setValue("field", "posted");
        form.submit();
        assertEquals(1, RequestOriginTestPage.submissions);
        assertEquals("posted", RequestOriginTestPage.submittedValue);
    }

    /**
     * Wicket by default reads the fields of a form from the URL of a GET request, so that a
     * link could submit it. Every form here is a NanodashForm, which does not.
     */
    @Test
    void aFormIsNotSubmittedByAGetRequest() {
        tester.startPage(RequestOriginTestPage.class);
        Form<?> form = (Form<?>) tester.getComponentFromLastRenderedPage("form");
        String url = form.urlForListener(new PageParameters()).toString();
        tester.getRequest().setMethod("GET");
        tester.executeUrl(url + "&field=from-the-url");
        assertEquals(0, RequestOriginTestPage.submissions);
    }

    @Test
    void aFormPostedFromAnotherSiteIsRefused() {
        tester.startPage(RequestOriginTestPage.class);
        FormTester form = tester.newFormTester("form");
        form.setValue("field", "posted");
        tester.getRequest().addHeader("Sec-Fetch-Site", "cross-site");
        form.submit();
        assertEquals(0, RequestOriginTestPage.submissions);
        assertEquals(403, tester.getLastResponse().getStatus());
    }

    @Test
    void aFormPostedWithAForeignOriginIsRefused() {
        // What a browser without the Sec-Fetch headers sends.
        tester.startPage(RequestOriginTestPage.class);
        FormTester form = tester.newFormTester("form");
        tester.getRequest().addHeader("Origin", "https://evil.example");
        form.submit();
        assertEquals(0, RequestOriginTestPage.submissions);
        assertEquals(403, tester.getLastResponse().getStatus());
    }

    /**
     * A browser sends the origin of the page with what a script of the page requests. The
     * address is the one of the test, which is not configured anywhere: it is compared with
     * where the request was sent to.
     */
    @Test
    void anAjaxRequestOfThePageItselfIsProcessed() {
        tester.startPage(RequestOriginTestPage.class);
        tester.getRequest().addHeader("Origin", "http://localhost");
        tester.clickLink("link");
        assertEquals(1, RequestOriginTestPage.clicks);

        tester.getRequest().addHeader("Origin", "http://localhost:8080");
        tester.clickLink("link");
        assertEquals(1, RequestOriginTestPage.clicks, "another port is another origin");
        assertEquals(403, tester.getLastResponse().getStatus());
    }

    @Test
    void aLinkWithAnActionWorksFromItsOwnPage() {
        tester.startPage(RequestOriginTestPage.class);
        tester.getRequest().addHeader("Sec-Fetch-Site", "same-origin");
        tester.clickLink("link");
        assertEquals(1, RequestOriginTestPage.clicks);
    }

    /**
     * A link elsewhere to the address of an action is refused, even though following a link
     * is the one thing another site may make a browser do with the session cookie attached.
     */
    @Test
    void aLinkWithAnActionIsRefusedFromAnotherSite() {
        tester.startPage(RequestOriginTestPage.class);
        tester.getRequest().addHeader("Sec-Fetch-Site", "cross-site");
        tester.getRequest().addHeader("Sec-Fetch-Mode", "navigate");
        tester.getRequest().addHeader("Sec-Fetch-Dest", "document");
        tester.clickLink("link");
        assertEquals(0, RequestOriginTestPage.clicks);
        assertEquals(403, tester.getLastResponse().getStatus());
    }

    /**
     * The address of an action given as the source of an image, within a page of this very
     * site: content from nanopublications can hold images, and the request for one comes from
     * the same origin.
     */
    @Test
    void anActionIsNotRunByLoadingItAsAnImage() {
        tester.startPage(RequestOriginTestPage.class);
        tester.getRequest().addHeader("Sec-Fetch-Site", "same-origin");
        tester.getRequest().addHeader("Sec-Fetch-Mode", "no-cors");
        tester.getRequest().addHeader("Sec-Fetch-Dest", "image");
        tester.clickLink("link");
        assertEquals(0, RequestOriginTestPage.clicks);
        assertEquals(403, tester.getLastResponse().getStatus());
    }

    /**
     * Opening a page is not an action: links from other sites to the pages here, parameters
     * included, are an ordinary way in.
     */
    @Test
    void aPageIsOpenedFromAnotherSite() {
        tester.getRequest().addHeader("Sec-Fetch-Site", "cross-site");
        tester.getRequest().addHeader("Origin", "https://elsewhere.example");
        tester.executeUrl("request-origin-test?template=https%3A%2F%2Fexample.org%2Ftemplate");
        tester.assertRenderedPage(RequestOriginTestPage.class);
        assertEquals(200, tester.getLastResponse().getStatus());
    }

    private static final Pattern PLAIN_FORM = Pattern.compile("new\\s+(Stateless)?Form\\s*<|extends\\s+(Stateless)?Form\\s*<");

    /**
     * Refusing a GET submission is a property of the form class, so no form may be made from
     * Wicket's own class directly.
     */
    @Test
    void everyFormIsANanodashForm() {
        Path sources = Path.of("src/main/java");
        try (Stream<Path> files = Files.walk(sources)) {
            List<Path> offenders = files
                    .filter(f -> f.toString().endsWith(".java") && !f.endsWith("NanodashForm.java"))
                    .filter(f -> {
                        try {
                            return PLAIN_FORM.matcher(Files.readString(f)).find();
                        } catch (IOException ex) {
                            throw new UncheckedIOException(ex);
                        }
                    }).toList();
            assertTrue(offenders.isEmpty(), "Forms not made from NanodashForm: " + offenders);
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

}
