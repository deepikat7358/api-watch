
package com.apiwatch.service;

import com.apiwatch.dto.ProbeResult;
import com.apiwatch.entity.HealthCheck;
import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.repository.HealthCheckRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class HealthCheckService {

    private final HealthCheckRepository healthCheckRepository;
    private final StatusClassifier statusClassifier;

    public HealthCheckService(
            HealthCheckRepository healthCheckRepository,
            StatusClassifier statusClassifier) {

        this.healthCheckRepository = healthCheckRepository;
        this.statusClassifier = statusClassifier;
    }

    @Transactional
    public HealthCheck saveResult(
            MonitoredApi monitoredApi,
            ProbeResult probeResult) {

        if (monitoredApi == null) {
            throw new IllegalArgumentException(
                    "Monitored API cannot be null"
            );
        }

        if (probeResult == null) {
            throw new IllegalArgumentException(
                    "Probe result cannot be null"
            );
        }

        StatusClassifier.Status status =
                statusClassifier.classify(
                        probeResult,
                        monitoredApi.getSlowThresholdMs()
                );

        LocalDateTime checkedAt = LocalDateTime.now();

        HealthCheck healthCheck = new HealthCheck();

        healthCheck.setMonitoredApi(monitoredApi);
        healthCheck.setStatus(status.name());
        healthCheck.setHttpStatusCode(
                probeResult.getStatusCode()
        );
        healthCheck.setResponseTimeMs(
                probeResult.getResponseTimeMs()
        );
        healthCheck.setErrorType(
                probeResult.getErrorType()
        );
        healthCheck.setErrorMessage(
                probeResult.getErrorMessage()
        );
        healthCheck.setCheckedAt(checkedAt);

        HealthCheck savedHealthCheck =
                healthCheckRepository.save(healthCheck);

        // Update current API status
        monitoredApi.setCurrentStatus(status.name());

        // Update last checked time
        monitoredApi.setLastCheckedAt(checkedAt);

        // Calculate next scheduled check time
        if (monitoredApi.getIntervalSeconds() == null
                || monitoredApi.getIntervalSeconds() <= 0) {

            throw new IllegalStateException(
                    "API monitoring interval must be greater than zero"
            );
        }

        LocalDateTime nextCheckAt =
                checkedAt.plusSeconds(
                        monitoredApi.getIntervalSeconds().longValue()
                );

        monitoredApi.setNextCheckAt(nextCheckAt);

        return savedHealthCheck;
    }
}


