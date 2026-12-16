
package com.apiwatch.dto;

import com.apiwatch.entity.MonitoredApi;
import java.time.LocalDateTime;

public class MonitoredApiResponse {

    private Long id;
    private Long projectId;
    private String name;
    private String url;
    private String httpMethod;
    private Integer intervalSeconds;
    private Integer timeoutMs;
    private Integer slowThresholdMs;
    private Boolean isActive;
    private String currentStatus;
    private LocalDateTime lastCheckedAt;
    private LocalDateTime nextCheckAt;

    public MonitoredApiResponse(MonitoredApi api) {
        this.id = api.getId();
        this.projectId = api.getProject().getId();
        this.name = api.getName();
        this.url = api.getUrl();
        this.httpMethod = api.getHttpMethod();
        this.intervalSeconds = api.getIntervalSeconds();
        this.timeoutMs = api.getTimeoutMs();
        this.slowThresholdMs = api.getSlowThresholdMs();
        this.isActive = api.getIsActive();
        this.currentStatus = api.getCurrentStatus();
        this.lastCheckedAt = api.getLastCheckedAt();
        this.nextCheckAt = api.getNextCheckAt();
    }

    public Long getId() {
        return id;
    }

    public Long getProjectId() {
        return projectId;
    }

    public String getName() {
        return name;
    }

    public String getUrl() {
        return url;
    }

    public String getHttpMethod() {
        return httpMethod;
    }

    public Integer getIntervalSeconds() {
        return intervalSeconds;
    }

    public Integer getTimeoutMs() {
        return timeoutMs;
    }

    public Integer getSlowThresholdMs() {
        return slowThresholdMs;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public String getCurrentStatus() {
        return currentStatus;
    }

    public LocalDateTime getLastCheckedAt() {
        return lastCheckedAt;
    }

    public LocalDateTime getNextCheckAt() {
        return nextCheckAt;
    }
}

