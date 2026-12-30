package com.knowledgepixels.nanodash;

import com.knowledgepixels.nanodash.page.ErrorPage;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import uk.org.webcompere.systemstubs.environment.EnvironmentVariables;
import uk.org.webcompere.systemstubs.jupiter.SystemStub;
import uk.org.webcompere.systemstubs.jupiter.SystemStubsExtension;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The pages are sent with a content security policy under which the browser runs only the
 * scripts that Nanodash itself put on the page. That only works while the pages have no
 * script of their own, so the templates are checked for that too.
 */
@ExtendWith(SystemStubsExtension.class)
class ContentSecurityPolicyTest {

    private static final String HEADER = "Content-Security-Policy";
    private static final String REPORT_HEADER = "Content-Security-Policy-Report-Only";

    @SystemStub
    private final EnvironmentVariables envVars = new EnvironmentVariables();

    private WicketTester tester;

    @AfterEach
    void tearDown() {
        if (tester != null) tester.destroy();
    }

    private void startAPage() {
        tester = new WicketTester(new WicketApplication());
        tester.startPage(ErrorPage.class);
    }

    private static String directive(String policy, String name) {
        for (String d : policy.split(";")) {
            d = d.trim();
            if (d.equals(name) || d.startsWith(name + " ")) return d;
        }
        return null;
    }

    @Test
    void aPageIsSentWithThePolicy() {
        startAPage();
        String policy = tester.getLastResponse().getHeader(HEADER);
        assertNotNull(policy);
        assertNull(tester.getLastResponse().getHeader(REPORT_HEADER));
        assertEquals("default-src 'none'", directive(policy, "default-src"));
        assertEquals("base-uri 'self'", directive(policy, "base-uri"));
        assertEquals("frame-ancestors 'self'", directive(policy, "frame-ancestors"));
        // Where a form may lead stays open: publishing can end at an address elsewhere.
        assertNull(directive(policy, "form-action"));
    }

    @Test
    void onlyScriptsWithTheNumberOfTheResponseRun() {
        startAPage();
        String scripts = directive(tester.getLastResponse().getHeader(HEADER), "script-src");
        assertNotNull(scripts);
        assertTrue(scripts.matches("script-src 'nonce-[A-Za-z0-9_-]{16,}' 'strict-dynamic'"), scripts);
    }

    @Test
    void everyScriptOfAPageCarriesThatNumber() {
        startAPage();
        String policy = tester.getLastResponse().getHeader(HEADER);
        Matcher nonce = Pattern.compile("'nonce-([^']+)'").matcher(policy);
        assertTrue(nonce.find());
        Matcher tag = Pattern.compile("<script\\b[^>]*>").matcher(tester.getLastResponse().getDocument());
        int count = 0;
        while (tag.find()) {
            // A block of data, such as the description of the page for search engines, is not run.
            if (tag.group().contains("application/ld+json") || tag.group().contains("application/json")) continue;
            count++;
            assertTrue(tag.group().contains("nonce=\"" + nonce.group(1) + "\""), tag.group());
        }
        assertTrue(count > 0);
    }

    @Test
    void theNumberDiffersFromOneResponseToTheNext() {
        startAPage();
        String first = tester.getLastResponse().getHeader(HEADER);
        tester.startPage(ErrorPage.class);
        assertFalse(first.equals(tester.getLastResponse().getHeader(HEADER)));
    }

    @Test
    void reportModeOnlyReports() {
        envVars.set("NANODASH_CONTENT_SECURITY_POLICY", "report");
        startAPage();
        assertNull(tester.getLastResponse().getHeader(HEADER));
        String policy = tester.getLastResponse().getHeader(REPORT_HEADER);
        assertNotNull(policy);
        assertNotNull(directive(policy, "script-src"));
    }

    @Test
    void offSendsNoPolicy() {
        envVars.set("NANODASH_CONTENT_SECURITY_POLICY", "off");
        startAPage();
        assertNull(tester.getLastResponse().getHeader(HEADER));
        assertNull(tester.getLastResponse().getHeader(REPORT_HEADER));
    }

    @Test
    void anUnknownModeEnforces() {
        envVars.set("NANODASH_CONTENT_SECURITY_POLICY", "none");
        assertEquals("enforce", new NanodashPreferences().getContentSecurityPolicy());
        NanodashPreferences prefs = new NanodashPreferences();
        envVars.set("NANODASH_CONTENT_SECURITY_POLICY", "");
        assertEquals("enforce", prefs.getContentSecurityPolicy());
        prefs.setContentSecurityPolicy("report");
        assertEquals("report", prefs.getContentSecurityPolicy());
    }

    @Test
    void theAnalyticsServerMayBeReportedTo() {
        envVars.set("NANODASH_UMAMI_SCRIPT_URL", "https://stats.example.org/script.js");
        envVars.set("NANODASH_UMAMI_WEBSITE_ID", "abc");
        startAPage();
        assertEquals("connect-src 'self' https://stats.example.org",
                directive(tester.getLastResponse().getHeader(HEADER), "connect-src"));
    }

