package com.knowledgepixels.nanodash.page;

import com.google.gson.Gson;
import com.knowledgepixels.nanodash.NanodashPreferences;
import com.knowledgepixels.nanodash.NanodashSession;
import com.knowledgepixels.nanodash.Utils;
import org.apache.commons.codec.Charsets;
import org.apache.commons.io.IOUtils;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.message.BasicNameValuePair;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.request.flow.RedirectToUrlException;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * This page handles the login process with ORCID.
 */
public class OrcidLoginPage extends WebPage {

    private static final Logger logger = LoggerFactory.getLogger(OrcidLoginPage.class);

    /**
     * The mount path for this page.
     */
    public static final String MOUNT_PATH = "/orcidlogin";

    /**
     * Returns the ORCID login URL with the given base URL and parameters.
     *
     * @param base   the base URL to which the ORCID login parameters will be appended
     * @param params the parameters to be included in the ORCID login URL
     * @return the complete ORCID login URL
     */
    public static String getOrcidLoginUrl(String base, PageParameters params) {
        return getOrcidLoginUrl(Utils.getUrlWithParameters(base, params));
    }

    /**
     * A map to store redirect URLs temporarily.
     */
    private static final Cache<String, String> redirectCache = CacheBuilder.newBuilder()
        .maximumSize(10_000)
        .expireAfterWrite(1, TimeUnit.HOURS)
        .build();

    /**
     * Generates the ORCID login URL with a final redirect URL.
     * The final redirect URL is hashed and stored in a map to avoid long URLs.
     *
     * @param finalRedirectUrl the URL to redirect to after successful ORCID login
     * @return the complete ORCID login URL
     */
    public static String getOrcidLoginUrl(String finalRedirectUrl) {
        String finalRedirectUrlHash = Utils.createSha256HexHash(finalRedirectUrl);
        redirectCache.put(finalRedirectUrlHash, finalRedirectUrl);
        // The login starts at this page, which sends the browser on to orcid.org: the "state"
        // value the login needs is made for the session then, when the link is actually used,
        // rather than for everybody who is merely shown the link.
        return MOUNT_PATH + "?redirect-hash=" + finalRedirectUrlHash;
    }

    /**
     * Gives the URL at orcid.org that a login of the current session starts at. It carries the
     * "state" value of the session, which orcid.org sends back with its answer.
     *
     * @param redirectHash the hash that stands for the URL to go to after the login
     * @return the complete ORCID authorization URL
     */
    private static String getOrcidAuthorizeUrl(String redirectHash) {
        NanodashPreferences prefs = NanodashPreferences.get();
        // orcid.org gives errors if redirect URL is too long, so we need to store
        String redirectUrl = prefs.getWebsiteUrl() + "/orcidlogin?redirect-hash=" + Utils.urlEncode(redirectHash);
        return "https://orcid.org/oauth/authorize?" +
               "client_id=" + prefs.getOrcidClientId() + "&" +
               "response_type=code&" +
               "scope=/authenticate&" +
               "state=" + Utils.urlEncode(NanodashSession.get().startOrcidLogin()) + "&" +
               "redirect_uri=" + Utils.urlEncode(redirectUrl);
    }

    /**
     * Constructor that handles the ORCID login process. Called with a redirect hash alone, it
     * starts a login by sending the browser to orcid.org. Called with the answer of orcid.org,
     * it exchanges the authorization code for an access token and redirects to the final URL.
     *
     * @param parameters The page parameters, which should include the redirect hash and, for an answer of orcid.org, the authorization code and the state.
     */
    public OrcidLoginPage(PageParameters parameters) {
        String authCode = parameters.get("code").toString();
        if (authCode == null && parameters.get("error").isNull()) {
            throw new RedirectToUrlException(getOrcidAuthorizeUrl(parameters.get("redirect-hash").toString("")));
        }
        // The answer is only taken if it carries the "state" of a login started in this
        // session. Otherwise somebody else's authorization code could be passed in with a link,
        // logging the visitor in as that somebody; or the answer could be to a login started
        // elsewhere.
        if (authCode == null) {
            logger.error("ORCID login was not completed: {}", parameters.get("error").toString());
        } else if (!NanodashSession.get().isOrcidLoginState(parameters.get("state").toString())) {
            logger.error("ORCID login rejected: the state of the answer is not the one of this session");
        } else {
            exchangeCode(authCode, parameters);
        }
        redirectAfterLogin(parameters);
    }

