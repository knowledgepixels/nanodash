package com.knowledgepixels.nanodash;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.wicket.markup.html.link.ExternalLink;
import org.apache.wicket.model.Model;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.util.tester.WicketTester;
import org.eclipse.rdf4j.model.IRI;
import org.eclipse.rdf4j.model.Literal;
import org.eclipse.rdf4j.model.Statement;
import org.eclipse.rdf4j.model.util.Values;
import static org.eclipse.rdf4j.model.util.Values.iri;
import static org.eclipse.rdf4j.model.util.Values.literal;
import org.eclipse.rdf4j.model.vocabulary.FOAF;
import org.eclipse.rdf4j.model.vocabulary.RDF;
import org.eclipse.rdf4j.model.vocabulary.XSD;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;
import org.nanopub.MalformedNanopubException;
import org.nanopub.Nanopub;
import org.nanopub.NanopubAlreadyFinalizedException;
import org.nanopub.NanopubCreator;
import org.nanopub.NanopubUtils;
import org.nanopub.vocabulary.FIP;
import org.nanopub.vocabulary.NPX;
import org.wicketstuff.select2.Response;
import org.wicketstuff.select2.Select2Choice;
import org.wicketstuff.select2.StringTextChoiceProvider;

import com.knowledgepixels.nanodash.utils.TestUtils;

class UtilsTest {

    private final String ARTIFACT_CODE = "RAAnO3U0Lc56gbYHz5MZD440460c88Qfiz8cTfP58nvvs";
    private final String BASE_URI = "https://w3id.org/np/";
    private final String NANOPUB_IRI = BASE_URI + ARTIFACT_CODE;

    @Test
    void getShortNameFromURI() {
        IRI iri = Values.iri("http://knowledgepixels.com/resource#any12345");
        String shortName = "any12345";
        String shortNameRetrieved = Utils.getShortNameFromURI(iri);
        assertEquals(shortName, shortNameRetrieved);
    }

    @Test
    void getShortNameFromURIAsString() {
        String iriAsString = Values.iri("http://knowledgepixels.com/resource#any12345").stringValue();
        String shortName = "any12345";
        String shortNameRetrieved = Utils.getShortNameFromURI(iriAsString);
        assertEquals(shortName, shortNameRetrieved);
    }

    @Test
    void getShortNameFromDOIURI() {
        String iriAsString = Values.iri("https://doi.org/10.1234/any12345").stringValue();
        String shortName = "doi:10.1234/any12345";
        String shortNameRetrieved = Utils.getShortNameFromURI(iriAsString);
        assertEquals(shortName, shortNameRetrieved);

        iriAsString = Values.iri("http://dx.doi.org/10.1234/any6789").stringValue();
        shortName = "doi:10.1234/any6789";
        shortNameRetrieved = Utils.getShortNameFromURI(iriAsString);
        assertEquals(shortName, shortNameRetrieved);
    }

    @Test
    void getShortNameWithHash() {
        String iriAsString = Values.iri("https://knowledgepixels.com/resource/any12345").stringValue();
        String shortName = "any12345";
        String shortNameRetrieved = Utils.getShortNameFromURI(iriAsString);
        assertEquals(shortName, shortNameRetrieved);
    }

    @Test
    void getShortNanopubId() {
        String shortNanopubId = Utils.getShortNanopubId(NANOPUB_IRI);
        String expectedShortNanopubId = "RAAnO3U0Lc";
        assertEquals(expectedShortNanopubId, shortNanopubId);
    }

    @Test
    void getShortOrcidId() {
        IRI orcidId = Values.iri("https://orcid.org/0000-0000-0000-0000");
        String shortOrcidId = Utils.getShortOrcidId(orcidId);
        String expectedShortOrcidId = "0000-0000-0000-0000";
        assertEquals(expectedShortOrcidId, shortOrcidId);
    }

    @Test
    void getUriPostfix() {
        String postfix = Utils.getUriPostfix(NANOPUB_IRI);
        assertEquals(ARTIFACT_CODE, postfix);
    }

    @Test
    void getUriPostfixWithHash() {
        String uri = BASE_URI + "example#" + ARTIFACT_CODE;
        String postfix = Utils.getUriPostfix(uri);
        assertEquals(ARTIFACT_CODE, postfix);
    }

    @Test
    void getUriPrefix() {
        String prefix = Utils.getUriPrefix(NANOPUB_IRI);
        assertEquals(BASE_URI, prefix);
    }

    @Test
    void getUriPrefixWithHash() {
        String uri = BASE_URI + "example#" + ARTIFACT_CODE;
        String prefix = Utils.getUriPrefix(uri);
        assertEquals(BASE_URI + "example#", prefix);
    }

    @Test
    void isUriPostfix() {
        String postfix = Utils.getUriPostfix(NANOPUB_IRI);
        assertTrue(Utils.isUriPostfix(postfix));
        assertFalse(Utils.isUriPostfix("wrong:Postfix"));
    }

    @Test
    void sanitizeHtmlPolicyAllowsSafeHtmlElements() {
        String rawHtml = "<p>Paragraph</p><a href=\"https://knowledgepixels.com\">Link</a><img src=\"https://example.org/image.jpg\">";
        String sanitizedHtml = Utils.sanitizeHtml(rawHtml);
        assertEquals("<p>Paragraph</p><a href=\"https://knowledgepixels.com\" rel=\"nofollow\">Link</a><img src=\"https://example.org/image.jpg\" />", sanitizedHtml);
    }

    @Test
    void sanitizeHtmlPolicyRemovesUnsafeAttributes() {
        String rawHtml = "<img src=\"https://example.org/image.jpg\" onerror=\"alert('XSS')\">";
        String sanitizedHtml = Utils.sanitizeHtml(rawHtml);
        assertEquals("<img src=\"https://example.org/image.jpg\" />", sanitizedHtml);
    }

    /**
     * The browser of whoever looks at a page requests its images, with their session if the
     * address is one of this instance. So the address of an action here (publishing, say) must
     * not get through as an image: any relative address is one of this instance, and so is one
     * that names its host, in whatever way a browser reads as that host.
     */
    @Test
    void sanitizeHtmlDropsImagesThatPointAtThisInstance() {
        // Without a configured website URL, this instance is at http://localhost:37373/.
        NanodashPreferences.setSettingFile(new java.io.File("target/no-such-preferences.yml"));
        try {
            sanitizeHtmlDropsImagesThatPointAtLocalhost();
        } finally {
            NanodashPreferences.setSettingFile(null);
        }
    }

    private static void sanitizeHtmlDropsImagesThatPointAtLocalhost() {
        for (String src : List.of(
                "image.jpg", "/publish?1-1.-form-form&amp;x=y", "./publish", "?1-1.-form", "//localhost:37373/publish",
                "http://localhost:37373/publish?1-1.-form-form", "https://localhost/publish", "HTTP://LOCALHOST:37373/publish",
                "http://user@localhost:37373/publish", "http://localhost.:37373/publish", "http://localhost\\@example.org/publish",
                "http:/localhost:37373/publish", "http:localhost:37373/publish", "http:\\\\localhost:37373/publish",
                "http://local\thost:37373/publish", "http://%6cocalhost:37373/publish", "http://ｌｏｃａｌｈｏｓｔ:37373/publish")) {
            String sanitized = Utils.sanitizeHtml("<p>text</p><img src=\"" + src + "\">");
            assertEquals("<p>text</p>", sanitized, "for src: " + src);
        }
    }

