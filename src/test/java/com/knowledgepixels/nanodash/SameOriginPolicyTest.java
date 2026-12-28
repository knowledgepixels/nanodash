package com.knowledgepixels.nanodash;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Which requests for an action count as coming from this instance.
 */
class SameOriginPolicyTest {

    private static final String WEBSITE = "https://nanodash.example.org";

    // What the container sees behind the proxy, which forwards the public host name.
    private static final String HOST = "nanodash.example.org";

    // What it sees behind a proxy that does not: the name the proxy reaches it by.
    private static final String INTERNAL_HOST = "nanodash:8080";

    @Test
    void theBrowsersWordIsTakenWhereItGivesIt() {
        assertTrue(SameOriginPolicy.isAllowed("same-origin", null, null, INTERNAL_HOST, WEBSITE));
        assertTrue(SameOriginPolicy.isAllowed("none", null, null, INTERNAL_HOST, WEBSITE));
        assertFalse(SameOriginPolicy.isAllowed("cross-site", null, null, HOST, WEBSITE));
        assertFalse(SameOriginPolicy.isAllowed("same-site", null, null, HOST, WEBSITE));
        // It also outweighs the other headers, which say the same or less.
        assertFalse(SameOriginPolicy.isAllowed("cross-site", WEBSITE, WEBSITE + "/publish", HOST, WEBSITE));
        assertTrue(SameOriginPolicy.isAllowed("same-origin", null, null, null, null));
    }

    @Test
    void theOriginIsComparedWithTheConfiguredAddress() {
        // Behind the proxy the container is asked over plain HTTP under another name and port.
        assertTrue(SameOriginPolicy.isAllowed(null, WEBSITE, null, INTERNAL_HOST, WEBSITE));
        assertTrue(SameOriginPolicy.isAllowed(null, "https://nanodash.example.org:443", null, INTERNAL_HOST, WEBSITE + "/"));
        assertFalse(SameOriginPolicy.isAllowed(null, "https://evil.example", null, INTERNAL_HOST, WEBSITE));
        assertFalse(SameOriginPolicy.isAllowed(null, "https://nanodash.example.org.evil.example", null, INTERNAL_HOST, WEBSITE));
        assertFalse(SameOriginPolicy.isAllowed(null, "https://logs.nanodash.example.org", null, INTERNAL_HOST, WEBSITE));
        assertFalse(SameOriginPolicy.isAllowed(null, "http://nanodash.example.org", null, INTERNAL_HOST, WEBSITE));
        // Sandboxed content sends "null".
        assertFalse(SameOriginPolicy.isAllowed(null, "null", null, HOST, WEBSITE));
    }

    @Test
    void theOriginIsComparedWithTheHostTheRequestWasSentTo() {
        // An instance run locally, without a configured address or under another name than it.
        assertTrue(SameOriginPolicy.isAllowed(null, "http://localhost:37373", null, "localhost:37373", null));
        assertTrue(SameOriginPolicy.isAllowed(null, "http://192.168.1.5:37373", null, "192.168.1.5:37373", WEBSITE));
        assertTrue(SameOriginPolicy.isAllowed(null, "https://nanodash.example.org", null, "nanodash.example.org:443", null));
        assertFalse(SameOriginPolicy.isAllowed(null, "http://localhost:8000", null, "localhost:37373", null));
        assertFalse(SameOriginPolicy.isAllowed(null, "https://evil.example", null, "localhost:37373", null));
        assertFalse(SameOriginPolicy.isAllowed(null, "https://evil.example", null, null, null));
    }

    @Test
    void theRefererStandsInForAMissingOrigin() {
        assertTrue(SameOriginPolicy.isAllowed(null, null, WEBSITE + "/publish?template=x", INTERNAL_HOST, WEBSITE));
        assertFalse(SameOriginPolicy.isAllowed(null, null, "https://evil.example/page", INTERNAL_HOST, WEBSITE));
        assertFalse(SameOriginPolicy.isAllowed(null, "", "https://evil.example/page", INTERNAL_HOST, WEBSITE));
    }

    @Test
    void aRequestThatSaysNothingIsLetThrough() {
        // No browser in use lets a page of another site arrange this; other clients do it.
        assertTrue(SameOriginPolicy.isAllowed(null, null, null, HOST, WEBSITE));
        assertTrue(SameOriginPolicy.isAllowed("", "", "", HOST, WEBSITE));
    }

    @Test
    void originsAreNormalized() {
        assertEquals("https://nanodash.example.org", SameOriginPolicy.originOf("HTTPS://Nanodash.Example.org:443/publish?x=y"));
        assertEquals("http://localhost:37373", SameOriginPolicy.originOf("http://localhost:37373/"));
        assertEquals("http://example.org", SameOriginPolicy.originOf("http://example.org:80"));
        assertNull(SameOriginPolicy.originOf("null"));
        assertNull(SameOriginPolicy.originOf("/publish"));
        assertNull(SameOriginPolicy.originOf("not a url"));
    }

}
