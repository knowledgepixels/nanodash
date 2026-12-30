package com.knowledgepixels.nanodash;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.core.JacksonException;
import tools.jackson.dataformat.yaml.YAMLMapper;

import java.io.File;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Class to manage Nanodash preferences.
 */
public class NanodashPreferences implements Serializable {

    private static NanodashPreferences obj;
    private static File settingFile;
    private static final Logger logger = LoggerFactory.getLogger(NanodashPreferences.class);

    /**
     * Get the singleton instance of NanodashPreferences.
     * <p>
     * A missing or empty preferences file gives the defaults. A file that exists but can't be
     * read is an error rather than a reason to fall back to the defaults, since that would
     * silently drop settings such as read-only mode (issue #905).
     *
     * @return the NanodashPreferences instance
     * @throws UnreadablePreferencesException if the preferences file exists but can't be read
     */
    public static NanodashPreferences get() {
        if (obj == null) {
            File prefFile = getSettingFile();
            if (!prefFile.exists()) {
                return new NanodashPreferences();
            }
            obj = readPreferencesFile(prefFile);
        }
        return obj;
    }

    /**
     * Read the preferences file, so that startup fails if it exists but can't be read.
     *
     * @throws UnreadablePreferencesException if the preferences file exists but can't be read
     */
    public static void ensureReadable() {
        get();
    }

    private static NanodashPreferences readPreferencesFile(File prefFile) {
        if (prefFile.length() == 0) {
            return new NanodashPreferences();
        }
        try {
            NanodashPreferences preferences = new YAMLMapper().readValue(prefFile, NanodashPreferences.class);
            return preferences == null ? new NanodashPreferences() : preferences;
        } catch (JacksonException ex) {
            logger.error("Could not read preferences file at '{}'", prefFile, ex);
            throw new UnreadablePreferencesException(prefFile, ex);
        }
    }

    /**
     * The file preferences are read from: {@link #DEFAULT_SETTING_PATH} in the user's home
     * directory, unless {@link #setSettingFile(File)} has pointed somewhere else.
     *
     * @return the preferences file, which need not exist
     */
    public static File getSettingFile() {
        if (settingFile != null) return settingFile;
        return new File(System.getProperty("user.home") + DEFAULT_SETTING_PATH);
    }

    /**
     * Read preferences from the given file instead of the one in the user's home directory,
     * and forget what has been read so far.
     * <p>
     * For tests, which must not read or write the developer's own configuration: it lives in
     * {@code ~/.nanopub} next to their nanopub signing keys, and with several test JVMs at
     * once a fixture put there is visible to all of them (issue #813). A test points this at
     * a temporary directory instead, and passes null in its teardown to restore the default.
     *
     * @param file the file to read preferences from, or null for the default location
     */
    static void setSettingFile(File file) {
        settingFile = file;
        obj = null;
    }

    private List<String> nanopubActions = new ArrayList<>();
    private boolean readOnlyMode = false;
    private String websiteUrl;
    private boolean orcidLoginMode = false;
    private String orcidClientId;
    private String orcidClientSecret;
    private String settingUri;
    private String umamiScriptUrl;
    private String umamiWebsiteId;
    private String privacyOperator;
    private String privacyUrl;
    private String mapTileUrl;
    private String mapTileAttribution;
    private String homeResource = "https://w3id.org/spaces/knowledgepixels/nanodash/r/home";
    private boolean claudeChatEnabled = false;
    private String claudeChatBinary = "claude";
    private String claudeChatModel;
    private boolean mcpRemoteEnabled = false;
    private String apiCacheFile;
    private String uriResolvers;
    private boolean protectedByDefault = false;
    private String siteSpace;
    private String siteName;
    private String siteLogo;
    private String siteCss;
    private String contentSecurityPolicy;
    private Boolean siteExternalLinks;
    private Boolean dataRefresh;
    public static final String DEFAULT_SETTING_PATH = "/.nanopub/nanodash-preferences.yml";

    /**
     * Default location of the API cache snapshot file, inside {@code ~/.nanopub} — the
     * directory the standard Docker setup mounts as a volume, so the snapshot survives
     * container restarts and upgrades without configuration.
     */
    public static final String DEFAULT_API_CACHE_PATH = "/.nanopub/nanodash-api-cache.ser";

