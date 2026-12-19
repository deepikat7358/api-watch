
package com.apiwatch.service;

import com.apiwatch.dto.ProbeResult;
import com.apiwatch.dto.HealthCheckResponse;
import com.apiwatch.entity.AlertEvent;
import com.apiwatch.entity.HealthCheck;
import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.repository.AlertEventRepository;
import com.apiwatch.repository.HealthCheckRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class HealthCheckService {

    private final HealthCheckRepository healthCheckRepository;
    private final AlertEventRepository alertEventRepository;
    private final StatusClassifier statusClassifier;

    public HealthCheckService(
            HealthCheckRepository healthCheckRepository,
            AlertEventRepository alertEventRepository,
            StatusClassifier statusClassifier) {

        this.healthCheckRepository = healthCheckRepository;
        this.alertEventRepository = alertEventRepository;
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

        String previousStatus = monitoredApi.getCurrentStatus();
        String newStatus = status.name();

        HealthCheck healthCheck = new HealthCheck();

        healthCheck.setMonitoredApi(monitoredApi);
        healthCheck.setStatus(newStatus);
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

        // Handle DOWN and RECOVERY state transitions.
        handleAlertTransition(
                monitoredApi,
                previousStatus,
                newStatus,
                checkedAt
        );

        monitoredApi.setCurrentStatus(newStatus);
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

    private void handleAlertTransition(
            MonitoredApi monitoredApi,
            String previousStatus,
            String newStatus,
            LocalDateTime checkedAt) {

        boolean wasAvailable = isAvailable(previousStatus);
        boolean isNowAvailable = isAvailable(newStatus);

        // Available or UNKNOWN -> DOWN
        if (!"DOWN".equals(previousStatus)
                && "DOWN".equals(newStatus)) {

            createDownEvent(monitoredApi, checkedAt);
            return;
        }

        // DOWN -> UP or SLOW
        if ("DOWN".equals(previousStatus) && isNowAvailable) {

            recoverDownEvent(monitoredApi, checkedAt);
        }
    }

    private boolean isAvailable(String status) {
        return "UP".equals(status) || "SLOW".equals(status);
    }

    private void createDownEvent(
            MonitoredApi monitoredApi,
            LocalDateTime checkedAt) {

        Optional<AlertEvent> existingDownEvent =
                alertEventRepository
                        .findFirstByMonitoredApiIdAndEventTypeAndResolvedAtIsNullOrderByStartedAtDesc(
                                monitoredApi.getId(),
                                "DOWN"
                        );

        // Prevent duplicate unresolved DOWN events.
        if (existingDownEvent.isPresent()) {
            return;
        }

        AlertEvent alertEvent = new AlertEvent();

        alertEvent.setMonitoredApi(monitoredApi);
        alertEvent.setEventType("DOWN");
        alertEvent.setStartedAt(checkedAt);
        alertEvent.setDeliveryStatus("PENDING");

        alertEventRepository.save(alertEvent);
    }

    private void recoverDownEvent(
            MonitoredApi monitoredApi,
            LocalDateTime checkedAt) {

        Optional<AlertEvent> downEventOptional =
                alertEventRepository
                        .findFirstByMonitoredApiIdAndEventTypeAndResolvedAtIsNullOrderByStartedAtDesc(
                                monitoredApi.getId(),
                                "DOWN"
                        );

        if (downEventOptional.isEmpty()) {
            return;
        }

        AlertEvent downEvent = downEventOptional.get();

        long downtimeSeconds =
                Duration.between(
                        downEvent.getStartedAt(),
                        checkedAt
                ).getSeconds();

        downEvent.setResolvedAt(checkedAt);
        downEvent.setDowntimeSeconds(downtimeSeconds);

        alertEventRepository.save(downEvent);

        AlertEvent recoveryEvent = new AlertEvent();

        recoveryEvent.setMonitoredApi(monitoredApi);
        recoveryEvent.setEventType("RECOVERY");
        recoveryEvent.setStartedAt(checkedAt);
        recoveryEvent.setDowntimeSeconds(downtimeSeconds);
        recoveryEvent.setDeliveryStatus("PENDING");

        alertEventRepository.save(recoveryEvent);
    }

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






