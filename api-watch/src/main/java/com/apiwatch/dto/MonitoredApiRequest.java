
package com.apiwatch.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class MonitoredApiRequest {

    @NotBlank(message = "API name is required")
    @Size(max = 150, message = "API name cannot exceed 150 characters")
    private String name;

    @NotBlank(message = "API URL is required")
    @Size(max = 2048, message = "API URL cannot exceed 2048 characters")
    private String url;

    @NotBlank(message = "HTTP method is required")
    @Pattern(
        regexp = "GET|POST|PUT|PATCH|DELETE",
        message = "HTTP method must be GET, POST, PUT, PATCH or DELETE"
    )
    private String httpMethod;

    @NotNull(message = "Monitoring interval is required")
    @Min(value = 30, message = "Monitoring interval must be at least 30 seconds")
    private Integer intervalSeconds;

    @NotNull(message = "Timeout is required")
    @Min(value = 1000, message = "Timeout must be at least 1000 milliseconds")
    @Max(value = 30000, message = "Timeout cannot exceed 30000 milliseconds")
    private Integer timeoutMs;

    @NotNull(message = "Slow threshold is required")
    @Min(value = 1, message = "Slow threshold must be at least 1 millisecond")
    @Max(value = 30000, message = "Slow threshold cannot exceed 30000 milliseconds")
    private Integer slowThresholdMs;

    public MonitoredApiRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getHttpMethod() {
        return httpMethod;
    }

    public void setHttpMethod(String httpMethod) {
        this.httpMethod = httpMethod;
    }

    public Integer getIntervalSeconds() {
        return intervalSeconds;
    }

    public void setIntervalSeconds(Integer intervalSeconds) {
        this.intervalSeconds = intervalSeconds;
    }

    public Integer getTimeoutMs() {
        return timeoutMs;
    }

    public void setTimeoutMs(Integer timeoutMs) {
        this.timeoutMs = timeoutMs;
    }

    public Integer getSlowThresholdMs() {
        return slowThresholdMs;
    }

    public void setSlowThresholdMs(Integer slowThresholdMs) {
        this.slowThresholdMs = slowThresholdMs;
    }
}