    /**
     * Value for {@link #getApiCacheFile()} that disables API cache persistence.
     */
    public static final String API_CACHE_DISABLED = "none";

    /**
     * Where non-http(s) URIs are sent when they are followed as links (issue #655). Nanodash
     * cannot display an {@code ipfs:}, {@code did:} or {@code at:} resource itself, so it hands
     * the URI to a web resolver. Keys are schemes, values are URL templates in which
     * {@code $uri} expands to the whole URI and {@code $rest} to the part after the scheme
     * (and after {@code //}, where present), both percent-encoded.
     * <p>
     * These defaults are public third-party services and are meant to be overridden — an IPFS
     * gateway in particular is better pointed at a local node, e.g.
     * {@code ipfs=http://127.0.0.1:8080/ipfs/$rest}.
     */
    public static final Map<String, String> DEFAULT_URI_RESOLVERS = Map.of(
            "ipfs", "https://ipfs.io/ipfs/$rest",
            "ipns", "https://ipfs.io/ipns/$rest",
            "did", "https://dev.uniresolver.io/1.0/identifiers/$uri",
            "at", "https://pdsls.dev/$uri");

    /** Where an instance is assumed to be reachable when nothing says otherwise: a local run. */
    public static final String DEFAULT_WEBSITE_URL = "http://localhost:37373/";

    /**
     * Return the list of nanopub actions.
     *
     * @return list of nanopub actions
     */
    public List<String> getNanopubActions() {
        String s = System.getenv("NANODASH_NANOPUB_ACTIONS");
        if (s != null && !s.isBlank()) {
            return Arrays.asList(s.split(" "));
        }
        return nanopubActions;
    }

    /**
     * Set the list of nanopub actions.
     *
     * @param nanopubActions the list of nanopub actions
     */
    public void setNanopubActions(List<String> nanopubActions) {
        this.nanopubActions = nanopubActions;
    }

    /**
     * Check if the application is in read-only mode.
     *
     * @return true if in read-only mode, false otherwise
     */
    public boolean isReadOnlyMode() {
        if ("true".equals(System.getenv("NANODASH_READ_ONLY_MODE"))) {
            logger.debug("Found environment variable NANODASH_READ_ONLY_MODE with value: {}", true);
            return true;
        }
        logger.debug("Environment variable NANODASH_READ_ONLY_MODE not set, using default: {}", readOnlyMode);
        return readOnlyMode;
    }

    /**
     * Set the read-only mode.
     *
     * @param readOnlyMode true to enable read-only mode, false to disable
     */
    public void setReadOnlyMode(boolean readOnlyMode) {
        this.readOnlyMode = readOnlyMode;
    }

    /**
     * Get the website URL.
     *
     * @return the website URL, falling back to {@link #DEFAULT_WEBSITE_URL} when this instance
     *         has not been told where it is reachable
     */
    public String getWebsiteUrl() {
        String s = getConfiguredWebsiteUrl();
        if (s != null) return s;
        logger.debug("No website URL configured, using default: {}", DEFAULT_WEBSITE_URL);
        return DEFAULT_WEBSITE_URL;
    }

    /**
     * The website URL as actually configured for this instance, from the
     * {@code NANODASH_WEBSITE_URL} environment variable or the preferences file — or null if
     * neither sets one.
     *
     * <p>Distinct from {@link #getWebsiteUrl()} because a caller that builds URLs for the
     * outside world must be able to tell a real deployment address from the localhost
     * fallback: guessing {@code localhost} would be worse than deriving the address from the
     * request. See {@link Utils#absolutePageUrl}.</p>
     *
     * @return the configured website URL, or null when unconfigured
     */
    public String getConfiguredWebsiteUrl() {
        String s = System.getenv("NANODASH_WEBSITE_URL");
        if (s != null && !s.isBlank()) {
            logger.debug("Found environment variable NANODASH_WEBSITE_URL with value: {}", s);
            return s;
        }
        return (websiteUrl == null || websiteUrl.isBlank()) ? null : websiteUrl;
    }