    @Test
    void sanitizeHtmlKeepsImagesOnOtherHosts() {
        assertEquals("<img src=\"https://example.org/a/b.png?x&#61;1\" />",
                Utils.sanitizeHtml("<img src=\"https://example.org/a/b.png?x=1\">"));
        assertEquals("<img src=\"http://example.org/b.png\" />",
                Utils.sanitizeHtml("<img src=\" http://example.org/b.png \">"));
    }

    /**
     * Images given as data: or in another scheme were never let through, and still are not.
     */
    @Test
    void sanitizeHtmlDropsImagesThatAreNotOnTheWeb() {
        for (String src : List.of("data:image/png;base64,iVBORw0KGgo=", "javascript:alert(1)", "ipfs://bafy/x.png", "file:///etc/passwd")) {
            assertEquals("", Utils.sanitizeHtml("<img src=\"" + src + "\">"), "for src: " + src);
        }
    }

    @Test
    void isExternalImageUrlKnowsTheHostOfTheCurrentRequest() {
        WicketTester tester = new WicketTester();
        try {
            // The tester's requests go to "localhost"; an instance can be reached under a
            // name other than the configured one.
            assertFalse(Utils.isExternalImageUrl("https://localhost/x.png"));
            assertTrue(Utils.isExternalImageUrl("https://example.org/x.png"));
        } finally {
            tester.destroy();
        }
    }

    @Test
    void isHttpUrlTakesWebAddressesOnly() {
        assertTrue(Utils.isHttpUrl("https://nanodash.example.org/"));
        assertTrue(Utils.isHttpUrl("http://localhost:37373"));
        for (String url : List.of("javascript:alert(1)", "data:text/html,x", "ipfs://bafy", "did:example:123", "/publish",
                "https://", "https:///x", "nanodash.example.org", "https://exa mple.org", "")) {
            assertFalse(Utils.isHttpUrl(url), url);
        }
        assertFalse(Utils.isHttpUrl(null));
    }

    @Test
    void isLocalRedirectUrlTakesAddressesOfThisInstanceOnly() {
        // Without a configured website URL, this instance is at http://localhost:37373/.
        NanodashPreferences.setSettingFile(new java.io.File("target/no-such-preferences.yml"));
        try {
            isLocalRedirectUrlTakesAddressesOfLocalhostOnly();
        } finally {
            NanodashPreferences.setSettingFile(null);
        }
    }

    private static void isLocalRedirectUrlTakesAddressesOfLocalhostOnly() {
        for (String url : List.of("/user?id=https%3A%2F%2Forcid.org%2F0000-0002-1825-0097&tab=about", "/connector/ios/np", "/",
                "http://localhost:37373", "http://localhost:37373/space?id=x", "http://localhost:37373?x=y")) {
            assertTrue(Utils.isLocalRedirectUrl(url), url);
        }
        for (String url : List.of("https://evil.example/", "//evil.example/", "/\\evil.example/", "\\\\evil.example", "http://localhost:37373.evil.example/",
                "http://localhost:37373@evil.example/", "http://localhost:3737", "javascript:alert(1)", "user?id=x", "/a\tb", " /x", "")) {
            assertFalse(Utils.isLocalRedirectUrl(url), url);
        }
        assertFalse(Utils.isLocalRedirectUrl(null));
    }

    @Test
    void toJsStringLeavesNoWayOutOfTheLiteral() {
        assertEquals("\"plain\"", Utils.toJsString("plain"));
        String literal = Utils.toJsString("a'b\"c\\d\ne</script>\u2028f");
        for (String raw : List.of("'", "</script>", "\n", "\u2028")) {
            assertFalse(literal.contains(raw), literal);
        }
        // The backslash and the quotation mark are there, but escaped.
        assertTrue(literal.contains("\\\\d"), literal);
        assertTrue(literal.contains("b\\\"c"), literal);
        assertTrue(literal.startsWith("\"") && literal.endsWith("\""), literal);
        assertEquals("\"\"", Utils.toJsString(null));
    }

    @Test
    void getUriLinkGivesNoHrefToWhatIsNotAUri() {
        for (String uri : List.of("javascript:alert(1)", "data:text/html,<script>alert(1)</script>", "vbscript:x", "just text")) {
            ExternalLink el = Utils.getUriLink("uri", uri);
            assertEquals("", el.getDefaultModelObject(), uri);
        }
        assertEquals("https://example.org/x", Utils.getUriLink("uri", "https://example.org/x").getDefaultModelObject());
    }

    @Test
    void sanitizeHtmlPolicyPreservesAllowedProtocols() {
        String rawHtml = "<a href=\"mailto:test@knowledgepixels.com\">Email</a>";
        String sanitizedHtml = Utils.sanitizeHtml(rawHtml);
        assertEquals("<a href=\"mailto:test&#64;knowledgepixels.com\" rel=\"nofollow\">Email</a>", sanitizedHtml);
    }

    @Test
    void isHtmlLiteralRecognizesRdfHtmlDatatype() {
        assertTrue(Utils.isHtmlLiteral(literal("<p>Hello</p>", RDF.HTML)));
        assertTrue(Utils.isHtmlLiteral(literal("no tags at all", RDF.HTML)),
                "the datatype decides, not the content");
    }

    @Test
    void isHtmlLiteralRejectsOtherValues() {
        assertFalse(Utils.isHtmlLiteral(literal("<p>Hello</p>")), "plain string literal");
        assertFalse(Utils.isHtmlLiteral(literal("<p>Hello</p>", "en")), "language-tagged literal");
        assertFalse(Utils.isHtmlLiteral(literal("42", XSD.INTEGER)), "other datatype");
        assertFalse(Utils.isHtmlLiteral(iri("https://example.org/thing")), "IRI");
        assertFalse(Utils.isHtmlLiteral(null), "null");
    }

    @Test
    void sanitizeHtmlKeepsInlineSvg() {
        String rawHtml = "<p>Chart:</p><svg viewBox=\"0 0 20 10\" width=\"20\" height=\"10\">"
                + "<rect x=\"0\" y=\"0\" width=\"5\" height=\"5\" fill=\"#eee\"/>"
                + "<text x=\"1\" y=\"9\" font-size=\"4\">hi</text></svg>";
        String sanitized = Utils.sanitizeHtml(rawHtml);
        for (String kept : new String[] {"<p>Chart:</p>", "<svg", "viewBox=\"0 0 20 10\"", "<rect",
                "fill=\"#eee\"", "</rect><text", "font-size=\"4\"", "hi"}) {
            assertTrue(sanitized.contains(kept), "expected to keep: " + kept + " in: " + sanitized);
        }
    }

