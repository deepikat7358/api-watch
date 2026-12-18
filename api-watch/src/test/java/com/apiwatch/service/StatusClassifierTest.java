
package com.apiwatch.service;

import com.apiwatch.dto.ProbeResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StatusClassifierTest {

    private StatusClassifier classifier;

    @BeforeEach
    void setUp() {
        classifier = new StatusClassifier();
    }

    @Test
    void shouldReturnUpForSuccessfulResponse() {
        ProbeResult result = new ProbeResult(
                200, 100, 500, null, null
        );

        assertEquals(
                StatusClassifier.Status.UP,
                classifier.classify(result, 500)
        );
    }

    @Test
    void shouldReturnUpForRedirectResponse() {
        ProbeResult result = new ProbeResult(
                301, 100, 500, null, null
        );

        assertEquals(
                StatusClassifier.Status.UP,
                classifier.classify(result, 500)
        );
    }

    @Test
    void shouldReturnDownForClientError() {
        ProbeResult result = new ProbeResult(
                400, 100, 500, null, null
        );

        assertEquals(
                StatusClassifier.Status.DOWN,
                classifier.classify(result, 500)
        );
    }

    @Test
    void shouldReturnDownForServerError() {
        ProbeResult result = new ProbeResult(
                500, 100, 500, null, null
        );

        assertEquals(
                StatusClassifier.Status.DOWN,
                classifier.classify(result, 500)
        );
    }

    @Test
    void shouldReturnSlowWhenResponseTimeExceedsThreshold() {
        ProbeResult result = new ProbeResult(
                200, 501, 500, null, null
        );

        assertEquals(
                StatusClassifier.Status.SLOW,
                classifier.classify(result, 500)
        );
    }

    @Test
    void shouldReturnUpWhenResponseTimeEqualsThreshold() {
        ProbeResult result = new ProbeResult(
                200, 500, 500, null, null
        );

        assertEquals(
                StatusClassifier.Status.UP,
                classifier.classify(result, 500)
        );
    }

    @Test
    void shouldReturnDownForTimeoutError() {
        ProbeResult result = new ProbeResult(
                null, 10000, 0, "TIMEOUT", "Request timed out"
        );

        assertEquals(
                StatusClassifier.Status.DOWN,
                classifier.classify(result, 500)
        );
    }

    @Test
    void shouldReturnDownForConnectionError() {
        ProbeResult result = new ProbeResult(
                null, 0, 0, "CONNECTION_ERROR", "Connection failed"
        );

        assertEquals(
                StatusClassifier.Status.DOWN,
                classifier.classify(result, 500)
        );
    }

    @Test
    void shouldReturnDownForResponseTooLargeError() {
        ProbeResult result = new ProbeResult(
                null, 100, 0, "RESPONSE_TOO_LARGE", "Response too large"
        );

        assertEquals(
                StatusClassifier.Status.DOWN,
                classifier.classify(result, 500)
        );
    }

    @Test
    void shouldReturnDownForNullResult() {
        assertEquals(
                StatusClassifier.Status.DOWN,
                classifier.classify(null, 500)
        );
    }

    @Test
    void shouldThrowExceptionForNegativeThreshold() {
        ProbeResult result = new ProbeResult(
                200, 100, 500, null, null
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> classifier.classify(result, -1)
        );
    }
}