    /**
     * Set the website URL.
     *
     * @param websiteUrl the website URL to set
     */
    public void setWebsiteUrl(String websiteUrl) {
        this.websiteUrl = websiteUrl;
    }

    /**
     * Check if the application is in ORCID login mode.
     *
     * @return true if in ORCID login mode, false otherwise
     */
    public boolean isOrcidLoginMode() {
        if ("true".equals(System.getenv("NANODASH_ORCID_LOGIN_MODE"))) {
            logger.debug("Found environment variable NANODASH_ORCID_LOGIN_MODE with value: {}", true);
            return true;
        }
        logger.debug("Environment variable NANODASH_ORCID_LOGIN_MODE not set, using default: {}", orcidLoginMode);
        return orcidLoginMode;
    }

    /**
     * Set the ORCID login mode.
     *
     * @param orcidLoginMode true to enable ORCID login mode, false to disable
     */
    public void setOrcidLoginMode(boolean orcidLoginMode) {
        this.orcidLoginMode = orcidLoginMode;
    }

    /**
     * Get the ORCID client ID.
     *
     * @return the ORCID client ID
     */
    public String getOrcidClientId() {
        String s = System.getenv("NANOPUB_ORCID_CLIENT_ID");
        if (s != null && !s.isBlank()) {
            logger.debug("Found environment variable NANOPUB_ORCID_CLIENT_ID with value: {}", s);
            return s;
        }
        logger.debug("Environment variable NANOPUB_ORCID_CLIENT_ID not set, using default: {}", orcidClientId);
        return orcidClientId;
    }

    /**
     * Set the ORCID client ID.
     *
     * @param orcidClientId the ORCID client ID to set
     */
    public void setOrcidClientId(String orcidClientId) {
        this.orcidClientId = orcidClientId;
    }

    /**
     * Get the ORCID client secret.
     * .
     *
     * @return the ORCID client secret
     */
    public String getOrcidClientSecret() {
        String s = System.getenv("NANOPUB_ORCID_CLIENT_SECRET");
        if (s != null && !s.isBlank()) {
            logger.debug("Found environment variable NANOPUB_ORCID_CLIENT_SECRET");
            return s;
        }
        logger.debug("Environment variable NANOPUB_ORCID_CLIENT_SECRET not set, using default");
        return orcidClientSecret;
    }

    /**
     * Set the ORCID client secret.
     *
     * @param orcidClientSecret the ORCID client secret to set
     */
    public void setOrcidClientSecret(String orcidClientSecret) {
        this.orcidClientSecret = orcidClientSecret;
    }

    /**
     * Get the setting URI.
     *
     * @return the setting URI
     */
    public String getSettingUri() {
        return settingUri;
    }

    /**
     * Set the setting URI.
     *
     * @param settingUri the setting URI to set
     */
    public void setSettingUri(String settingUri) {
        this.settingUri = settingUri;
    }

    /**
     * Get the Umami analytics script URL.
     *
     * @return the Umami script URL, or null if not configured
     */
    public String getUmamiScriptUrl() {
        String s = System.getenv("NANODASH_UMAMI_SCRIPT_URL");
        if (s != null && !s.isBlank()) return s;
        return umamiScriptUrl;
    }

    /**
     * Set the Umami analytics script URL.
     *
     * @param umamiScriptUrl the Umami script URL to set
     */
    public void setUmamiScriptUrl(String umamiScriptUrl) {
        this.umamiScriptUrl = umamiScriptUrl;
    }

    /**
     * Get the Umami analytics website ID.
     *
     * @return the Umami website ID, or null if not configured
     */
    public String getUmamiWebsiteId() {
        String s = System.getenv("NANODASH_UMAMI_WEBSITE_ID");
        if (s != null && !s.isBlank()) return s;
        return umamiWebsiteId;
    }

    /**
     * Set the Umami analytics website ID.
     *
     * @param umamiWebsiteId the Umami website ID to set
     */
    public void setUmamiWebsiteId(String umamiWebsiteId) {
        this.umamiWebsiteId = umamiWebsiteId;
    }