    @Test
    void sanitizeHtmlRemovesScriptingFromInlineSvg() {
        String rawHtml = "<div><svg width=\"10\" height=\"10\">"
                + "<script>alert('XSS')</script>"
                + "<rect width=\"10\" height=\"10\" onclick=\"alert('XSS')\" style=\"fill:red\"></rect>"
                + "<foreignObject><body onload=\"alert('XSS')\">x</body></foreignObject>"
                + "<use href=\"https://evil.example/x.svg#a\"></use>"
                + "</svg></div>";
        String sanitized = Utils.sanitizeHtml(rawHtml);
        for (String dropped : new String[] {"<script", "alert", "onclick", "onload", "style", "<foreignObject",
                "<use", "evil.example"}) {
            assertFalse(sanitized.contains(dropped), "expected to drop: " + dropped + " but got: " + sanitized);
        }
        assertTrue(sanitized.contains("<rect width=\"10\" height=\"10\""));
    }

    @Test
    void sanitizeHtmlLeavesHtmlSelfClosedElementsAlone() {
        // Only SVG element names are expanded to explicit end tags; HTML void
        // elements (and element names that merely start with an SVG one) are not.
        String sanitized = Utils.sanitizeHtml("<p>a<br/>b</p><img src=\"https://example.org/x.png\"/>");
        assertFalse(sanitized.contains("</br>"), "unexpected: " + sanitized);
        assertEquals("<p>a<br />b</p><img src=\"https://example.org/x.png\" />", sanitized);
    }

    @Test
    void toLabelTextDropsSvgAndTags() {
        // The label of an HTML value with an inline figure, as published from a
        // template whose nanopub label pattern includes that placeholder.
        String value = "<div>\nImage Test:\n<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 8 8\" width=\"2cm\">\n"
                + "<path d=\"M5,8H8L3,0H0M8,4.8V0H5M0,3.2V8H3\"/>\n</svg>\n</div>";
        assertEquals("Image Test:", Utils.toLabelText(value));
    }

    @Test
    void toLabelTextDropsSvgFromNonHtmlValue() {
        // The value doesn't start with a tag, so it isn't HTML by our rule, but a
        // figure is never label text either.
        assertEquals("Image Test:", Utils.toLabelText("Image Test: <svg viewBox=\"0 0 8 8\"><rect/></svg>"));
    }

    @Test
    void toLabelTextLeavesPlainTextAlone() {
        assertEquals("a < b and c > d", Utils.toLabelText("  a < b and c > d "));
    }

    @Test
    void htmlToPlainTextUnescapesEntities() {
        assertEquals("a < b & c d", Utils.htmlToPlainText("<p>a &lt; b &amp; c</p> <b>d</b>"));
        assertEquals("\"quoted\" and 'single' and é", Utils.htmlToPlainText("&#34;quoted&#34; and &#39;single&#39; and &#xe9;"));
    }

    @Test
    void looksLikeHtmlRecognizesInlineSvg() {
        assertTrue(Utils.looksLikeHtml("<svg viewBox=\"0 0 10 10\"><rect/></svg>"));
        assertFalse(Utils.looksLikeHtml("svg is a format"));
    }

    @Test
    void sanitizeSvgKeepsStaticSvgSubset() {
        String rawSvg = "<svg viewBox=\"0 0 504 900\" width=\"504\" height=\"900\" font-family=\"sans-serif\">"
                + "<rect x=\"20\" y=\"8\" width=\"464\" height=\"34\" rx=\"6\" fill=\"#dbeafe\" stroke=\"#93c5fd\"></rect>"
                + "<g transform=\"translate(20,56)\">"
                + "<line x1=\"0\" y1=\"28\" x2=\"222\" y2=\"28\" stroke=\"#cbd5e1\"></line>"
                + "<path d=\"M 0 0 L 10 10\" stroke-width=\"2\"></path>"
                + "<text x=\"10\" y=\"19\" font-size=\"11\" text-anchor=\"middle\">"
                + "<a href=\"https://w3id.org/fair/fip/terms/Registry\"><tspan x=\"10\" dy=\"15\">Registry</tspan>"
                + "<title>Registry (full label)</title></a>"
                + "</text></g></svg>";
        String sanitized = Utils.sanitizeSvg(rawSvg);
        for (String kept : new String[]{"<svg", "viewBox=\"0 0 504 900\"", "<rect", "<g", "transform=", "<line",
            "<path", "d=\"M 0 0 L 10 10\"", "<text", "text-anchor=", "<tspan", "dy=\"15\"",
            "href=\"https://w3id.org/fair/fip/terms/Registry\"", "Registry",
            "<title>Registry (full label)</title>"}) {
            assertTrue(sanitized.contains(kept), "expected to keep: " + kept + " in: " + sanitized);
        }
    }

    @Test
    void sanitizeSvgExpandsSelfClosedElements() {
        // The HTML-parsing sanitizer ignores XML self-closing on non-void elements;
        // without normalization the <text> sibling would be swallowed into <rect>
        // (and so not render, since SVG shapes don't render children).
        String rawSvg = "<svg><rect width=\"5\" fill=\"#eee\"/><text>hi</text></svg>";
        String sanitized = Utils.sanitizeSvg(rawSvg);
        assertTrue(sanitized.contains("</rect><text>hi</text>"), "unexpected: " + sanitized);
    }

    @Test
    void sanitizeSvgRemovesScriptingAndStyling() {
        String rawSvg = "<svg width=\"10\" height=\"10\">"
                + "<script>alert('XSS')</script>"
                + "<rect width=\"10\" height=\"10\" onclick=\"alert('XSS')\" style=\"fill:red\"></rect>"
                + "<foreignObject><body onload=\"alert('XSS')\">x</body></foreignObject>"
                + "<use href=\"https://evil.example/x.svg#a\"></use>"
                + "<image href=\"https://evil.example/x.svg\"></image>"
                + "<style>rect { fill: red; }</style>"
                + "</svg>";
        String sanitized = Utils.sanitizeSvg(rawSvg);
        for (String dropped : new String[]{"<script", "alert", "onclick", "onload", "style", "<foreignObject",
            "<use", "<image", "evil.example"}) {
            assertFalse(sanitized.contains(dropped), "expected to drop: " + dropped + " but got: " + sanitized);
        }
        assertTrue(sanitized.contains("<rect width=\"10\" height=\"10\""));
    }

    @Test
    void sanitizeSvgRemovesUnsafeLinkProtocols() {
        String rawSvg = "<svg><text><a href=\"javascript:alert('XSS')\"><tspan>click</tspan></a></text></svg>";
        String sanitized = Utils.sanitizeSvg(rawSvg);
        assertFalse(sanitized.contains("javascript"), "unexpected: " + sanitized);
        assertTrue(sanitized.contains("click"));
    }

    @Test
    void isNanopubOfClass() throws MalformedNanopubException, NanopubAlreadyFinalizedException {
        Nanopub nanopub = TestUtils.createNanopub();
        IRI classIri = Values.iri("http://knowledgepixels.com/nanopubIri#any");
        boolean isNanopubOfClass = Utils.isNanopubOfClass(nanopub, classIri);
        assertTrue(isNanopubOfClass);
    }

    @Test
    void getTypesExcludesSpecificFairTerms() {
        Nanopub nanopub = mock(Nanopub.class);
        MockedStatic<NanopubUtils> mockStatic = mockStatic(NanopubUtils.class);
        IRI excludedType1 = FIP.AVAILABLE_FAIR_ENABLING_RESOURCE;
        IRI excludedType2 = FIP.FAIR_ENABLING_RESOURCE_TO_BE_DEVELOPED;
        IRI includedType = Values.iri("http://knowledgepixels.com/nanopubIri#ValidType");
        mockStatic.when(() -> NanopubUtils.getTypes(nanopub)).thenReturn(Set.of(excludedType1, excludedType2, includedType));

        List<IRI> result = Utils.getTypes(nanopub);

        assertEquals(1, result.size());
        assertTrue(result.contains(includedType));
        mockStatic.close();
    }

