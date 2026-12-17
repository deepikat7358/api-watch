
package com.apiwatch.service;

import com.apiwatch.dto.ProbeResult;
import com.apiwatch.security.ApiUrlValidator;

import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class HttpProbeService {

    private static final Duration CONNECT_TIMEOUT =
            Duration.ofSeconds(5);

    private static final Duration REQUEST_TIMEOUT =
            Duration.ofSeconds(10);

    private static final int MAX_RESPONSE_SIZE =
            1024 * 1024;

    private final HttpClient httpClient;
    private final ApiUrlValidator apiUrlValidator;
    private final Duration requestTimeout;

    @Autowired
    public HttpProbeService(ApiUrlValidator apiUrlValidator) {
        this(apiUrlValidator, REQUEST_TIMEOUT);
    }

    HttpProbeService(
            ApiUrlValidator apiUrlValidator,
            Duration requestTimeout) {

        this.apiUrlValidator = apiUrlValidator;
        this.requestTimeout = requestTimeout;

        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(CONNECT_TIMEOUT)
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }

    public ProbeResult sendGetRequest(String url) {
        return executeRequest(url, "GET");
    }

    public ProbeResult sendHeadRequest(String url) {
        return executeRequest(url, "HEAD");
    }

    private ProbeResult executeRequest(
            String url,
            String method) {

        long startTime = System.nanoTime();

        LimitedBodyHandler bodyHandler =
                new LimitedBodyHandler(MAX_RESPONSE_SIZE);

        try {

            // Revalidate URL immediately before every probe.
            apiUrlValidator.validate(url);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(requestTimeout)
                    .method(
                            method,
                            HttpRequest.BodyPublishers.noBody()
                    )
                    .build();

            HttpResponse<byte[]> response = httpClient.send(
                    request,
                    bodyHandler
            );

            long responseTimeMs = getElapsedTime(startTime);

            return new ProbeResult(
                    response.statusCode(),
                    responseTimeMs,
                    response.body().length,
                    null,
                    null
            );

        } catch (ResponseStatusException exception) {

            throw exception;

        } catch (HttpTimeoutException exception) {

            return createErrorResult(
                    startTime,
                    "TIMEOUT",
                    "HTTP request timed out"
            );

        } catch (IOException exception) {

            if (bodyHandler.isResponseTooLarge()) {

                return createErrorResult(
                        startTime,
                        "RESPONSE_TOO_LARGE",
                        "Response exceeded the maximum allowed size"
                );
            }

            Throwable cause = findRelevantCause(exception);

            if (cause instanceof HttpTimeoutException) {

                return createErrorResult(
                        startTime,
                        "TIMEOUT",
                        "HTTP request timed out"
                );
            }

            if (cause instanceof ConnectException) {

                return createErrorResult(
                        startTime,
                        "CONNECTION_ERROR",
                        "Unable to connect to the target API"
                );
            }

            return createErrorResult(
                    startTime,
                    "CONNECTION_ERROR",
                    "HTTP communication failed"
            );

        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();

            return createErrorResult(
                    startTime,
                    "INTERRUPTED",
                    "HTTP request was interrupted"
            );

        } catch (RuntimeException exception) {

            return createErrorResult(
                    startTime,
                    "OTHER",
                    "Invalid URL or probe failed"
            );
        }
    }

    private Throwable findRelevantCause(Throwable exception) {

        Throwable current = exception;

        while (current != null) {

            if (current instanceof HttpTimeoutException
                    || current instanceof ConnectException) {

                return current;
            }

            current = current.getCause();
        }

        return exception;
    }

    private long getElapsedTime(long startTime) {

        return (System.nanoTime() - startTime) / 1_000_000;
    }

    private ProbeResult createErrorResult(
            long startTime,
            String errorType,
            String errorMessage) {

        return new ProbeResult(
                null,
                getElapsedTime(startTime),
                0,
                errorType,
                errorMessage
        );
    }
}