    /**
     * Who operates this instance, as the privacy page should name them: an organisation
     * or person, and a way to reach them. Unset leaves the privacy page saying that the
     * instance does not name its operator, which is the honest answer rather than a
     * misleading default.
     *
     * @return the operator, or null if not configured
     */
    public String getPrivacyOperator() {
        String s = System.getenv("NANODASH_PRIVACY_OPERATOR");
        if (s != null && !s.isBlank()) return s;
        return privacyOperator;
    }

    /**
     * Set who operates this instance.
     *
     * @param privacyOperator the operator to set
     */
    public void setPrivacyOperator(String privacyOperator) {
        this.privacyOperator = privacyOperator;
    }

    /**
     * The tiles map views are drawn on when the instance configures none: the public
     * tile server of the OpenStreetMap project.
     */
    public static final String DEFAULT_MAP_TILE_URL = "https://tile.openstreetmap.org/{z}/{x}/{y}.png";

    /**
     * The credit line that goes with {@link #DEFAULT_MAP_TILE_URL}, as its licence asks.
     */
    public static final String DEFAULT_MAP_TILE_ATTRIBUTION =
            "&copy; <a href=\"https://www.openstreetmap.org/copyright\">OpenStreetMap</a> contributors";

    /**
     * Where the background tiles of map views (issue #971) are loaded from: a URL template
     * with {@code {z}}, {@code {x}} and {@code {y}} placeholders. A visitor's browser
     * fetches the tiles from there directly, so this names a third party the privacy page
     * has to mention. Unset, it is {@link #DEFAULT_MAP_TILE_URL}; set to {@code none}, map
     * views draw their pins on a plain background and nothing is loaded from elsewhere.
     *
     * @return the tile URL template, or null if map views are to load no tiles
     */
    public String getMapTileUrl() {
        String s = System.getenv("NANODASH_MAP_TILE_URL");
        if (s == null || s.isBlank()) s = mapTileUrl;
        if (s == null || s.isBlank()) return DEFAULT_MAP_TILE_URL;
        if ("none".equalsIgnoreCase(s.trim())) return null;
        return s.trim();
    }

    /**
     * Set where the background tiles of map views are loaded from.
     *
     * @param mapTileUrl the tile URL template, {@code none} for no tiles, or null for the default
     */
    public void setMapTileUrl(String mapTileUrl) {
        this.mapTileUrl = mapTileUrl;
    }

    /**
     * The credit line shown in the corner of a map, as the tile provider asks for it. It
     * is the operator's own HTML and is put on the page as such. The default one belongs
     * to the default tiles only: an instance that configures tiles of its own and no
     * credit line gets none, rather than one crediting the wrong provider.
     *
     * @return the attribution as HTML, or null for none
     */
    public String getMapTileAttribution() {
        String s = System.getenv("NANODASH_MAP_TILE_ATTRIBUTION");
        if (s == null || s.isBlank()) s = mapTileAttribution;
        if (s != null && !s.isBlank()) return s.trim();
        return DEFAULT_MAP_TILE_URL.equals(getMapTileUrl()) ? DEFAULT_MAP_TILE_ATTRIBUTION : null;
    }

    /**
     * Set the credit line shown in the corner of a map.
     *
     * @param mapTileAttribution the attribution as HTML
     */
    public void setMapTileAttribution(String mapTileAttribution) {
        this.mapTileAttribution = mapTileAttribution;
    }

    /**
     * A privacy policy of the deployment's own, which the footer links instead of the
     * built-in privacy page. For an instance that is part of a larger site with its own
     * legal pages.
     *
     * @return the privacy policy URL, or null to use the built-in page
     */
    public String getPrivacyUrl() {
        String s = System.getenv("NANODASH_PRIVACY_URL");
        if (s != null && !s.isBlank()) return s;
        return privacyUrl;
    }

    /**
     * Set the deployment's own privacy policy URL.
     *
     * @param privacyUrl the privacy policy URL to set
     */
    public void setPrivacyUrl(String privacyUrl) {
        this.privacyUrl = privacyUrl;
    }

    /**
     * Check whether the local Claude Code chat feature is enabled.
     *
     * Intended for locally running single-user instances only; see
     * docs/claude-code-chat.md.
     *
     * @return true if the Claude chat feature is enabled
     */
    public boolean isClaudeChatEnabled() {
        if ("true".equals(System.getenv("NANODASH_CLAUDE_CHAT_ENABLED"))) {
            return true;
        }
        return claudeChatEnabled;
    }

