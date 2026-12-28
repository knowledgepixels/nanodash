package com.knowledgepixels.nanodash;

import com.knowledgepixels.nanodash.domain.User;
import com.knowledgepixels.nanodash.domain.UserData;
import com.knowledgepixels.nanodash.page.OrcidLoginPage;
import org.apache.http.HttpEntity;
import org.apache.http.StatusLine;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

/**
 * The login with ORCID. Nothing here talks to orcid.org: its answer to the request for a token
 * is made up, and the keys of the users are kept in a directory of the test.
 */
class OrcidLoginTest {

    private static final String ORCID_A = "0000-0002-1825-0097";
    private static final String ORCID_B = "0000-0001-5109-3700";

    @TempDir
    Path home;

    private String realHome;
    private WicketTester tester;
    private MockedStatic<User> user;
    private MockedStatic<HttpClientBuilder> http;

    @BeforeEach
    void setUp() throws Exception {
        // The keys of the users of an instance with ORCID login are below the home directory.
        realHome = System.getProperty("user.home");
        System.setProperty("user.home", home.toString());
        assertTrue(new File(home.toFile(), ".nanopub/nanodash-users").mkdirs());
        Path prefFile = home.resolve("nanodash-preferences.yml");
        Files.writeString(prefFile, "orcidLoginMode: true\n"
                + "websiteUrl: https://nanodash.example.org\n"
                + "orcidClientId: APP-TESTCLIENT\n"
                + "orcidClientSecret: not-a-secret\n");
        NanodashPreferences.setSettingFile(prefFile.toFile());

        user = mockStatic(User.class);
        UserData userData = mock(UserData.class);
        when(userData.isComplete()).thenReturn(true);
        user.when(User::getUserData).thenReturn(userData);
        user.when(() -> User.getIntroNanopubs(anyString())).thenReturn(Map.of());

        tester = new WicketTester(new WicketApplication());
        tester.setFollowRedirects(false);
    }

    @AfterEach
    void tearDown() {
        if (http != null) http.close();
        tester.destroy();
        user.close();
        NanodashPreferences.setSettingFile(null);
        System.setProperty("user.home", realHome);
    }

    /**
     * Stands in for orcid.org's token endpoint, which says whose authorization code it was given.
     */
    private void orcidAnswersWith(String orcid) throws Exception {
        if (http != null) http.close();
        http = mockStatic(HttpClientBuilder.class);
        HttpClientBuilder builder = mock(HttpClientBuilder.class);
        CloseableHttpClient client = mock(CloseableHttpClient.class);
        CloseableHttpResponse response = mock(CloseableHttpResponse.class);
        StatusLine statusLine = mock(StatusLine.class);
        HttpEntity entity = mock(HttpEntity.class);
        http.when(HttpClientBuilder::create).thenReturn(builder);
        when(builder.build()).thenReturn(client);
        when(client.execute(any())).thenReturn(response);
        when(response.getStatusLine()).thenReturn(statusLine);
        when(statusLine.getStatusCode()).thenReturn(200);
        when(response.getEntity()).thenReturn(entity);
        when(entity.getContent()).thenAnswer(invocation -> new ByteArrayInputStream(
                ("{\"access_token\":\"t\",\"token_type\":\"bearer\",\"name\":\"A User\",\"orcid\":\"" + orcid + "\"}")
                        .getBytes(StandardCharsets.UTF_8)));
    }

    private static final Pattern STATE = Pattern.compile("[?&]state=([^&]+)");

    /**
     * Follows a login link as far as orcid.org, and gives the state it was sent there with.
     */
    private String startLogin() {
        String loginUrl = OrcidLoginPage.getOrcidLoginUrl("/profile");
        assertTrue(loginUrl.startsWith("/orcidlogin?redirect-hash="), loginUrl);
        tester.executeUrl(loginUrl.substring(1));
        String location = tester.getLastResponse().getRedirectLocation();
        assertNotNull(location);
        assertTrue(location.startsWith("https://orcid.org/oauth/authorize?"), location);
        Matcher m = STATE.matcher(location);
        assertTrue(m.find(), location);
        return URLDecoder.decode(m.group(1), StandardCharsets.UTF_8);
    }

    private String answerUrl(String code, String state) {
        String loginUrl = OrcidLoginPage.getOrcidLoginUrl("/profile");
        return loginUrl.substring(1) + "&code=" + code + (state == null ? "" : "&state=" + state);
    }

    private NanodashSession session() {
        return (NanodashSession) tester.getSession();
    }

