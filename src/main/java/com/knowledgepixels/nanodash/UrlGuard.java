package com.knowledgepixels.nanodash;

import com.google.common.net.InetAddresses;
import org.apache.http.conn.DnsResolver;
import org.apache.http.impl.conn.SystemDefaultDnsResolver;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * The guard for every request this server makes to a URL it has read from data: a
 * nanopublication (a template's lookup API, say) or a request parameter. Anyone can publish a
 * nanopublication, so such a URL is chosen by whoever wants it fetched, and the server sits on
 * a network with services that trust whatever reaches them. Only public web addresses are
 * fetched: http(s), and no host that is, or resolves to, a loopback, private, link-local or
 * otherwise non-public address.
 *
 * <p>The check is in two parts, to be used together. {@link #check(String)} looks at the URL
 * itself, without resolving anything. {@link #DNS_RESOLVER} is given to the HTTP client and
 * looks at the addresses a host name resolves to at the moment of connecting, which covers
 * redirect targets as well and leaves no gap between checking a name and connecting to it.</p>
 */
public final class UrlGuard {

    private UrlGuard() {
    }  // no instances allowed

    /**
     * Resolves host names for an HTTP client, refusing those with an address that is not
     * public. The client asks it for every connection it opens, so the hosts it is redirected
     * to are checked like the first one.
     */
    public static final DnsResolver DNS_RESOLVER = UrlGuard::resolvePublic;

    /**
     * Checks a URL that comes from data before it is fetched: it has to be an http(s) URL of
     * a host with a domain name, or with a public IP address. A name without a dot is refused,
     * as these are the names of the services on the server's own network.
     *
     * @param url the URL to check
     * @return the URL as a URI, to make the request with
     * @throws IOException if the URL must not be fetched
     */
    public static URI check(String url) throws IOException {
        URI uri;
        try {
            uri = new URI(url);
        } catch (URISyntaxException ex) {
            throw refused(url, "not a valid URL");
        }
        String scheme = uri.getScheme();
        if (scheme == null || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))) {
            throw refused(url, "not an http(s) URL");
        }
        String host = uri.getHost();
        if (host == null || host.isEmpty()) {
            throw refused(url, "no host");
        }
        if (host.startsWith("[") && host.endsWith("]")) {
            host = host.substring(1, host.length() - 1);
        }
        if (InetAddresses.isInetAddress(host)) {
            if (!isPublicAddress(InetAddresses.forString(host))) {
                throw refused(url, "not a public address");
            }
        } else if (isSingleLabel(host)) {
            throw refused(url, "not a public host name");
        }
        return uri;
    }

    private static IOException refused(String url, String reason) {
        return new IOException("Refused to fetch " + url + ": " + reason);
    }

    private static boolean isSingleLabel(String host) {
        String name = host.endsWith(".") ? host.substring(0, host.length() - 1) : host;
        return !name.contains(".");
    }

    private static InetAddress[] resolvePublic(String host) throws UnknownHostException {
        if (!host.contains(":") && isSingleLabel(host)) {
            throw new UnknownHostException("Refused to connect to " + host + ": not a public host name");
        }
        InetAddress[] addresses = SystemDefaultDnsResolver.INSTANCE.resolve(host);
        for (InetAddress address : addresses) {
            if (!isPublicAddress(address)) {
                throw new UnknownHostException("Refused to connect to " + host + ": not a public address");
            }
        }
        return addresses;
    }

    /**
     * Tells whether an address is one on the public internet, as opposed to this machine, its
     * own or another private network, or a range set aside for some other purpose.
     *
     * @param address the address to check
     * @return true if the address is public
     */
    public static boolean isPublicAddress(InetAddress address) {
        if (address.isAnyLocalAddress() || address.isLoopbackAddress() || address.isLinkLocalAddress()
                || address.isSiteLocalAddress() || address.isMulticastAddress()) {
            return false;
        }
        byte[] b = address.getAddress();
        if (address instanceof Inet4Address) {
            int first = b[0] & 0xff;
            int second = b[1] & 0xff;
            if (first == 0) return false;  // 0.0.0.0/8, "this network"
            if (first == 100 && second >= 64 && second <= 127) return false;  // 100.64.0.0/10, carrier-grade NAT
            if (first == 192 && second == 0 && (b[2] & 0xff) == 0) return false;  // 192.0.0.0/24, protocol assignments
            if (first == 198 && (second == 18 || second == 19)) return false;  // 198.18.0.0/15, benchmarking
            if (first >= 240) return false;  // 240.0.0.0/4, reserved, and broadcast
            return true;
        }
        if (address instanceof Inet6Address) {
            if ((b[0] & 0xfe) == 0xfc) return false;  // fc00::/7, unique local
            // The forms that carry an IPv4 address are as public as that address is.
            if (isAllZero(b, 0, 12)) return isPublicAddress(ipv4(b, 12));  // ::a.b.c.d, IPv4-compatible
            if (startsWith(b, 0x00, 0x64, 0xff, 0x9b) && isAllZero(b, 4, 12)) return isPublicAddress(ipv4(b, 12));  // 64:ff9b::/96, NAT64
            if (startsWith(b, 0x20, 0x02)) return isPublicAddress(ipv4(b, 2));  // 2002::/16, 6to4
        }
        return true;
    }

    private static boolean isAllZero(byte[] b, int from, int to) {
        for (int i = from; i < to; i++) {
            if (b[i] != 0) return false;
        }
        return true;
    }

    private static boolean startsWith(byte[] b, int... prefix) {
        for (int i = 0; i < prefix.length; i++) {
            if ((b[i] & 0xff) != prefix[i]) return false;
        }
        return true;
    }

    private static InetAddress ipv4(byte[] b, int offset) {
        try {
            return InetAddress.getByAddress(Arrays.copyOfRange(b, offset, offset + 4));
        } catch (UnknownHostException ex) {
            // Not reached: thrown only for an address of the wrong length.
            throw new IllegalStateException(ex);
        }
    }

    /**
     * Reads a response body as text, up to a limit, so that an answer of any size cannot be
     * made to fill the memory.
     *
     * @param in       the stream to read
     * @param maxBytes the most bytes to accept
     * @return the content of the stream, as UTF-8 text
     * @throws IOException if the stream cannot be read, or holds more than the limit
     */
    public static String readLimited(InputStream in, int maxBytes) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int total = 0;
        int n;
        while ((n = in.read(buffer)) != -1) {
            total += n;
            if (total > maxBytes) {
                throw new IOException("Response is larger than the " + maxBytes + " bytes accepted");
            }
            out.write(buffer, 0, n);
        }
        return out.toString(StandardCharsets.UTF_8);
    }

}