    @Test
    void getTypesExcludesProtectedNanopubType() {
        // npx:ProtectedNanopub is shown as its own flag in NanopubItem, not as a type tag.
        Nanopub nanopub = mock(Nanopub.class);
        MockedStatic<NanopubUtils> mockStatic = mockStatic(NanopubUtils.class);
        IRI includedType = Values.iri("http://knowledgepixels.com/nanopubIri#ValidType");
        mockStatic.when(() -> NanopubUtils.getTypes(nanopub)).thenReturn(Set.of(NPX.PROTECTED_NANOPUB, includedType));

        List<IRI> result = Utils.getTypes(nanopub);

        assertEquals(List.of(includedType), result);
        mockStatic.close();
    }

    @Test
    void getTypesReturnsEmptyListForNoTypes() {
        Nanopub nanopub = mock(Nanopub.class);
        MockedStatic<NanopubUtils> mockStatic = mockStatic(NanopubUtils.class);

        mockStatic.when(() -> NanopubUtils.getTypes(nanopub)).thenReturn(Set.of());
        List<IRI> result = Utils.getTypes(nanopub);
        assertTrue(result.isEmpty());
        mockStatic.close();
    }

    @Test
    void getTypesHandlesNullNanopub() {
        assertThrows(NullPointerException.class, () -> Utils.getTypes(null));
    }

    @Test
    void getUriLabelReturnsEmptyStringForNullUri() {
        String result = Utils.getUriLabel(null);
        assertEquals("", result);
    }

    @Test
    void getUriLabelTruncatesLongUriWithTrustyUriPattern() {
        String url = BASE_URI + "RA12345678abcdefghij1234567890123456789012345678901234567890";
        String expected = BASE_URI + "RA12345678...123456789012345678901234567890";
        String result = Utils.getUriLabel(url);
        assertEquals(expected, result);
    }

    @Test
    void getUriLabelWithTrustyUriPattern() {
        String url = BASE_URI + "RAAnO3U0Lc56gbYHz5MZD440460c88Qfiz8cTfP58nvvs/extra";
        String result = Utils.getUriLabel(url);
        String expected = BASE_URI + "RAAnO3U0Lc.../extra";
        assertEquals(expected, result);
    }

    @Test
    void getUriLabelWithShortTrustyUriPattern() {
        String url = BASE_URI + "RAAnO3U0Lc";
        String result = Utils.getUriLabel(url);
        String expected = BASE_URI + "RAAnO3U0Lc";
        assertEquals(expected, result);
    }

    @Test
    void getUriLabelTruncatesLongUriWithoutTrustyUriPattern() {
        String uri = BASE_URI + "verylonguriwithmorethan70charactersandadditionaldata";
        String expected = BASE_URI + "verylongur...n70charactersandadditionaldata";
        String result = Utils.getUriLabel(uri);
        assertEquals(expected, result);
    }

    /**
     * A dropdown entry names its value below its label, shortened the way a URI shown as a link
     * is, so that the artifact code of a trusty URI does not fill a line on its own.
     */
    @Test
    void getUriSuffixShortensTheArtifactCode() {
        assertEquals(" (" + BASE_URI + "RAAnO3U0Lc.../extra)",
                Utils.getUriSuffix(BASE_URI + "RAAnO3U0Lc56gbYHz5MZD440460c88Qfiz8cTfP58nvvs/extra"));
        assertEquals(" (https://orcid.org/0000-0000-0000-0001)", Utils.getUriSuffix("https://orcid.org/0000-0000-0000-0001"));
        assertEquals("", Utils.getUriSuffix(null));
        assertEquals("", Utils.getUriSuffix(""));
    }

    @Test
    void getUriLabelReturnsUriAsIsForShortUri() {
        String uri = BASE_URI + "short";
        String result = Utils.getUriLabel(uri);
        assertEquals(uri, result);
    }

    @Test
    void getUriLabelHandlesUriWithTrustyUriPatternButShortLength() {
        String uri = BASE_URI + "RA12345678abcdefghij123456789012345678901234567890";
        String result = Utils.getUriLabel(uri);
        assertEquals(uri, result);
    }

    @Test
    void getTypeLabelReturnsShortLabelForKnownFairEnablingResource() {
        String result = Utils.getTypeLabel(FIP.FAIR_ENABLING_RESOURCE);
        assertEquals("FER", result);
    }

    @Test
    void getTypeLabelReturnsShortLabelForKnownFairSupportingResource() {
        String result = Utils.getTypeLabel(FIP.FAIR_SUPPORTING_RESOURCE);
        assertEquals("FSR", result);
    }

    @Test
    void getTypeLabelReturnsShortLabelForKnownFairImplementationProfile() {
        String result = Utils.getTypeLabel(FIP.FAIR_IMPLEMENTATION_PROFILE);
        assertEquals("FIP", result);
    }

    @Test
    void getTypeLabelReturnsShortLabelForDeclaredBy() {
        String result = Utils.getTypeLabel(NPX.DECLARED_BY);
        assertEquals("user intro", result);
    }

    @Test
    void getTypeLabelTruncatesLongTypeName() {
        IRI typeIri = Values.iri("http://w3id.org/veryLongTypeNameThatExceedsTwentyFiveCharacters");
        String result = Utils.getTypeLabel(typeIri);
        assertEquals("veryLongTypeNameThat...", result);
    }

    @Test
    void getTypeLabelRemovesNanopubSuffixFromTypeName() {
        IRI typeIri = Values.iri("http://w3id.org/ExampleNanopub");
        String result = Utils.getTypeLabel(typeIri);
        assertEquals("Example", result);
    }

    @Test
    void getTypeLabelReturnsLastSegmentOfUri() {
        IRI typeIri = Values.iri("http://w3id.org/SomeType");
        String result = Utils.getTypeLabel(typeIri);
        assertEquals("SomeType", result);
    }

    @Test
    void getPageParametersAsStringEncodesSingleParameter() {
        PageParameters params = new PageParameters();
        params.add("key", "value");
        String result = Utils.getPageParametersAsString(params);
        assertEquals("key=value", result);
    }

    @Test
    void getPageParametersAsStringEncodesMultipleParameters() {
        PageParameters params = new PageParameters();
        params.add("key1", "value1");
        params.add("key2", "value2");
        String result = Utils.getPageParametersAsString(params);
        assertEquals("key1=value1&key2=value2", result);
    }

    @Test
    void getPageParametersAsStringHandlesEmptyParameters() {
        PageParameters params = new PageParameters();
        String result = Utils.getPageParametersAsString(params);
        assertEquals("", result);
    }

    @Test
    void getPageParametersAsStringEncodesSpecialCharacters() {
        PageParameters params = new PageParameters();
        params.add("key", "value with spaces & special=chars");
        String result = Utils.getPageParametersAsString(params);
        assertEquals("key=value+with+spaces+%26+special%3Dchars", result);
    }