    /**
     * Set whether the local Claude Code chat feature is enabled.
     *
     * @param claudeChatEnabled true to enable
     */
    public void setClaudeChatEnabled(boolean claudeChatEnabled) {
        this.claudeChatEnabled = claudeChatEnabled;
    }

    /**
     * Get the command to run the Claude Code CLI.
     *
     * @return the binary name or path (default "claude")
     */
    public String getClaudeChatBinary() {
        String s = System.getenv("NANODASH_CLAUDE_CHAT_BINARY");
        if (s != null && !s.isBlank()) return s;
        return claudeChatBinary;
    }

    /**
     * Set the command to run the Claude Code CLI.
     *
     * @param claudeChatBinary the binary name or path
     */
    public void setClaudeChatBinary(String claudeChatBinary) {
        this.claudeChatBinary = claudeChatBinary;
    }

    /**
     * Get the model override for Claude Code chat sessions.
     *
     * @return the model name, or null to use the CLI's default
     */
    public String getClaudeChatModel() {
        String s = System.getenv("NANODASH_CLAUDE_CHAT_MODEL");
        if (s != null && !s.isBlank()) return s;
        return claudeChatModel;
    }

    /**
     * Set the model override for Claude Code chat sessions.
     *
     * @param claudeChatModel the model name
     */
    public void setClaudeChatModel(String claudeChatModel) {
        this.claudeChatModel = claudeChatModel;
    }

    /**
     * Check whether remote MCP access with per-user API tokens is enabled.
     *
     * Lets users point their own AI agents at this instance's /mcp endpoint;
     * independent of the local Claude chat feature (either can be enabled
     * without the other). See docs/remote-mcp.md.
     *
     * @return true if remote MCP access is enabled
     */
    public boolean isMcpRemoteEnabled() {
        if ("true".equals(System.getenv("NANODASH_MCP_REMOTE_ENABLED"))) {
            return true;
        }
        return mcpRemoteEnabled;
    }

    /**
     * Set whether remote MCP access with per-user API tokens is enabled.
     *
     * @param mcpRemoteEnabled true to enable
     */
    public void setMcpRemoteEnabled(boolean mcpRemoteEnabled) {
        this.mcpRemoteEnabled = mcpRemoteEnabled;
    }

    /**
     * Get the file where the API cache is persisted across restarts, from the
     * {@code NANODASH_API_CACHE_FILE} environment variable or the preferences file, falling
     * back to {@link #DEFAULT_API_CACHE_PATH} in the user's home directory.
     *
     * @return the snapshot file path, or null when persistence is disabled with the value
     *         {@value #API_CACHE_DISABLED}
     */
    public String getApiCacheFile() {
        String s = System.getenv("NANODASH_API_CACHE_FILE");
        if (s == null || s.isBlank()) s = apiCacheFile;
        if (s == null || s.isBlank()) s = System.getProperty("user.home") + DEFAULT_API_CACHE_PATH;
        if (API_CACHE_DISABLED.equalsIgnoreCase(s.trim())) return null;
        return s;
    }

    /**
     * Set the file where the API cache is persisted across restarts.
     *
     * @param apiCacheFile the snapshot file path, or {@value #API_CACHE_DISABLED} to disable
     *                     persistence
     */
    public void setApiCacheFile(String apiCacheFile) {
        this.apiCacheFile = apiCacheFile;
    }

    /**
     * Whether this instance loads and periodically refreshes the shared data sets -- the
     * users, templates, spaces, maintained resources and resource profiles -- from the
     * nanopub services, from the {@code NANODASH_DATA_REFRESH} environment variable or the
     * preferences file. On unless explicitly switched off.
     * <p>
     * Switching it off leaves every one of those data sets to be built on demand, which is
     * what a test run wants: a test that starts a {@link WicketApplication} has no interest
     * in the full user list or template list, and a suite of them, run across several JVMs
     * and several CI runners at once, put enough whole-store queries on the public query
     * services to overload them (issue #809).
     *
     * @return true if the shared data sets are loaded and refreshed in the background
     */
    public boolean isDataRefreshEnabled() {
        String s = System.getenv("NANODASH_DATA_REFRESH");
        if (s == null || s.isBlank()) return dataRefresh == null || dataRefresh;
        return !"false".equalsIgnoreCase(s.trim());
    }

