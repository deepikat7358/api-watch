
package com.apiwatch.service;

import com.apiwatch.dto.ProbeResult;
import com.apiwatch.dto.HealthCheckResponse;
import com.apiwatch.entity.AlertEvent;
import com.apiwatch.entity.HealthCheck;
import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.entity.Project;
import com.apiwatch.entity.User;
import com.apiwatch.event.AlertEventCreatedEvent;
import com.apiwatch.event.AlertEventPublisher;
import com.apiwatch.repository.AlertEventRepository;
import com.apiwatch.repository.HealthCheckRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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

    private static final Logger logger =
            LoggerFactory.getLogger(HealthCheckService.class);

    private final HealthCheckRepository healthCheckRepository;
    private final AlertEventRepository alertEventRepository;
    private final StatusClassifier statusClassifier;
    private final AlertEventPublisher alertEventPublisher;

    public HealthCheckService(
            HealthCheckRepository healthCheckRepository,
            AlertEventRepository alertEventRepository,
            StatusClassifier statusClassifier,
            AlertEventPublisher alertEventPublisher) {

        this.healthCheckRepository = healthCheckRepository;
        this.alertEventRepository = alertEventRepository;
        this.statusClassifier = statusClassifier;
        this.alertEventPublisher = alertEventPublisher;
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

        // Handle DOWN and RECOVERY transitions.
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

        AlertEvent savedAlertEvent =
                alertEventRepository.save(alertEvent);

        publishAlertEmailEvent(
                savedAlertEvent,
                monitoredApi,
                checkedAt,
                null
        );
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

        AlertEvent savedRecoveryEvent =
                alertEventRepository.save(recoveryEvent);

        publishAlertEmailEvent(
                savedRecoveryEvent,
                monitoredApi,
                checkedAt,
                downtimeSeconds
        );
    }

    private void publishAlertEmailEvent(
            AlertEvent alertEvent,
            MonitoredApi monitoredApi,
            LocalDateTime startedAt,
            Long downtimeSeconds) {

        Project project = monitoredApi.getProject();

        if (project == null) {
            logger.warn(
                    "Cannot send alert email. Project not found for API ID {}",
                    monitoredApi.getId()
            );

            alertEvent.setDeliveryStatus("FAILED");
            alertEvent.setLastError("Project not found");
            alertEventRepository.save(alertEvent);
            return;
        }

        User user = project.getUser();

        if (user == null
                || user.getEmail() == null
                || user.getEmail().isBlank()) {

            logger.warn(
                    "Cannot send alert email. User email not found for API ID {}",
                    monitoredApi.getId()
            );

            alertEvent.setDeliveryStatus("FAILED");
            alertEvent.setLastError("Recipient email not found");
            alertEventRepository.save(alertEvent);
            return;
        }

        AlertEventCreatedEvent event =
                new AlertEventCreatedEvent(
                        alertEvent.getId(),
                        user.getEmail(),
                        monitoredApi.getName(),
                        monitoredApi.getUrl(),
                        alertEvent.getEventType(),
                        startedAt,
                        downtimeSeconds
                );

        alertEventPublisher.publish(event);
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