    @Test
    void aLoginIsSentToOrcidWithAStateOfItsSession() throws Exception {
        orcidAnswersWith(ORCID_A);
        String loginUrl = OrcidLoginPage.getOrcidLoginUrl("/profile");
        tester.executeUrl(loginUrl.substring(1));
        String location = tester.getLastResponse().getRedirectLocation();
        String state = startLogin();

        assertTrue(state.length() >= 32, state);
        assertTrue(session().isOrcidLoginState(state));
        assertFalse(session().isOrcidLoginState(state + "x"));
        assertFalse(session().isOrcidLoginState(null));
        assertTrue(location.contains("response_type=code"), location);
        assertTrue(location.contains("scope=/authenticate"), location);
        // The answer is to come back to the address that the token is then asked for with.
        String hash = loginUrl.substring(loginUrl.indexOf('=') + 1);
        assertTrue(location.contains("client_id=APP-TESTCLIENT&"), location);
        assertTrue(location.contains("redirect_uri=https%3A%2F%2Fnanodash.example.org%2Forcidlogin%3Fredirect-hash%3D" + hash), location);
        // Nothing is asked of orcid.org by the server at this point.
        http.verify(HttpClientBuilder::create, never());
        assertNull(session().getUserIri());
    }

    @Test
    void theStateOfAnotherSessionIsNotTheStateOfThisOne() {
        String state = startLogin();
        // A second tab of the same session gets the same state, so that both logins work.
        assertEquals(state, startLogin());

        WicketTester first = tester;
        tester = new WicketTester(new WicketApplication());
        tester.setFollowRedirects(false);
        try {
            String otherState = startLogin();
            assertNotEquals(state, otherState);
            assertFalse(session().isOrcidLoginState(state));
        } finally {
            tester.destroy();
            tester = first;
        }
    }

    /**
     * A link with an authorization code in it, as somebody can make with a code of their own
     * account: whoever follows it would be logged in as them, and publish under their name
     * what was meant to go under one's own. No login was started here, so there is no state.
     */
    @Test
    void anAnswerToALoginThatWasNotStartedHereIsRefused() throws Exception {
        orcidAnswersWith(ORCID_A);
        tester.executeUrl(answerUrl("somebodys-code", null));
        tester.executeUrl(answerUrl("somebodys-code", "made-up"));
        tester.executeUrl(answerUrl("somebodys-code", ""));
        http.verify(HttpClientBuilder::create, never());
        assertNull(session().getUserIri());
        // The visitor is sent on as after a failed login, not shown an error page.
        assertTrue(tester.getLastResponse().getRedirectLocation().endsWith("profile"), tester.getLastResponse().getRedirectLocation());
    }

    @Test
    void anAnswerWithAnotherStateIsRefused() throws Exception {
        orcidAnswersWith(ORCID_A);
        String state = startLogin();
        tester.executeUrl(answerUrl("somebodys-code", state.substring(1)));
        tester.executeUrl(answerUrl("somebodys-code", null));
        http.verify(HttpClientBuilder::create, never());
        assertNull(session().getUserIri());
    }

    @Test
    void anAnswerWithTheStateOfTheSessionLogsIn() throws Exception {
        orcidAnswersWith(ORCID_A);
        String state = startLogin();
        String sessionIdBefore = tester.getHttpSession().getId();

        tester.executeUrl(answerUrl("the-code", state));

        http.verify(HttpClientBuilder::create, times(1));
        assertEquals("https://orcid.org/" + ORCID_A, session().getUserIri().stringValue());
        assertTrue(tester.getLastResponse().getRedirectLocation().endsWith("profile"), tester.getLastResponse().getRedirectLocation());
        // The logged-in session goes on under a new ID.
        assertNotEquals(sessionIdBefore, tester.getHttpSession().getId());
        assertNotEquals(sessionIdBefore, session().getId());
        // The state has done its work: the same answer is not taken a second time.
        assertFalse(session().isOrcidLoginState(state));
        tester.executeUrl(answerUrl("the-code", state));
        http.verify(HttpClientBuilder::create, times(1));
    }

    /**
     * A session keeps the key of its user. When another user logs in in the same session, as
     * happens on a shared computer, they must get their own key and not go on with the first
     * one's.
     */
    @Test
    void theNextUserOfASessionGetsTheirOwnKey() throws Exception {
        orcidAnswersWith(ORCID_A);
        tester.executeUrl(answerUrl("code-a", startLogin()));
        KeyPair keyA = session().getKeyPair();
        assertNotNull(keyA);
        assertTrue(session().getKeyFile().getPath().contains(ORCID_A), session().getKeyFile().getPath());

        orcidAnswersWith(ORCID_B);
        tester.executeUrl(answerUrl("code-b", startLogin()));
        assertEquals("https://orcid.org/" + ORCID_B, session().getUserIri().stringValue());
        KeyPair keyB = session().getKeyPair();
        assertNotNull(keyB);
        assertTrue(session().getKeyFile().getPath().contains(ORCID_B), session().getKeyFile().getPath());
        assertFalse(java.util.Arrays.equals(keyA.getPublic().getEncoded(), keyB.getPublic().getEncoded()),
                "the second user signs with the key of the first");

        // And the first user gets theirs back when they return.
        orcidAnswersWith(ORCID_A);
        tester.executeUrl(answerUrl("code-a2", startLogin()));
        assertArrayEquals(keyA.getPublic().getEncoded(), session().getKeyPair().getPublic().getEncoded());
    }

}