    @Test
    void originOfAnAddress() {
        assertEquals("https://stats.example.org", WicketApplication.originOf("https://Stats.Example.org/script.js?x=1"));
        assertEquals("http://localhost:3000", WicketApplication.originOf(" http://localhost:3000/a "));
        assertNull(WicketApplication.originOf(null));
        assertNull(WicketApplication.originOf(""));
        assertNull(WicketApplication.originOf("/script.js"));
        assertNull(WicketApplication.originOf("data:text/javascript,1"));
        assertNull(WicketApplication.originOf("https://exa mple.org/"));
        // Nothing but the origin gets into the policy, whatever the setting holds.
        assertEquals("https://example.org", WicketApplication.originOf("https://example.org/a;script-src%20*"));
    }

    private static final Pattern HANDLER_ATTRIBUTE = Pattern.compile("<[a-zA-Z][^<>]*\\son[a-z]+\\s*=", Pattern.DOTALL);
    private static final Pattern SCRIPT_TAG = Pattern.compile("<script\\b[^>]*>", Pattern.CASE_INSENSITIVE);
    private static final Pattern SCRIPT_ADDRESS = Pattern.compile("(href|src|action)\\s*=\\s*[\"']\\s*javascript:", Pattern.CASE_INSENSITIVE);
    private static final Pattern PREVIEW_ONLY = Pattern.compile("<wicket:remove>.*?</wicket:remove>", Pattern.DOTALL);
    private static final Pattern SENT_PART = Pattern.compile("<wicket:(panel|extend|border|head)\\b[^>]*>.*?</wicket:\\1>", Pattern.DOTALL);
    private static final Pattern PART_OF_A_PAGE = Pattern.compile("<wicket:(panel|extend|border)\\b");

    /**
     * The markup of a template that reaches a browser. Of a panel, and of a page that extends
     * another, that is what stands inside the wicket tags; the rest of such a file, and what
     * is inside wicket:remove, is there for looking at the template itself in a browser.
     */
    static String sentMarkup(String markup) {
        String sent = PREVIEW_ONLY.matcher(markup).replaceAll("");
        if (!PART_OF_A_PAGE.matcher(sent).find()) return sent;
        StringBuilder parts = new StringBuilder();
        Matcher part = SENT_PART.matcher(sent);
        while (part.find()) parts.append(part.group()).append('\n');
        return parts.toString();
    }

    /**
     * What a template has that the policy would keep from running.
     */
    static List<String> scriptsOfItsOwn(String markup) {
        String sent = sentMarkup(markup);
        List<String> found = new ArrayList<>();
        Matcher handler = HANDLER_ATTRIBUTE.matcher(sent);
        while (handler.find()) found.add("handler attribute: " + handler.group().replaceAll("\\s+", " "));
        Matcher script = SCRIPT_TAG.matcher(sent);
        while (script.find()) {
            String tag = script.group();
            if (tag.contains("application/json") || tag.contains("application/ld+json")) continue;
            found.add("script: " + tag);
        }
        Matcher address = SCRIPT_ADDRESS.matcher(sent);
        while (address.find()) found.add("script address: " + address.group());
        return found;
    }

    @Test
    void theCheckOfTheTemplatesFindsWhatItShould() {
        assertEquals(1, scriptsOfItsOwn("<div onclick=\"x()\">a</div>").size());
        assertEquals(1, scriptsOfItsOwn("<span\n  class=\"a\"\n  onmouseenter='x()'>a</span>").size());
        assertEquals(1, scriptsOfItsOwn("<script>x()</script>").size());
        assertEquals(1, scriptsOfItsOwn("<script src=\"a.js\"></script>").size());
        assertEquals(1, scriptsOfItsOwn("<a href=\"javascript:x()\">a</a>").size());
        assertEquals(0, scriptsOfItsOwn("<div data-on-click=\"expandOverflow\">a</div>").size());
        assertEquals(0, scriptsOfItsOwn("<p>the button is on = the default</p>").size());
        assertEquals(0, scriptsOfItsOwn("<script type=\"application/json\" wicket:id=\"data\"></script>").size());
        assertEquals(0, scriptsOfItsOwn("<wicket:remove><script src=\"a.js\"></script></wicket:remove><p>a</p>").size());
        // Of a panel only the inside is sent, and what it adds to the head of the page.
        assertEquals(0, scriptsOfItsOwn("<html><head><script src=\"a.js\"></script></head><body><wicket:panel><p>a</p></wicket:panel></body></html>").size());
        assertEquals(1, scriptsOfItsOwn("<html><body><wicket:panel><p onclick=\"x()\">a</p></wicket:panel></body></html>").size());
        assertEquals(1, scriptsOfItsOwn("<html><head><wicket:head><script>x()</script></wicket:head></head><body><wicket:extend><p>a</p></wicket:extend></body></html>").size());
    }

    @Test
    void noTemplateHasAScriptOfItsOwn() throws IOException {
        Path templates = Path.of("src/main/java");
        assertTrue(Files.isDirectory(templates), "run from the project directory");
        List<String> found = new ArrayList<>();
        int count = 0;
        try (Stream<Path> files = Files.walk(templates)) {
            for (Path file : (Iterable<Path>) files.filter(p -> p.toString().endsWith(".html"))::iterator) {
                count++;
                for (String s : scriptsOfItsOwn(Files.readString(file, StandardCharsets.UTF_8))) {
                    found.add(templates.relativize(file) + ": " + s);
                }
            }
        }
        assertTrue(count > 100, "templates found: " + count);
        assertEquals(List.of(), found, "A script in a template does not run under the content security policy:"
                + " name the action in a data-on-click attribute and add it to elementActions in nanodash.js,"
                + " or add the script as a header item in the component");
    }

}
