package com.knowledgepixels.nanodash.lookup;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * A template names the lookup APIs of its fields, and the server calls them. A template is
 * whatever somebody published, so an API address that leads to the server itself or to its
 * network is not called: see {@link com.knowledgepixels.nanodash.UrlGuard}. The service that
 * must not be reached is played here by a server on this machine.
 */
class JsonLookupApiGuardTest {

    // Resolves to this machine where the resolver follows RFC 6761, as systemd's does.
    private static final String LOOPBACK_NAME = "lookup-guard-test.localhost";

    private HttpServer server;
    private final AtomicInteger requests = new AtomicInteger();

    private void startServer(InetAddress address) throws IOException {
        server = HttpServer.create(new InetSocketAddress(address, 0), 0);
        server.createContext("/", exchange -> {
            requests.incrementAndGet();
            byte[] body = "{\"internal\":\"data\"}".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
    }

    @BeforeEach
    void setUp() {
        requests.set(0);
    }

    @AfterEach
    void tearDown() {
        if (server != null) server.stop(0);
    }

    private static void lookUp(String apiUrl) throws Exception {
        LookupApiRegistry.forUrl(apiUrl).lookUp(apiUrl, "term", new HashMap<>(), new ArrayList<>());
    }

    @Test
    void anApiAtALoopbackAddressIsNotCalled() throws Exception {
        startServer(InetAddress.getLoopbackAddress());
        String apiUrl = "http://127.0.0.1:" + server.getAddress().getPort() + "/lookup?q=";
        IOException ex = assertThrows(IOException.class, () -> lookUp(apiUrl));
        assertTrue(ex.getMessage().contains("127.0.0.1"), ex.getMessage());
        assertEquals(0, requests.get());
    }

    @Test
    void anApiUnderASingleLabelNameIsNotCalled() throws Exception {
        startServer(InetAddress.getLoopbackAddress());
        assertThrows(IOException.class, () -> lookUp("http://localhost:" + server.getAddress().getPort() + "/lookup?q="));
        assertEquals(0, requests.get());
    }

    /**
     * A name says nothing about where it leads, so the address is checked when the connection
     * is made: this is also what covers a redirect, and a name that changes its address.
     */
    @Test
    void anApiWhoseNameLeadsToThisMachineIsNotCalled() throws Exception {
        InetAddress address;
        try {
            address = InetAddress.getByName(LOOPBACK_NAME);
        } catch (UnknownHostException ex) {
            address = null;
        }
        assumeTrue(address != null && address.isLoopbackAddress(), LOOPBACK_NAME + " does not resolve to this machine here");
        startServer(address);
        String apiUrl = "http://" + LOOPBACK_NAME + ":" + server.getAddress().getPort() + "/lookup?q=";
        assertThrows(IOException.class, () -> lookUp(apiUrl));
        assertEquals(0, requests.get());
    }

}
