
package com.apiwatch.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "alert_events",
    indexes = {
        @Index(
            name = "idx_alert_events_api_started_at",
            columnList = "monitored_api_id, started_at"
        ),
        @Index(
            name = "idx_alert_events_api_event_type",
            columnList = "monitored_api_id, event_type"
        )
    }
)
public class AlertEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "monitored_api_id", nullable = false)
    private MonitoredApi monitoredApi;

    @Column(name = "event_type", nullable = false, length = 20)
    private String eventType;

    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "downtime_seconds")
    private Long downtimeSeconds;

    @Column(
        name = "delivery_status",
        nullable = false,
        length = 20
    )
    private String deliveryStatus = "PENDING";

    @Column(name = "last_error", length = 1000)
    private String lastError;

    public AlertEvent() {
    }

    public Long getId() {
        return id;
    }

    public MonitoredApi getMonitoredApi() {
        return monitoredApi;
    }

    public void setMonitoredApi(MonitoredApi monitoredApi) {
        this.monitoredApi = monitoredApi;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public Long getDowntimeSeconds() {
        return downtimeSeconds;
    }

    public void setDowntimeSeconds(Long downtimeSeconds) {
        this.downtimeSeconds = downtimeSeconds;
    }

    public String getDeliveryStatus() {
        return deliveryStatus;
    }

    public void setDeliveryStatus(String deliveryStatus) {
        this.deliveryStatus = deliveryStatus;
    }

    public String getLastError() {
        return lastError;
    }

    public void setLastError(String lastError) {
        this.lastError = lastError;
    }
}

