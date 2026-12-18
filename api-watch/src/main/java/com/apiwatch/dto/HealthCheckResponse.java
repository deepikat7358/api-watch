package com.apiwatch.dto;

import com.apiwatch.entity.HealthCheck;
import java.time.LocalDateTime;

public class HealthCheckResponse {

    private Long id;
    private Long monitoredApiId;
    private String status;
    private Integer httpStatusCode;
    private Long responseTimeMs;
    private String errorType;
    private String errorMessage;
    private LocalDateTime checkedAt;

    public HealthCheckResponse(HealthCheck healthCheck) {
        this.id = healthCheck.getId();
        this.monitoredApiId = healthCheck.getMonitoredApi().getId();
        this.status = healthCheck.getStatus();
        this.httpStatusCode = healthCheck.getHttpStatusCode();
        this.responseTimeMs = healthCheck.getResponseTimeMs();
        this.errorType = healthCheck.getErrorType();
        this.errorMessage = healthCheck.getErrorMessage();
        this.checkedAt = healthCheck.getCheckedAt();
    }

    public Long getId() {
        return id;
    }

    public Long getMonitoredApiId() {
        return monitoredApiId;
    }

    public String getStatus() {
        return status;
    }

    public Integer getHttpStatusCode() {
        return httpStatusCode;
    }

    public Long getResponseTimeMs() {
        return responseTimeMs;
    }

    public String getErrorType() {
        return errorType;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public LocalDateTime getCheckedAt() {
        return checkedAt;
    }
}