    @Test
    void usesPredicateInAssertionReturnsTrueWhenPredicateExists() {
        Nanopub nanopub = mock(Nanopub.class);
        IRI predicateIri = Values.iri("http://knowledgepixels.com/resource#anyPredicate");
        Statement statement = mock(Statement.class);

        when(statement.getPredicate()).thenReturn(predicateIri);
        when(nanopub.getAssertion()).thenReturn(Set.of(statement));

        boolean result = Utils.usesPredicateInAssertion(nanopub, predicateIri);

        assertTrue(result);
    }

    @Test
    void usesPredicateInAssertionReturnsFalseWhenPredicateDoesNotExist() {
        Nanopub nanopub = mock(Nanopub.class);
        IRI predicateIri = Values.iri("http://knowledgepixels.com/resource#anyPredicate");
        IRI otherPredicateIri = Values.iri("http://knowledgepixels.com/resource#anotherPredicate");
        Statement statement = mock(Statement.class);

        when(statement.getPredicate()).thenReturn(otherPredicateIri);
        when(nanopub.getAssertion()).thenReturn(Set.of(statement));

        boolean result = Utils.usesPredicateInAssertion(nanopub, predicateIri);

        assertFalse(result);
    }

    @Test
    void createSha256HexHashReturnsCorrectHashForValidString() {
        String input = "testString";
        String expectedHash = "4acf0b39d9c4766709a3689f553ac01ab550545ffa4544dfc0b2cea82fba02a3";
        String result = Utils.createSha256HexHash(input);
        assertEquals(expectedHash, result);
    }

    @Test
    void getFoafNameMapReturnsCorrectMappingForValidStatements() {
        Nanopub nanopub = mock(Nanopub.class);
        Statement statement1 = mock(Statement.class);
        Statement statement2 = mock(Statement.class);
        IRI subject1 = Values.iri("http://knowledgepixels.com/subject1");
        IRI subject2 = Values.iri("http://knowledgepixels.com/subject2");
        Literal name1 = literal("Name1");
        Literal name2 = literal("Name2");

        when(statement1.getPredicate()).thenReturn(FOAF.NAME);
        when(statement1.getSubject()).thenReturn(subject1);
        when(statement1.getObject()).thenReturn(name1);
        when(statement2.getPredicate()).thenReturn(FOAF.NAME);
        when(statement2.getSubject()).thenReturn(subject2);
        when(statement2.getObject()).thenReturn(name2);
        when(nanopub.getPubinfo()).thenReturn(Set.of(statement1, statement2));

        Map<String, String> result = Utils.getFoafNameMap(nanopub);

        assertEquals(2, result.size());
        assertEquals("Name1", result.get(subject1.stringValue()));
        assertEquals("Name2", result.get(subject2.stringValue()));
    }

    @Test
    void getFoafNameMapReturnsEmptyMapForNoMatchingStatements() {
        Nanopub nanopub = mock(Nanopub.class);
        Statement statement = mock(Statement.class);

        when(statement.getPredicate()).thenReturn(iri("http://knowledgepixels.com/otherPredicate"));
        when(nanopub.getPubinfo()).thenReturn(Set.of(statement));

        Map<String, String> result = Utils.getFoafNameMap(nanopub);

        assertTrue(result.isEmpty());
    }

    @Test
    void getFoafNameMapIgnoresNonLiteralObjects() {
        Nanopub nanopub = mock(Nanopub.class);
        Statement statement = mock(Statement.class);
        IRI subject = Values.iri("http://knowledgepixels.com/subject");
        IRI nonLiteralObject = Values.iri("http://knowledgepixels.com/nonLiteralObject");

        when(statement.getPredicate()).thenReturn(FOAF.NAME);
        when(statement.getSubject()).thenReturn(subject);
        when(statement.getObject()).thenReturn(nonLiteralObject);
        when(nanopub.getPubinfo()).thenReturn(Set.of(statement));

        Map<String, String> result = Utils.getFoafNameMap(nanopub);

        assertTrue(result.isEmpty());
    }

    @Test
    void urlEncodeHandlesNullInput() {
        String result = Utils.urlEncode(null);
        assertEquals("", result);
    }

    @Test
    void urlEncodeEncodesSpecialCharacters() {
        String input = "value with spaces & special=chars";
        String result = Utils.urlEncode(input);
        assertEquals("value+with+spaces+%26+special%3Dchars", result);
    }

    @Test
    void urlEncodeEncodesEmptyString() {
        String result = Utils.urlEncode("");
        assertEquals("", result);
    }

    @Test
    void urlDecodeHandlesNullInput() {
        String result = Utils.urlDecode(null);
        assertEquals("", result);
    }

    @Test
    void urlDecodeDecodesEncodedString() {
        String input = "value%20with%20spaces%20%26%20special%3Dchars";
        String result = Utils.urlDecode(input);
        assertEquals("value with spaces & special=chars", result);
    }

    @Test
    void urlDecodeHandlesEmptyString() {
        String result = Utils.urlDecode("");
        assertEquals("", result);
    }

    @Test
    void getUrlWithParametersReturnsUrlWithSingleParameter() {
        PageParameters params = new PageParameters();
        params.add("key", "value");
        String result = Utils.getUrlWithParameters("https://knowledgepixels.com", params);
        assertEquals("https://knowledgepixels.com?key=value", result);
    }

    @Test
    void getUrlWithParametersReturnsUrlWithMultipleParameters() {
        PageParameters params = new PageParameters();
        params.add("key1", "value1");
        params.add("key2", "value2");
        String result = Utils.getUrlWithParameters("https://knowledgepixels.com", params);
        assertEquals("https://knowledgepixels.com?key1=value1&key2=value2", result);
    }

    @Test
    void getUrlWithParametersHandlesEmptyParameters() {
        PageParameters params = new PageParameters();
        String result = Utils.getUrlWithParameters("https://knowledgepixels.com", params);
        assertEquals("https://knowledgepixels.com", result);
    }

    @Test
    void getUrlWithParametersEncodesSpecialCharacters() {
        PageParameters params = new PageParameters();
        params.add("key", "value with spaces & special=chars");
        String result = Utils.getUrlWithParameters("https://knowledgepixels.com", params);
        assertEquals("https://knowledgepixels.com?key=value+with+spaces+%26+special%3Dchars", result);
    }

    @Test
    void getUrlWithParametersHandlesInvalidBaseUrl() {
        PageParameters params = new PageParameters();
        params.add("key", "value");
        String result = Utils.getUrlWithParameters("https://knowledgepixels.com?key=value+ space", params);
        assertEquals("/", result);
    }

    @Test
    void getShortPubkeyNameReturnsShortenedKeyForValidInput() {
        String pubkey = "A1234567890123456789012345678901234567890B12345";
        String result = Utils.getShortPubkeyName(pubkey);
        assertEquals("A..0B123..", result);
    }

    @Test
    void getShortPubkeyNameHandlesEmptyString() {
        String pubkey = "";
        String result = Utils.getShortPubkeyName(pubkey);
        assertEquals("", result);
    }

