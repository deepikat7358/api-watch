
package com.apiwatch.dto;

public class ProbeResult {

    private final Integer statusCode;
    private final long responseTimeMs;
    private final long responseSizeBytes;
    private final String errorType;
    private final String errorMessage;

    public ProbeResult(
            Integer statusCode,
            long responseTimeMs,
            long responseSizeBytes,
            String errorType,
            String errorMessage) {

        this.statusCode = statusCode;
        this.responseTimeMs = responseTimeMs;
        this.responseSizeBytes = responseSizeBytes;
        this.errorType = errorType;
        this.errorMessage = errorMessage;
    }

    public Integer getStatusCode() {
        return statusCode;
    }

    public long getResponseTimeMs() {
        return responseTimeMs;
    }

    public long getResponseSizeBytes() {
        return responseSizeBytes;
    }

    public String getErrorType() {
        return errorType;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isSuccessful() {
        return statusCode != null
                && statusCode >= 200
                && statusCode < 400
                && errorType == null;
    }
}

