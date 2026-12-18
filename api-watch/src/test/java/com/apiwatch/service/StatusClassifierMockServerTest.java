
package com.apiwatch.service;

import com.apiwatch.dto.ProbeResult;
import com.apiwatch.security.ApiUrlValidator;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;

class StatusClassifierMockServerTest {

    private MockWebServer mockWebServer;
    private HttpProbeService httpProbeService;
    private StatusClassifier statusClassifier;

    @BeforeEach
    void setUp() throws IOException {

        mockWebServer = new MockWebServer();
        mockWebServer.start();

        ApiUrlValidator validator = mock(ApiUrlValidator.class);

        doNothing().when(validator).validate(anyString());

        httpProbeService = new HttpProbeService(validator);
        statusClassifier = new StatusClassifier();
    }

    @AfterEach
    void tearDown() throws IOException {

        if (mockWebServer != null) {
            mockWebServer.shutdown();
        }
    }

    @Test
    void shouldClassifySuccessfulResponseAsUp() {

        mockWebServer.enqueue(
                new MockResponse()
                        .setResponseCode(200)
                        .setBody("API is working")
        );

        String url = mockWebServer.url("/health").toString();

        ProbeResult result = httpProbeService.sendGetRequest(url);

        assertEquals(
                200,
                result.getStatusCode(),
                "Probe error: " + result.getErrorType()
                        + " - " + result.getErrorMessage()
        );

        assertEquals(
                StatusClassifier.Status.UP,
                statusClassifier.classify(result, 500)
        );
    }

    @Test
    void shouldClassifyServerErrorAsDown() {

        mockWebServer.enqueue(
                new MockResponse()
                        .setResponseCode(500)
                        .setBody("Internal Server Error")
        );

        String url = mockWebServer.url("/health").toString();

        ProbeResult result = httpProbeService.sendGetRequest(url);

        assertEquals(
                500,
                result.getStatusCode(),
                "Probe error: " + result.getErrorType()
                        + " - " + result.getErrorMessage()
        );

        assertEquals(
                StatusClassifier.Status.DOWN,
                statusClassifier.classify(result, 500)
        );
    }

    @Test
    void shouldClassifySlowSuccessfulResponseAsSlow() {

        mockWebServer.enqueue(
                new MockResponse()
                        .setResponseCode(200)
                        .setBody("Slow API response")
                        .setBodyDelay(300, TimeUnit.MILLISECONDS)
        );

        String url = mockWebServer.url("/health").toString();

        ProbeResult result = httpProbeService.sendGetRequest(url);

        assertEquals(
                200,
                result.getStatusCode(),
                "Probe error: " + result.getErrorType()
                        + " - " + result.getErrorMessage()
        );

        assertEquals(
                StatusClassifier.Status.SLOW,
                statusClassifier.classify(result, 100)
        );
    }

    @Test
    void shouldCaptureResponseTimeAndBodySize() {

        mockWebServer.enqueue(
                new MockResponse()
                        .setResponseCode(200)
                        .setBody("API Watch Test")
        );

        String url = mockWebServer.url("/health").toString();

        ProbeResult result = httpProbeService.sendGetRequest(url);

        assertEquals(
                200,
                result.getStatusCode(),
                "Probe error: " + result.getErrorType()
                        + " - " + result.getErrorMessage()
        );

        assertEquals(
                "API Watch Test".length(),
                result.getResponseSizeBytes()
        );

        assertNull(result.getErrorType());
        assertNull(result.getErrorMessage());

        assertEquals(
                StatusClassifier.Status.UP,
                statusClassifier.classify(result, 500)
        );
    }
}