    @Test
    void getIntroducedIriIds() throws MalformedNanopubException, NanopubAlreadyFinalizedException {
        NanopubCreator npCreator = TestUtils.getNanopubCreator();
        npCreator.addAssertionStatement(TestUtils.anyIri, TestUtils.anyIri, TestUtils.anyIri);
        npCreator.addProvenanceStatement(npCreator.getAssertionUri(), TestUtils.anyIri, TestUtils.anyIri);
        npCreator.addPubinfoStatement(NPX.INTRODUCES, TestUtils.anyIri);

        IRI randomIri1 = TestUtils.randomIri();
        npCreator.addPubinfoStatement(NPX.INTRODUCES, randomIri1);

        npCreator.addPubinfoStatement(TestUtils.randomIri(), TestUtils.randomIri());
        npCreator.addPubinfoStatement(NPX.INTRODUCES, literal("not an IRI"));
        npCreator.addPubinfoStatement(TestUtils.randomIri(), NPX.INTRODUCES, TestUtils.randomIri());

        Nanopub nanopub = npCreator.finalizeNanopub();

        Set<String> expectedIntroducedIriIds = Set.of(
                TestUtils.anyIri.stringValue(),
                randomIri1.stringValue()
        );

        Set<String> actualIriIds = NanopubUtils.getIntroducedIriIds(nanopub);
        assertEquals(expectedIntroducedIriIds, actualIriIds);
    }

    @Test
    void getEmbeddedIriIds() throws NanopubAlreadyFinalizedException, MalformedNanopubException {
        NanopubCreator npCreator = TestUtils.getNanopubCreator();
        npCreator.addAssertionStatement(TestUtils.anyIri, TestUtils.anyIri, TestUtils.anyIri);
        npCreator.addProvenanceStatement(npCreator.getAssertionUri(), TestUtils.anyIri, TestUtils.anyIri);
        npCreator.addPubinfoStatement(NPX.EMBEDS, TestUtils.anyIri);

        IRI randomIri1 = TestUtils.randomIri();
        npCreator.addPubinfoStatement(NPX.EMBEDS, randomIri1);

        npCreator.addPubinfoStatement(TestUtils.randomIri(), TestUtils.randomIri());
        npCreator.addPubinfoStatement(NPX.EMBEDS, literal("not an IRI"));
        npCreator.addPubinfoStatement(TestUtils.randomIri(), NPX.EMBEDS, TestUtils.randomIri());

        Nanopub nanopub = npCreator.finalizeNanopub();

        Set<String> expectedEmbeddedIris = Set.of(
                TestUtils.anyIri.stringValue(),
                randomIri1.stringValue()
        );

        Set<String> result = NanopubUtils.getEmbeddedIriIds(nanopub);

        assertEquals(expectedEmbeddedIris, result);
    }

    @Test
    void isValidLiteralSerializationReturnsTrueForPlainLiteral() {
        String literal = "\"plain literal\"";
        assertTrue(Utils.isValidLiteralSerialization(literal));
    }

    @Test
    void isValidLiteralSerializationReturnsTrueForLangTaggedLiteral() {
        String literal = "\"literal with lang tag\"@en";
        assertTrue(Utils.isValidLiteralSerialization(literal));
    }

    @Test
    void isValidLiteralSerializationReturnsTrueForDatatypeLiteral() {
        String literal = "\"literal with datatype\"^^<http://www.w3.org/2001/XMLSchema#string>";
        assertTrue(Utils.isValidLiteralSerialization(literal));
    }

    @Test
    void isValidLiteralSerializationReturnsFalseForInvalidPlainLiteral() {
        String literal = "plain literal without quotes";
        assertFalse(Utils.isValidLiteralSerialization(literal));
    }

    @Test
    void isValidLiteralSerializationReturnsFalseForInvalidLangTaggedLiteral() {
        String literal = "\"literal with invalid lang tag\"@e";
        assertFalse(Utils.isValidLiteralSerialization(literal));
    }

    @Test
    void isValidLiteralSerializationReturnsFalseForEmptyString() {
        String literal = "";
        assertFalse(Utils.isValidLiteralSerialization(literal));
    }

    @Test
    void isValidLiteralSerializationReturnsFalseForNullInput() {
        assertThrows(NullPointerException.class, () -> Utils.isValidLiteralSerialization(null));
    }

    @Test
    void getUnescapedLiteralStringReturnsUnescapedStringForEscapedQuotes() {
        String escapedString = "\\\"escaped\\\"";
        String result = Utils.getUnescapedLiteralString(escapedString);
        assertEquals("\"escaped\"", result);
    }

    @Test
    void getUnescapedLiteralStringReturnsUnescapedStringForEscapedBackslashes() {
        String escapedString = "\\\\escaped\\\\";
        String result = Utils.getUnescapedLiteralString(escapedString);
        assertEquals("\\escaped\\", result);
    }

    @Test
    void getUnescapedLiteralStringHandlesMixedEscapedCharacters() {
        String escapedString = "\\\"mixed\\\\escaped\\\"";
        String result = Utils.getUnescapedLiteralString(escapedString);
        assertEquals("\"mixed\\escaped\"", result);
    }

    @Test
    void getUnescapedLiteralStringReturnsSameStringForNoEscapedCharacters() {
        String escapedString = "noEscapedCharacters";
        String result = Utils.getUnescapedLiteralString(escapedString);
        assertEquals("noEscapedCharacters", result);
    }

    @Test
    void getUnescapedLiteralStringHandlesEmptyString() {
        String escapedString = "";
        String result = Utils.getUnescapedLiteralString(escapedString);
        assertEquals("", result);
    }

    @Test
    void getUnescapedLiteralStringHandlesNullInput() {
        assertThrows(NullPointerException.class, () -> Utils.getUnescapedLiteralString(null));
    }

    @Test
    void getEscapedLiteralStringEscapesQuotesCorrectly() {
        String input = "This is a \"quote\"";
        String result = Utils.getEscapedLiteralString(Utils.getUnescapedLiteralString(input));
        // Quotes must come back escaped, like the backslashes below: an unescaped inner
        // quote ends the serialized literal early, so a value containing one (e.g. SVG
        // markup, issue #634) could not be round-tripped through a value field.
        assertEquals("This is a \\\"quote\\\"", result);
    }

    @Test
    void getEscapedLiteralStringEscapesBackslashesCorrectly() {
        String input = "This is a backslash \\";
        String result = Utils.getEscapedLiteralString(Utils.getUnescapedLiteralString(input));
        assertEquals("This is a backslash \\\\", result);
    }

    @Test
    void getEscapedLiteralStringReturnsSameStringForNoSpecialCharacters() {
        String input = "No special characters";
        String result = Utils.getEscapedLiteralString(input);
        assertEquals("No special characters", result);
    }

    @Test
    void getEscapedLiteralStringHandlesEmptyString() {
        String input = "";
        String result = Utils.getEscapedLiteralString(input);
        assertEquals("", result);
    }

    @Test
    void getEscapedLiteralStringHandlesNullInput() {
        assertThrows(NullPointerException.class, () -> Utils.getEscapedLiteralString(null));
    }

    @Test
    void getParsedLiteralReturnsPlainLiteral() {
        String serializedLiteral = "\"plain literal\"";
        Literal result = Utils.getParsedLiteral(serializedLiteral);
        assertEquals("plain literal", result.stringValue());
        assertFalse(result.getLanguage().isPresent());
        assertEquals(XSD.STRING, result.getDatatype());
    }

