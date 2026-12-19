
package com.apiwatch.service;

import com.apiwatch.dto.ProbeResult;
import com.apiwatch.dto.HealthCheckResponse;
import com.apiwatch.entity.HealthCheck;
import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.repository.HealthCheckRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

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

        monitoredApi.setCurrentStatus(status.name());
        monitoredApi.setLastCheckedAt(checkedAt);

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

    // Get paginated health-check history
    @Transactional(readOnly = true)
    public Page<HealthCheckResponse> getHealthCheckHistory(
            Long monitoredApiId,
            Pageable pageable) {

        return healthCheckRepository
                .findByMonitoredApiIdOrderByCheckedAtDesc(
                        monitoredApiId,
                        pageable
                )
                .map(HealthCheckResponse::new);
    }

    // Calculate uptime percentage for a date range
    @Transactional(readOnly = true)
    public double calculateUptime(
            Long monitoredApiId,
            LocalDate from,
            LocalDate to) {

        if (monitoredApiId == null) {
            throw new IllegalArgumentException(
                    "Monitored API ID cannot be null"
            );
        }

        if (from == null || to == null) {
            throw new IllegalArgumentException(
                    "Start date and end date are required"
            );
        }

        if (from.isAfter(to)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date"
            );
        }

        LocalDateTime startDateTime = from.atStartOfDay();

        // Include the complete end date.
        // The next day's midnight is excluded.
        LocalDateTime endDateTime =
                to.plusDays(1).atStartOfDay();

        long totalChecks =
                healthCheckRepository
                        .countByMonitoredApiIdAndCheckedAtGreaterThanEqualAndCheckedAtLessThan(
                                monitoredApiId,
                                startDateTime,
                                endDateTime
                        );

        if (totalChecks == 0) {
            return 0.0;
        }

        long availableChecks =
                healthCheckRepository
                        .countByMonitoredApiIdAndStatusInAndCheckedAtGreaterThanEqualAndCheckedAtLessThan(
                                monitoredApiId,
                                List.of("UP", "SLOW"),
                                startDateTime,
                                endDateTime
                        );

        return (availableChecks * 100.0) / totalChecks;
    }
}