    /**
     * Set whether the shared data sets are loaded and refreshed in the background.
     *
     * @param dataRefresh false to switch the background loading off
     */
    public void setDataRefresh(Boolean dataRefresh) {
        this.dataRefresh = dataRefresh;
    }

    /**
     * Get the resolvers for non-http(s) URI schemes, from the {@code NANODASH_URI_RESOLVERS}
     * environment variable or the preferences file, falling back to
     * {@link #DEFAULT_URI_RESOLVERS}. The configured form is a comma-separated list of
     * {@code scheme=urlTemplate} entries; it replaces the defaults rather than adding to them,
     * so an empty value switches outbound resolution off entirely.
     *
     * @return scheme to URL template, keyed by lower-case scheme
     */
    public Map<String, String> getUriResolvers() {
        String s = System.getenv("NANODASH_URI_RESOLVERS");
        if (s == null) s = uriResolvers;
        if (s == null) return DEFAULT_URI_RESOLVERS;
        Map<String, String> map = new HashMap<>();
        for (String entry : s.split(",")) {
            if (entry.isBlank()) continue;
            int eq = entry.indexOf('=');
            if (eq < 1) {
                logger.warn("Ignoring malformed URI resolver entry (expected scheme=urlTemplate): {}", entry);
                continue;
            }
            map.put(entry.substring(0, eq).trim().toLowerCase(Locale.ROOT), entry.substring(eq + 1).trim());
        }
        return map;
    }

    /**
     * Set the resolvers for non-http(s) URI schemes.
     *
     * @param uriResolvers comma-separated {@code scheme=urlTemplate} entries
     */
    public void setUriResolvers(String uriResolvers) {
        this.uriResolvers = uriResolvers;
    }

    public String getHomeResource() {
        String s = System.getenv("NANODASH_HOME_RESOURCE");
        if (s != null && !s.isBlank()) {
            logger.debug("Found environment variable NANODASH_HOME_RESOURCE with value: {}", s);
            return s;
        }
        logger.debug("Environment variable NANODASH_HOME_RESOURCE not set, using default: {}", homeResource);
        return homeResource;
    }

    public void setHomeResource(String homeResource) {
        this.homeResource = homeResource;
    }

    /**
     * Whether new nanopublications are protected by default, i.e. whether this is a
     * private-by-default deployment. Read from the {@code NANODASH_PROTECTED_BY_DEFAULT}
     * environment variable or the preferences file.
     * <p>
     * This only sets where the publish form starts; the user can still turn protection off for
     * an individual nanopublication (unless it is protected by force, see
     * {@link ProtectedNanopubs}). It has no effect at all on a deployment whose registry is not
     * a local instance, since such a registry has no way to store a protected nanopublication.
     *
     * @return true if the publish form should offer protection pre-selected
     */
    public boolean isProtectedByDefault() {
        if ("true".equals(System.getenv("NANODASH_PROTECTED_BY_DEFAULT"))) {
            logger.debug("Found environment variable NANODASH_PROTECTED_BY_DEFAULT with value: {}", true);
            return true;
        }
        logger.debug("Environment variable NANODASH_PROTECTED_BY_DEFAULT not set, using default: {}", protectedByDefault);
        return protectedByDefault;
    }

    /**
     * Set whether new nanopublications are protected by default.
     *
     * @param protectedByDefault true for a private-by-default deployment
     */
    public void setProtectedByDefault(boolean protectedByDefault) {
        this.protectedByDefault = protectedByDefault;
    }

    /**
     * The space this instance is a site for (issue #692), from the {@code NANODASH_SITE_SPACE}
     * environment variable or the preferences file. Setting it switches the instance into site
     * mode (see {@link SiteMode}); unset, the instance is the general Nanodash interface.
     *
     * @return the space IRI, or null when this instance is not a site
     */
    public String getSiteSpace() {
        return firstNonBlank(System.getenv("NANODASH_SITE_SPACE"), siteSpace);
    }