    @Test
    void getParsedLiteralReturnsLangTaggedLiteral() {
        String serializedLiteral = "\"literal with lang tag\"@en";
        Literal result = Utils.getParsedLiteral(serializedLiteral);
        assertEquals("literal with lang tag", result.stringValue());
        assertTrue(result.getLanguage().isPresent());
        assertEquals("en", result.getLanguage().get());
    }

    @Test
    void getParsedLiteralReturnsDatatypeLiteral() {
        String serializedLiteral = "\"literal with datatype\"^^<http://www.w3.org/2001/XMLSchema#string>";
        Literal result = Utils.getParsedLiteral(serializedLiteral);
        assertEquals("literal with datatype", result.stringValue());
        assertEquals(Values.iri("http://www.w3.org/2001/XMLSchema#string"), result.getDatatype());
    }

    @Test
    void getParsedLiteralThrowsExceptionForInvalidPlainLiteral() {
        String serializedLiteral = "plain literal without quotes";
        assertThrows(IllegalArgumentException.class, () -> Utils.getParsedLiteral(serializedLiteral));
    }

    @Test
    void getSerializedLiteralReturnsCorrectSerializationForPlainLiteral() {
        Literal literal = Values.literal("plain literal");
        String result = Utils.getSerializedLiteral(literal);
        assertEquals("\"plain literal\"", result);
    }

    @Test
    void getSerializedLiteralReturnsCorrectSerializationForLangTaggedLiteral() {
        Literal literal = Values.literal("literal with lang tag", "en");
        String result = Utils.getSerializedLiteral(literal);
        assertEquals("\"literal with lang tag\"@en", result);
    }

    @Test
    void getSerializedLiteralReturnsCorrectSerializationForDatatypeLiteral() {
        Literal literal = Values.literal("literal with datatype", XSD.STRING);
        String result = Utils.getSerializedLiteral(literal);
        assertEquals("\"literal with datatype\"", result);
    }

    @Test
    void getSerializedLiteralReturnsCorrectSerializationForCustomDatatypeLiteral() {
        IRI customDatatype = Values.iri("http://example.org/customDatatype");
        Literal literal = Values.literal("custom datatype literal", customDatatype);
        String result = Utils.getSerializedLiteral(literal);
        assertEquals("\"custom datatype literal\"^^<http://example.org/customDatatype>", result);
    }

    @Test
    void getSerializedLiteralHandlesEmptyLiteralString() {
        Literal literal = Values.literal("");
        String result = Utils.getSerializedLiteral(literal);
        assertEquals("\"\"", result);
    }

    @Test
    void getUriLinkWithLocalIri() {
        WicketTester tester = new WicketTester();
        String markupId = "uri";
        String uri = LocalUri.of("label").stringValue();
        ExternalLink el = Utils.getUriLink(markupId, uri);
        assertEquals(markupId, el.getId());
        assertEquals("", el.getDefaultModel().getObject());
        assertEquals(Utils.getUriLabel(uri), el.getBody().getObject());
    }

    @Test
    void getUriLinkWithoutLocalIri() {
        WicketTester tester = new WicketTester();
        String markupId = "uri";
        String uri = NANOPUB_IRI;
        ExternalLink el = Utils.getUriLink(markupId, uri);
        assertEquals(markupId, el.getId());
        assertEquals(uri, el.getDefaultModel().getObject());
        assertEquals(Utils.getUriLabel(uri), el.getBody().getObject());
    }

    @Test
    void isLocalURIHandlesLocalUriPrefix() {
        String localUri = LocalUri.PREFIX + "example";
        assertTrue(Utils.isLocalURI(localUri));
    }

    @Test
    void isLocalURIHandlesNonLocalUri() {
        String nonLocalUri = "http://example.com";
        assertFalse(Utils.isLocalURI(nonLocalUri));
    }

    @Test
    void isLocalURIHandlesEmptyString() {
        String emptyUri = "";
        assertFalse(Utils.isLocalURI(emptyUri));
    }

    @Test
    void isLocalURIHandlesBlankString() {
        String blankUri = "   ";
        assertFalse(Utils.isLocalURI(blankUri));
    }

    @Test
    void isLocalURIHandlesValidLocalIRI() {
        IRI localIri = Values.iri(LocalUri.PREFIX + "example");
        assertTrue(Utils.isLocalURI(localIri));
    }

    @Test
    void isLocalURIHandlesNonLocalIRI() {
        IRI nonLocalIri = Values.iri("http://example.com");
        assertFalse(Utils.isLocalURI(nonLocalIri));
    }

    @Test
    void isLocalURIHandlesNullIRI() {
        assertFalse(Utils.isLocalURI((IRI) null));
    }

    @Test
    void unescapeMultiValueReturnsPlainStringUnchanged() {
        assertEquals("hello world", Utils.unescapeMultiValue("hello world"));
    }

    @Test
    void unescapeMultiValueHandlesEmptyString() {
        assertEquals("", Utils.unescapeMultiValue(""));
    }

    @Test
    void unescapeMultiValueUnescapesNewline() {
        assertEquals("line1\nline2", Utils.unescapeMultiValue("line1\\nline2"));
    }

    @Test
    void unescapeMultiValueUnescapesBackslash() {
        assertEquals("back\\slash", Utils.unescapeMultiValue("back\\\\slash"));
    }

    @Test
    void unescapeMultiValueUnescapesBackslashFollowedByN() {
        // \\n in input = escaped backslash + literal n → \n (backslash + n, not a newline)
        assertEquals("\\n", Utils.unescapeMultiValue("\\\\n"));
    }

    @Test
    void unescapeMultiValueHandlesMultipleEscapes() {
        assertEquals("a\nb\\c", Utils.unescapeMultiValue("a\\nb\\\\c"));
    }

    @Test
    void unescapeMultiValueHandlesTrailingBackslash() {
        // Lone trailing backslash with no following character is preserved as-is
        assertEquals("trailing\\", Utils.unescapeMultiValue("trailing\\"));
    }

    @Test
    void isDateLiteral_basicExamples() {
        assertTrue(Utils.isDateLiteral("2026-01-30"));
        assertTrue(Utils.isDateLiteral("2026-01-30Z"));
        assertTrue(Utils.isDateLiteral("2026-01-30+02:00"));
        assertFalse(Utils.isDateLiteral("2026-01-30T12:00:00"));
    }

    @Test
    void isDateTimeLiteral_basicExamples() {
        assertFalse(Utils.isDateTimeLiteral("2026-01-30"));
        assertTrue(Utils.isDateTimeLiteral("2026-01-30T12:00:00"));
        assertTrue(Utils.isDateTimeLiteral("2026-01-30T12:00:00Z"));
    }

    @Test
    void isDateLiteral_acceptsValidDates() {
        assertTrue(Utils.isDateLiteral("2026-01-30"));
        assertTrue(Utils.isDateLiteral("2024-02-29")); // leap day
        assertTrue(Utils.isDateLiteral("2026-01-30Z"));
        assertTrue(Utils.isDateLiteral("2026-01-30+02:00"));
        assertTrue(Utils.isDateLiteral("2026-01-30-05:00"));
    }

