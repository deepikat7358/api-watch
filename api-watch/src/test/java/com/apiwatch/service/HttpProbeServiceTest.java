
package com.apiwatch.service;

import com.apiwatch.dto.ProbeResult;
import com.apiwatch.security.ApiUrlValidator;
import com.sun.net.httpserver.HttpServer;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

class HttpProbeServiceTest {

    private HttpServer server;
    private HttpProbeService httpProbeService;
    private ApiUrlValidator apiUrlValidator;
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

        server.createContext("/redirect", exchange -> {

            exchange.getResponseHeaders()
                    .set("Location", "/test");

            exchange.sendResponseHeaders(302, -1);
            exchange.close();
        });

        server.createContext("/large", exchange -> {

            byte[] responseBody = new byte[1024 * 1024 + 1];

            exchange.sendResponseHeaders(
                    200, responseBody.length);

            exchange.getResponseBody().write(responseBody);
            exchange.close();
        });

        server.createContext("/slow", exchange -> {

            try {

                Thread.sleep(1000);

                exchange.sendResponseHeaders(200, -1);
                exchange.close();

            } catch (InterruptedException exception) {

                Thread.currentThread().interrupt();

            } catch (IOException exception) {

                exchange.close();
            }
        });

        server.start();

        testUrl = "http://127.0.0.1:"
                + server.getAddress().getPort()
                + "/test";

        apiUrlValidator = mock(ApiUrlValidator.class);

        doNothing().when(apiUrlValidator).validate(testUrl);

        httpProbeService =
                new HttpProbeService(apiUrlValidator);
    }

    @AfterEach
    void tearDown() {

        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void shouldReturnStatusCodeForGetRequest() {

        ProbeResult result =
                httpProbeService.sendGetRequest(testUrl);

        assertEquals(200, result.getStatusCode());
        assertNull(result.getErrorType());
    }

    @Test
    void shouldReturnStatusCodeForHeadRequest() {

        ProbeResult result =
                httpProbeService.sendHeadRequest(testUrl);

        assertEquals(200, result.getStatusCode());
        assertNull(result.getErrorType());
    }

    @Test
    void shouldHandleConnectionError() {

        String unavailableUrl =
                "http://127.0.0.1:1/test";

        doNothing().when(apiUrlValidator)
                .validate(unavailableUrl);

        ProbeResult result =
                httpProbeService.sendGetRequest(unavailableUrl);

        assertNull(result.getStatusCode());
        assertEquals(
                "CONNECTION_ERROR",
                result.getErrorType()
        );
    }

    @Test
    void shouldHandleRequestTimeout() {

        String slowUrl = testUrl.replace(
                "/test", "/slow");

        doNothing().when(apiUrlValidator)
                .validate(slowUrl);

        HttpProbeService timeoutService =
                new HttpProbeService(
                        apiUrlValidator,
                        Duration.ofMillis(200)
                );

        ProbeResult result =
                timeoutService.sendGetRequest(slowUrl);

        assertNull(result.getStatusCode());
        assertEquals("TIMEOUT", result.getErrorType());
    }

    @Test
    void shouldNotFollowRedirects() {

        String redirectUrl = testUrl.replace(
                "/test", "/redirect");

        doNothing().when(apiUrlValidator)
                .validate(redirectUrl);

        ProbeResult result =
                httpProbeService.sendGetRequest(redirectUrl);

        assertEquals(302, result.getStatusCode());
        assertNull(result.getErrorType());
    }

    @Test
    void shouldRejectResponseLargerThanOneMb() {

        String largeUrl = testUrl.replace(
                "/test", "/large");

        doNothing().when(apiUrlValidator)
                .validate(largeUrl);

        ProbeResult result =
                httpProbeService.sendGetRequest(largeUrl);

        assertNull(result.getStatusCode());
        assertEquals(
                "RESPONSE_TOO_LARGE",
                result.getErrorType()
        );
    }

    @Test
    void shouldMeasureResponseTime() {

        ProbeResult result =
                httpProbeService.sendGetRequest(testUrl);

        assertNotNull(result.getStatusCode());
        assertEquals(200, result.getStatusCode());

        // Response time must be zero or greater.
        org.junit.jupiter.api.Assertions.assertTrue(
                result.getResponseTimeMs() >= 0
        );
    }

    @Test
    void shouldRevalidateUrlBeforeProbe() {

        httpProbeService.sendGetRequest(testUrl);

        verify(apiUrlValidator).validate(testUrl);
    }

    @Test
    void shouldRejectUnsafeUrlBeforeSendingRequest() {

        String unsafeUrl = "http://localhost:8080/test";

        doThrow(new ResponseStatusException(
                org.springframework.http.HttpStatus.BAD_REQUEST,
                "Unsafe URL"
        )).when(apiUrlValidator).validate(unsafeUrl);

        assertThrows(
                ResponseStatusException.class,
                () -> httpProbeService.sendGetRequest(unsafeUrl)
        );
    }
}

