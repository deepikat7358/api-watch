
package com.apiwatch.service;

import com.sun.net.httpserver.HttpServer;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HttpProbeServiceTest {

    private HttpServer server;
    private HttpProbeService httpProbeService;
    private String testUrl;

    @BeforeEach
    void setUp() throws IOException {

        server = HttpServer.create(
                new InetSocketAddress("127.0.0.1", 0), 0);

        server.createContext("/test", exchange -> {

            exchange.getResponseHeaders()
                    .set("Content-Type", "text/plain");

            exchange.sendResponseHeaders(200, -1);
            exchange.close();
        });

        server.start();

        testUrl = "http://127.0.0.1:"
                + server.getAddress().getPort()
                + "/test";

        httpProbeService = new HttpProbeService();
    }

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void shouldReturnStatusCodeForGetRequest()
            throws IOException, InterruptedException {

        int statusCode =
                httpProbeService.sendGetRequest(testUrl);

        assertEquals(200, statusCode);
    }

    @Test
    void shouldReturnStatusCodeForHeadRequest()
            throws IOException, InterruptedException {

        int statusCode =
                httpProbeService.sendHeadRequest(testUrl);

        assertEquals(200, statusCode);
    }
}