    @Test
    void isDateTimeLiteral_acceptsValidDateTimes() {
        assertTrue(Utils.isDateTimeLiteral("2026-01-30T12:00:00"));
        assertTrue(Utils.isDateTimeLiteral("2026-01-30T12:00:00.123"));
        assertTrue(Utils.isDateTimeLiteral("2026-01-30T12:00:00Z"));
        assertTrue(Utils.isDateTimeLiteral("2026-01-30T12:00:00.123Z"));
        assertTrue(Utils.isDateTimeLiteral("2026-01-30T12:00:00+02:00"));
        assertTrue(Utils.isDateTimeLiteral("2026-01-30T12:00:00-05:00"));
    }

    @Test
    void isDateLiteralHandlesNullAndBlank() {
        assertFalse(Utils.isDateLiteral(null));
        assertFalse(Utils.isDateLiteral(""));
        assertFalse(Utils.isDateLiteral("   "));
    }

    @Test
    void isDateLiteralRejectsInvalidCalendarDates() {
        assertFalse(Utils.isDateLiteral("2026-02-30"));
        assertFalse(Utils.isDateLiteral("2026-13-01"));
        assertFalse(Utils.isDateLiteral("2026-00-10"));
    }

    @Test
    void isDateLiteralAcceptsLeapDayAndRejectsNonLeapDay() {
        assertTrue(Utils.isDateLiteral("2024-02-29"));
        assertFalse(Utils.isDateLiteral("2025-02-29"));
    }

    @Test
    void isDateLiteralRejectsWrongShapes() {
        assertFalse(Utils.isDateLiteral("2026-1-30"));     // month not zero-padded
        assertFalse(Utils.isDateLiteral("26-01-30"));      // year too short
        assertFalse(Utils.isDateLiteral("2026/01/30"));    // wrong separator
        assertFalse(Utils.isDateLiteral("2026-01-30T00:00:00")); // datetime, not date
    }

    @Test
    void isDateTimeLiteralHandlesNullAndBlank() {
        assertFalse(Utils.isDateTimeLiteral(null));
        assertFalse(Utils.isDateTimeLiteral(""));
        assertFalse(Utils.isDateTimeLiteral("   "));
    }

    @Test
    void isDateTimeLiteralRejectsDateOnlyValues() {
        assertFalse(Utils.isDateTimeLiteral("2026-01-30"));
        assertFalse(Utils.isDateTimeLiteral("2026-01-30Z"));
        assertFalse(Utils.isDateTimeLiteral("2026-01-30+02:00"));
    }

    @Test
    void isDateTimeLiteralAcceptsFractionalSecondsAndOffsets() {
        assertTrue(Utils.isDateTimeLiteral("2026-01-30T12:00:00.123"));
        assertTrue(Utils.isDateTimeLiteral("2026-01-30T12:00:00.123Z"));
        assertTrue(Utils.isDateTimeLiteral("2026-01-30T12:00:00+02:00"));
        assertTrue(Utils.isDateTimeLiteral("2026-01-30T12:00:00-05:30"));
    }

    @Test
    void isDateTimeLiteralRejectsInvalidDateTimeValues() {
        assertFalse(Utils.isDateTimeLiteral("2026-02-30T12:00:00")); // invalid date
        assertFalse(Utils.isDateTimeLiteral("2026-01-30T25:00:00")); // invalid hour
        assertFalse(Utils.isDateTimeLiteral("2026-01-30T12:60:00")); // invalid minute
    }

    @Test
    void isDate_acceptsDateAndDateTimeValues() {
        assertTrue(Utils.isDate("2026-01-30"));
        assertTrue(Utils.isDate("2026-01-30Z"));
        assertTrue(Utils.isDate("2026-01-30+02:00"));

        assertTrue(Utils.isDate("2026-01-30T12:00:00"));
        assertTrue(Utils.isDate("2026-01-30T12:00:00.123"));
        assertTrue(Utils.isDate("2026-01-30T12:00:00Z"));
        assertTrue(Utils.isDate("2026-01-30T12:00:00+02:00"));
    }

    @Test
    void isDate_rejectsInvalidValues() {
        assertFalse(Utils.isDate(null));
        assertFalse(Utils.isDate(""));
        assertFalse(Utils.isDate("   "));

        assertFalse(Utils.isDate("2026-02-30")); // invalid date
        assertFalse(Utils.isDate("2026-01-30T25:00:00")); // invalid time
        assertFalse(Utils.isDate("not-a-date"));
    }

    @Test
    void isDate_rejectsNonIsoShapes() {
        assertFalse(Utils.isDate("2026/01/30"));
        assertFalse(Utils.isDate("2026-1-30"));
        assertFalse(Utils.isDate("30-01-2026"));
        assertFalse(Utils.isDate("2026-01-30 12:00:00")); // missing T
    }

    @Test
    void compareValues_ordersNumbersByValue() {
        assertTrue(Utils.compareValues("9", "10") < 0);
        assertTrue(Utils.compareValues("10", "9") > 0);
        assertTrue(Utils.compareValues("2", "10") < 0);
        assertEquals(0, Utils.compareValues("42", "42"));
        assertTrue(Utils.compareValues("007", "8") < 0);
        assertTrue(Utils.compareValues("1.25", "1.5") < 0);
        assertTrue(Utils.compareValues("-3", "2") < 0);
        // Whitespace around a value is not part of it.
        assertEquals(0, Utils.compareValues(" 7 ", "7"));
    }

    @Test
    void compareValues_ordersNumbersInsideText() {
        assertTrue(Utils.compareValues("Session #9", "Session #34") < 0);
        assertTrue(Utils.compareValues("item2", "item10") < 0);
        assertTrue(Utils.compareValues("v1.9.0", "v1.10.0") < 0);
        assertTrue(Utils.compareValues("2026-09-02", "2026-09-10") < 0);
    }

    @Test
    void compareValues_ordersTextIgnoringCase() {
        assertTrue(Utils.compareValues("apple", "Banana") < 0);
        assertTrue(Utils.compareValues("Banana", "apple") > 0);
        assertEquals(0, Utils.compareValues("Apple", "apple"));
        assertTrue(Utils.compareValues("apple", "applesauce") < 0);
        assertTrue(Utils.compareValues("", "a") < 0);
    }

    @Test
    void compareValues_isConsistentInBothDirections() {
        List<String> values = List.of("10", "9", "Session #34", "Session #9", "", "apple", "1.5", "1.25");
        for (String a : values) {
            for (String b : values) {
                assertEquals(Integer.signum(Utils.compareValues(a, b)),
                        -Integer.signum(Utils.compareValues(b, a)),
                        "asymmetric for '" + a + "' / '" + b + "'");
            }
        }
    }

    /**
     * A dropdown that searches as the user types waits the shared, shortened delay (issue #88).
     */
    @Test
    void searchAsYouTypeDropdownWaitsTheSharedDelay() {
        new WicketTester(new WicketApplication());
        Select2Choice<String> choice = new Select2Choice<>("choice", Model.of(""), new StringTextChoiceProvider() {

            @Override
            public void query(String term, int page, Response<String> response) {
            }

        });
        Utils.setSelect2SearchAsYouType(choice);
        assertEquals(Utils.SELECT2_SEARCH_DELAY_MS, choice.getSettings().getAjax().getDelay());
        assertEquals(250, Utils.SELECT2_SEARCH_DELAY_MS);
    }

}
