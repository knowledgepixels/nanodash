package com.knowledgepixels.nanodash;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The guard for the requests the server makes to URLs it reads from nanopublications. No test
 * here resolves a public name: the addresses are given as such, or are names the machine
 * knows by itself.
 */
class UrlGuardTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "https://www.ebi.ac.uk/ols/api/select?q=test",
            "http://example.org/lookup?q=test",
            "https://example.org:8443/lookup",
            "https://93.184.216.34/lookup",
            "https://[2606:2800:220:1:248:1893:25c8:1946]/lookup"})
    void publicWebAddressesPass(String url) throws IOException {
        assertEquals(url, UrlGuard.check(url).toString());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            // not the web
            "file:///etc/passwd", "ftp://example.org/x", "gopher://example.org/", "jar:http://example.org/x!/", "example.org/lookup",
            // the names of the services on the server's own network, and the machine itself
            "http://rdf4j:8080/rdf4j-server/repositories", "http://mongodb:27017/", "http://query:9393/", "http://localhost:9393/",
            "http://localhost./", "http://2130706433/",
            // addresses that are not public
            "http://127.0.0.1:9393/", "http://127.8.9.10/", "http://0.0.0.0/", "http://10.1.2.3/", "http://172.16.0.5/",
            "http://172.31.255.255/", "http://192.168.1.1/", "http://169.254.169.254/latest/meta-data/", "http://100.64.0.1/",
            "http://100.127.255.255/", "http://192.0.0.8/", "http://198.18.0.1/", "http://240.0.0.1/", "http://255.255.255.255/",
            "http://224.0.0.1/", "http://[::1]/", "http://[::]/", "http://[fe80::1]/", "http://[fc00::1]/", "http://[fd12:3456::1]/",
            "http://[::ffff:127.0.0.1]/", "http://[::ffff:10.0.0.1]/", "http://[::127.0.0.1]/", "http://[64:ff9b::7f00:1]/",
            "http://[2002:7f00:1::1]/", "http://[2002:c0a8:101::1]/",
            // not a URL
            "http://", "http:///path", "http://exa mple.org/", ""})
    void everythingElseIsRefused(String url) {
        assertThrows(IOException.class, () -> UrlGuard.check(url));
    }

    @Test
    void publicAddressesAreToldApart() throws Exception {
        assertTrue(UrlGuard.isPublicAddress(InetAddress.getByName("93.184.216.34")));
        assertTrue(UrlGuard.isPublicAddress(InetAddress.getByName("172.32.0.1")));
        assertTrue(UrlGuard.isPublicAddress(InetAddress.getByName("100.63.255.255")));
        assertTrue(UrlGuard.isPublicAddress(InetAddress.getByName("100.128.0.1")));
        assertTrue(UrlGuard.isPublicAddress(InetAddress.getByName("2606:2800:220:1:248:1893:25c8:1946")));
        // NAT64 and 6to4 addresses stand for an IPv4 address, and are as public as that is.
        assertTrue(UrlGuard.isPublicAddress(InetAddress.getByName("64:ff9b::5db8:d822")));
        assertFalse(UrlGuard.isPublicAddress(InetAddress.getByName("64:ff9b::a00:1")));
        assertFalse(UrlGuard.isPublicAddress(InetAddress.getByName("172.20.0.3")));
    }

    /**
     * The resolver is what the HTTP client asks before every connection, the ones it is
     * redirected to included, so a name that leads to this machine or its network is refused
     * however the request came to ask for it.
     */
    @ParameterizedTest
    @ValueSource(strings = {"localhost", "127.0.0.1", "127.1", "::1", "10.0.0.7", "169.254.169.254", "rdf4j", "mongodb"})
    void theResolverRefusesWhatIsNotPublic(String host) {
        assertThrows(UnknownHostException.class, () -> UrlGuard.DNS_RESOLVER.resolve(host));
    }

    @Test
    void theResolverGivesPublicAddresses() throws Exception {
        InetAddress[] addresses = UrlGuard.DNS_RESOLVER.resolve("93.184.216.34");
        assertEquals(1, addresses.length);
        assertEquals("93.184.216.34", addresses[0].getHostAddress());
    }

    @Test
    void aResponseIsReadUpToTheLimit() throws Exception {
        byte[] content = "0123456789".getBytes(StandardCharsets.UTF_8);
        assertEquals("0123456789", UrlGuard.readLimited(new ByteArrayInputStream(content), 10));
        assertThrows(IOException.class, () -> UrlGuard.readLimited(new ByteArrayInputStream(content), 9));
    }

}
