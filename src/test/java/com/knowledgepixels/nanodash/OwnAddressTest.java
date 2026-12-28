package com.knowledgepixels.nanodash;

import com.knowledgepixels.nanodash.domain.ProfilePicture;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What counts as an address of this instance, for an instance that is configured with the
 * address it is reached at, as a public one is.
 */
class OwnAddressTest {

    @TempDir
    Path configDir;

    @BeforeEach
    void setUp() throws Exception {
        Path prefFile = configDir.resolve("nanodash-preferences.yml");
        Files.writeString(prefFile, "websiteUrl: https://nanodash.example.org\n");
        NanodashPreferences.setSettingFile(prefFile.toFile());
    }

    @AfterEach
    void tearDown() {
        NanodashPreferences.setSettingFile(null);
    }

    /**
     * An image in content from a nanopublication is requested by the browser of whoever is
     * shown it, with their session if it is an address here.
     */
    @Test
    void imagesAtThisInstanceAreNotExternal() {
        for (String url : List.of("https://nanodash.example.org/publish?1-1.-form-form", "http://nanodash.example.org/x.png",
                "https://NANODASH.example.org./x.png", "https://nanodash.example.org:8443/x.png", "https://user@nanodash.example.org/x.png",
                "/publish", "//nanodash.example.org/x.png", "x.png")) {
            assertFalse(Utils.isExternalImageUrl(url), url);
            assertEquals("", Utils.sanitizeHtml("<img src=\"" + url + "\">"), url);
        }
        for (String url : List.of("https://example.org/x.png", "https://nanodash.example.org.evil.example/x.png",
                "https://other.example.org/x.png", "http://192.0.2.7:37373/x.png")) {
            assertTrue(Utils.isExternalImageUrl(url), url);
            assertEquals("<img src=\"" + url + "\" />", Utils.sanitizeHtml("<img src=\"" + url + "\">"), url);
        }
    }

    @Test
    void aProfilePictureIsNotAnAddressOfThisInstance() {
        assertNull(ProfilePicture.of("https://nanodash.example.org/publish?1-1.-form-form"));
        assertNotNull(ProfilePicture.of("https://example.org/me.png"));
    }

    /**
     * After publishing, a page goes on to an address given in its own address. Only one of this
     * instance is followed, or a link to a page here could be made to end anywhere.
     */
    @Test
    void onlyAddressesOfThisInstanceAreRedirectedTo() {
        for (String url : List.of("/space?id=x", "https://nanodash.example.org", "https://nanodash.example.org/",
                "https://nanodash.example.org/space?id=x", "https://nanodash.example.org?x=y", "https://nanodash.example.org#top")) {
            assertTrue(Utils.isLocalRedirectUrl(url), url);
        }
        for (String url : List.of("https://nanodash.example.org.evil.example/", "https://nanodash.example.org@evil.example/",
                "https://nanodash.example.orgx/", "http://nanodash.example.org/", "https://evil.example/?https://nanodash.example.org/",
                "//nanodash.example.org/", "http://localhost:37373/")) {
            assertFalse(Utils.isLocalRedirectUrl(url), url);
        }
    }

}