    private static void exchangeCode(String authCode, PageParameters parameters) {
        CloseableHttpClient client = HttpClientBuilder.create().build();
        try (client) {
            NanodashPreferences prefs = NanodashPreferences.get();
            HttpPost post = new HttpPost("https://orcid.org/oauth/token");
            post.setHeader("Accept", "application/json");
            List<NameValuePair> urlParams = new ArrayList<NameValuePair>();
            urlParams.add(new BasicNameValuePair("client_id", prefs.getOrcidClientId()));
            urlParams.add(new BasicNameValuePair("client_secret", prefs.getOrcidClientSecret()));
            urlParams.add(new BasicNameValuePair("grant_type", "authorization_code"));
            // We need to report here the exact same redirect URI:
            urlParams.add(new BasicNameValuePair("redirect_uri", prefs.getWebsiteUrl() + "/orcidlogin?redirect-hash=" + Utils.urlEncode(parameters.get("redirect-hash").toString(""))));
            urlParams.add(new BasicNameValuePair("code", authCode));
            post.setEntity(new UrlEncodedFormEntity(urlParams));
            HttpResponse response = client.execute(post);
            int statusCode = response.getStatusLine().getStatusCode();
            if (statusCode >= 200 && statusCode < 300) {
                // Success
                String respString = IOUtils.toString(response.getEntity().getContent(), Charsets.UTF_8);
                OrcidLoginResponse r = OrcidLoginResponse.fromJson(respString);
//				rs.cookie("orcid", r.getOrcid());
//				rs.cookie("orcid-access-token", r.getAccessToken());
                logger.info("User logged in: {}", r.getOrcid());
                NanodashSession.get().setOrcid(r.getOrcid());
            } else {
                // Something went wrong
                logger.error("{} {}", statusCode, response.getStatusLine().getReasonPhrase());
                logger.error(IOUtils.toString(response.getEntity().getContent(), Charsets.UTF_8));
            }
        } catch (UnsupportedOperationException | IOException ex) {
            logger.error("Error during ORCID login", ex);
        }
    }

    private static void redirectAfterLogin(PageParameters parameters) {
        String redirectHash = parameters.get("redirect-hash").toString("");
        String redirectUrl = redirectCache.getIfPresent(redirectHash);
        if (redirectUrl != null) {
            redirectCache.invalidate(redirectHash);
        }
        NanodashSession session = NanodashSession.get();
        if (redirectUrl == null && session.getLocalIntroCount() == 0) {
            // First login (no introduction yet): send the user to their own About page,
            // where the recommended onboarding actions (e.g. "Create Introduction") live.
            // Fall back to the profile page if the ORCID iD couldn't be resolved.
            if (session.getUserIri() != null) {
                redirectUrl = UserPage.MOUNT_PATH + "?id=" + Utils.urlEncode(session.getUserIri()) + "&tab=about";
            } else {
                redirectUrl = ProfilePage.MOUNT_PATH;
            }
        }
        throw new RedirectToUrlException(redirectUrl);
    }


    static class OrcidLoginResponse {

        private static Gson g = new Gson();

        public static OrcidLoginResponse fromJson(String jsonString) {
            return g.fromJson(jsonString, OrcidLoginResponse.class);
        }

        private String access_token;
        private String token_type;
        private String refresh_token;
        private long expires_in;
        private String scope;
        private String name;
        private String orcid;

        /**
         * Returns the access token.
         *
         * @return the access token string
         */
        public String getAccessToken() {
            return access_token;
        }

        /**
         * Returns the type of the token.
         *
         * @return the token type string
         */
        public String getTokenType() {
            return token_type;
        }

        /**
         * Returns the refresh token.
         *
         * @return the refresh token string
         */
        public String getRefreshToken() {
            return refresh_token;
        }

        /**
         * Returns the expiration time of the token in seconds.
         *
         * @return the expiration time in seconds
         */
        public long getExpiresIn() {
            return expires_in;
        }

        /**
         * Returns the scope of the access token.
         *
         * @return the scope string
         */
        public String getScope() {
            return scope;
        }

        /**
         * Returns the name associated with the ORCID account.
         *
         * @return the name string
         */
        public String getName() {
            return name;
        }

        /**
         * Returns the ORCID identifier.
         *
         * @return the ORCID string
         */
        public String getOrcid() {
            return orcid;
        }

    }

}