    /**
     * Set the space this instance is a site for.
     *
     * @param siteSpace the space IRI, or null for the general Nanodash interface
     */
    public void setSiteSpace(String siteSpace) {
        this.siteSpace = siteSpace;
    }

    /**
     * The site's name, from {@code NANODASH_SITE_NAME} or the preferences file. Only used in
     * site mode; when unset, the site is named after its space.
     *
     * @return the name, or null to use the space's label
     */
    public String getSiteName() {
        return firstNonBlank(System.getenv("NANODASH_SITE_NAME"), siteName);
    }

    /**
     * Set the site's name.
     *
     * @param siteName the name, or null to use the space's label
     */
    public void setSiteName(String siteName) {
        this.siteName = siteName;
    }

    /**
     * The site's logo, from {@code NANODASH_SITE_LOGO} or the preferences file: an image URL,
     * or a {@code data:} URI. Only used in site mode; when unset, the space's own profile
     * picture serves as the logo, if it has one.
     *
     * @return the image source, or null to use the space's profile picture
     */
    public String getSiteLogo() {
        return firstNonBlank(System.getenv("NANODASH_SITE_LOGO"), siteLogo);
    }

    /**
     * Set the site's logo.
     *
     * @param siteLogo the image source, or null to use the space's profile picture
     */
    public void setSiteLogo(String siteLogo) {
        this.siteLogo = siteLogo;
    }

    /**
     * A stylesheet loaded after Nanodash's own on every page, from {@code NANODASH_SITE_CSS} or
     * the preferences file, so a site can restyle the interface (link colours, say). Only used
     * in site mode.
     *
     * @return the stylesheet URL, or null for none
     */
    public String getSiteCss() {
        return firstNonBlank(System.getenv("NANODASH_SITE_CSS"), siteCss);
    }

    /**
     * How the content security policy of the pages is applied, from
     * {@code NANODASH_CONTENT_SECURITY_POLICY} or the preferences file: "enforce" (the default)
     * has the browser refuse what the policy does not allow, "report" has it only log that in
     * its console, and "off" sends no policy.
     *
     * @return "enforce", "report" or "off"
     */
    public String getContentSecurityPolicy() {
        String s = firstNonBlank(System.getenv("NANODASH_CONTENT_SECURITY_POLICY"), contentSecurityPolicy);
        if (s != null && (s.equals("report") || s.equals("off"))) return s;
        if (s != null && !s.equals("enforce")) {
            logger.warn("Unknown value for the content security policy setting, using \"enforce\": {}", s);
        }
        return "enforce";
    }

    /**
     * Set how the content security policy is applied.
     *
     * @param contentSecurityPolicy "enforce", "report" or "off"
     */
    public void setContentSecurityPolicy(String contentSecurityPolicy) {
        this.contentSecurityPolicy = contentSecurityPolicy;
    }

    /**
     * Set the site's extra stylesheet.
     *
     * @param siteCss the stylesheet URL, or null for none
     */
    public void setSiteCss(String siteCss) {
        this.siteCss = siteCss;
    }

    /**
     * Whether, in site mode, links to what lies outside the site are plain links to the
     * resource itself instead of links into this instance's general pages (issue #692). On
     * unless {@code NANODASH_SITE_EXTERNAL_LINKS} or the preferences file says {@code false}.
     *
     * @return true if outside links leave the site
     */
    public boolean isSiteExternalLinks() {
        String s = System.getenv("NANODASH_SITE_EXTERNAL_LINKS");
        if (s != null && !s.isBlank()) return !"false".equalsIgnoreCase(s.trim());
        return siteExternalLinks == null || siteExternalLinks;
    }

    /**
     * Set whether, in site mode, links to what lies outside the site leave the site.
     *
     * @param siteExternalLinks false to keep such links inside this instance
     */
    public void setSiteExternalLinks(boolean siteExternalLinks) {
        this.siteExternalLinks = siteExternalLinks;
    }

    /**
     * The first of the given values that is set, trimmed, or null when none is.
     */
    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) return value.trim();
        }
        return null;
    }

}
