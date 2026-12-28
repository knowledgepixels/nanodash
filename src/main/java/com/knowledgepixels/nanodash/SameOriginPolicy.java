package com.knowledgepixels.nanodash;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.wicket.protocol.http.IResourceIsolationPolicy;
import org.apache.wicket.request.component.IRequestablePage;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import java.util.Set;

/**
 * Decides whether a request that makes a page do something (a form submission, a click on a
 * link with an action behind it, an Ajax call) comes from a page of this instance. A request
 * that some other site made the browser send, with the user's session cookie attached, is
 * refused: it would act with the user's login, and with the user's key.
 *
 * <p>Requests that merely open a page are not checked, see where the policy is installed in
 * {@link WicketApplication}: other sites link to the pages here, parameters included.</p>
 *
 * <p>The browser says where a request comes from in the {@code Sec-Fetch-Site} header, which
 * a page cannot set or change. This needs no knowledge of the address of this instance, so it
 * works behind a reverse proxy as it is. Where the header is missing (older browsers, and any
 * browser on plain HTTP other than localhost), the {@code Origin} header, or else the
 * {@code Referer}, is compared with the configured website URL and with the {@code Host} the
 * request was sent to. The scheme and port the servlet container sees are not used, as behind
 * a proxy these are the ones of the hop from the proxy.</p>
 */
public class SameOriginPolicy implements IResourceIsolationPolicy {

    // What the Sec-Fetch-Dest header says of a request for a part of a page, as opposed to a
    // page (document, iframe) or a request made by a script (empty).
    private static final Set<String> SUBRESOURCE_DESTINATIONS =
            Set.of("image", "audio", "video", "track", "font", "style", "script", "object", "embed");

    /**
     * {@inheritDoc}
     */
    @Override
    public ResourceIsolationOutcome isRequestAllowed(HttpServletRequest request, IRequestablePage targetPage) {
        // No action here is the address of an image, a script or the like. But content from
        // nanopublications names the addresses of images (in HTML, as profile pictures), and
        // such a request, made from a page of this instance, has the right origin.
        String dest = request.getHeader("Sec-Fetch-Dest");
        if (dest != null && SUBRESOURCE_DESTINATIONS.contains(dest.strip().toLowerCase(Locale.ROOT))) {
            return ResourceIsolationOutcome.DISALLOWED;
        }
        // A request without a Host header was sent to the name the container goes by.
        String host = request.getHeader("Host");
        if (host == null || host.isBlank()) {
            host = request.getServerName() + ":" + request.getServerPort();
        }
        boolean allowed = isAllowed(request.getHeader("Sec-Fetch-Site"), request.getHeader("Origin"),
                request.getHeader("Referer"), host, NanodashPreferences.get().getConfiguredWebsiteUrl());
        return allowed ? ResourceIsolationOutcome.ALLOWED : ResourceIsolationOutcome.DISALLOWED;
    }

    /**
     * Tells whether a request with the given headers comes from this instance.
     *
     * @param secFetchSite the Sec-Fetch-Site header, or null
     * @param origin       the Origin header, or null
     * @param referer      the Referer header, or null
     * @param host         the Host header, or null
     * @param websiteUrl   the configured website URL of this instance, or null
     * @return false if the request was sent from a page of another origin
     */
    static boolean isAllowed(String secFetchSite, String origin, String referer, String host, String websiteUrl) {
        if (secFetchSite != null && !secFetchSite.isBlank()) {
            // "none" is a request the user made directly, as by typing an address. Another
            // host under the same domain ("same-site") is another site for this purpose.
            String site = secFetchSite.strip().toLowerCase(Locale.ROOT);
            return site.equals("same-origin") || site.equals("none");
        }
        String source = (origin == null || origin.isBlank()) ? referer : origin;
        if (source == null || source.isBlank()) {
            // Nothing says where the request comes from, which no current browser leaves a
            // page of another site able to arrange. Refusing these would shut out clients
            // that are not browsers, which have no session of somebody else to misuse.
            return true;
        }
        // An origin that cannot be read includes "null", sent for sandboxed content.
        String sourceOrigin = originOf(source);
        if (sourceOrigin == null) return false;
        if (websiteUrl != null && sourceOrigin.equals(originOf(websiteUrl.strip()))) return true;
        // Also the address the request was actually sent to, for an instance that is reached
        // under a name it is not configured with, such as localhost.
        if (host == null || host.isBlank()) return false;
        String sourceAuthority = sourceOrigin.substring(sourceOrigin.indexOf("://") + 3);
        return sourceAuthority.equals(withoutDefaultPort(host.strip().toLowerCase(Locale.ROOT)));
    }

    /**
     * Gives the origin of a URL: its scheme, host and port, the port left out if it is the
     * default one of the scheme.
     *
     * @param url the URL
     * @return the origin, as scheme://host or scheme://host:port in lower case, or null if
     *         the URL has none
     */
    static String originOf(String url) {
        try {
            URI uri = new URI(url);
            String scheme = uri.getScheme();
            String host = uri.getHost();
            if (scheme == null || host == null) return null;
            scheme = scheme.toLowerCase(Locale.ROOT);
            int port = uri.getPort();
            boolean defaultPort = port == -1 || (scheme.equals("http") && port == 80) || (scheme.equals("https") && port == 443);
            return scheme + "://" + host.toLowerCase(Locale.ROOT) + (defaultPort ? "" : ":" + port);
        } catch (URISyntaxException ex) {
            return null;
        }
    }

    private static String withoutDefaultPort(String host) {
        return host.replaceFirst(":(80|443)$", "");
    }

}
