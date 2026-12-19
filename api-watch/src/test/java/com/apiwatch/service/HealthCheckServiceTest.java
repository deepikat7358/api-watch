package com.apiwatch.service;

import com.apiwatch.dto.ProbeResult;
import com.apiwatch.entity.AlertEvent;
import com.apiwatch.entity.HealthCheck;
import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.entity.Project;
import com.apiwatch.entity.User;
import com.apiwatch.event.AlertEventPublisher;
import com.apiwatch.repository.AlertEventRepository;
import com.apiwatch.repository.HealthCheckRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class HealthCheckServiceTest {

    private HealthCheckRepository healthCheckRepository;

    private AlertEventRepository alertEventRepository;

    private AlertEventPublisher alertEventPublisher;

    private HealthCheckService healthCheckService;

    private MonitoredApi monitoredApi;

    @BeforeEach
    void setUp() {

        healthCheckRepository =
                mock(HealthCheckRepository.class);

        alertEventRepository =
                mock(AlertEventRepository.class);

        alertEventPublisher =
                mock(AlertEventPublisher.class);

        StatusClassifier statusClassifier =
                new StatusClassifier();

        healthCheckService = new HealthCheckService(
                healthCheckRepository,
                alertEventRepository,
                statusClassifier,
                alertEventPublisher
        );

        monitoredApi = new MonitoredApi();

        monitoredApi.setSlowThresholdMs(1000);
        monitoredApi.setIntervalSeconds(60);

        // Configure project and user for email notifications.
        User user = new User();
        user.setEmail("test@example.com");

        Project project = new Project();
        project.setUser(user);

        monitoredApi.setProject(project);

        when(healthCheckRepository.save(any(HealthCheck.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(alertEventRepository.save(any(AlertEvent.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void shouldSaveUpHealthCheck() {

        ProbeResult probeResult = new ProbeResult(
                200, 200, 500, null, null
        );

        HealthCheck saved =
                healthCheckService.saveResult(
                        monitoredApi,
                        probeResult
                );

        assertEquals("UP", saved.getStatus());
        assertEquals(200, saved.getHttpStatusCode());
        assertEquals(200L, saved.getResponseTimeMs());
        assertNotNull(saved.getCheckedAt());

        verify(healthCheckRepository, times(1))
                .save(any(HealthCheck.class));
    }

    @Test
    void shouldSaveDownHealthCheck() {

        ProbeResult probeResult = new ProbeResult(
                500, 300, 100, null, null
        );

        HealthCheck saved =
                healthCheckService.saveResult(
                        monitoredApi,
                        probeResult
                );

        assertEquals("DOWN", saved.getStatus());
        assertEquals(500, saved.getHttpStatusCode());
    }

    @Test
    void shouldSaveSlowHealthCheck() {

        ProbeResult probeResult = new ProbeResult(
                200, 1500, 500, null, null
        );

        HealthCheck saved =
                healthCheckService.saveResult(
                        monitoredApi,
                        probeResult
                );

        assertEquals("SLOW", saved.getStatus());
        assertEquals(1500L, saved.getResponseTimeMs());
    }

    @Test
    void shouldSaveErrorDetails() {

        ProbeResult probeResult = new ProbeResult(
                null,
                10000,
                0,
                "TIMEOUT",
                "Request timed out"
        );

        HealthCheck saved =
                healthCheckService.saveResult(
                        monitoredApi,
                        probeResult
                );

        assertEquals("DOWN", saved.getStatus());
        assertEquals("TIMEOUT", saved.getErrorType());
        assertEquals(
                "Request timed out",
                saved.getErrorMessage()
        );
    }

    @Test
    void shouldRejectNullMonitoredApi() {

        ProbeResult probeResult = new ProbeResult(
                200, 100, 100, null, null
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> healthCheckService.saveResult(
                        null,
                        probeResult
                )
        );

        verify(healthCheckRepository, never())
                .save(any(HealthCheck.class));
    }

    @Test
    void shouldRejectNullProbeResult() {

        assertThrows(
                IllegalArgumentException.class,
                () -> healthCheckService.saveResult(
                        monitoredApi,
                        null
                )
        );

        verify(healthCheckRepository, never())
                .save(any(HealthCheck.class));
    }

    @Test
    void shouldUpdateMonitoredApiStatusAndTimestamps() {

        ProbeResult probeResult = new ProbeResult(
                200, 200, 500, null, null
        );

        HealthCheck saved =
                healthCheckService.saveResult(
                        monitoredApi,
                        probeResult
                );

        assertEquals("UP", monitoredApi.getCurrentStatus());

        assertNotNull(monitoredApi.getLastCheckedAt());

        assertEquals(
                saved.getCheckedAt(),
                monitoredApi.getLastCheckedAt()
        );

        assertEquals(
                saved.getCheckedAt().plusSeconds(60),
                monitoredApi.getNextCheckAt()
        );

        verify(healthCheckRepository, times(1))
                .save(any(HealthCheck.class));
    }

    // DAY 27 TEST 1:
    // First DOWN check should create one DOWN event.
    @Test
    void shouldCreateDownEventWhenApiGoesDown() {

        ProbeResult probeResult = new ProbeResult(
                500, 300, 100, null, null
        );

        when(alertEventRepository
                .findFirstByMonitoredApiIdAndEventTypeAndResolvedAtIsNullOrderByStartedAtDesc(
                        any(), eq("DOWN")))
                .thenReturn(Optional.empty());

        healthCheckService.saveResult(
                monitoredApi,
                probeResult
        );

        assertEquals("DOWN", monitoredApi.getCurrentStatus());

        verify(alertEventRepository, times(1))
                .save(argThat(event ->
                        "DOWN".equals(event.getEventType())
                                && event.getStartedAt() != null
                                && event.getResolvedAt() == null
                ));

        verify(alertEventPublisher, times(1))
                .publish(any());
    }

    // DAY 27 TEST 2:
    // Repeated DOWN checks should not create duplicate events.
    @Test
    void shouldNotCreateDuplicateDownEvents() {

        ProbeResult downResult = new ProbeResult(
                500, 300, 100, null, null
        );

        when(alertEventRepository
                .findFirstByMonitoredApiIdAndEventTypeAndResolvedAtIsNullOrderByStartedAtDesc(
                        any(), eq("DOWN")))
                .thenReturn(Optional.empty());

        // First check: UNKNOWN -> DOWN
        healthCheckService.saveResult(
                monitoredApi,
                downResult
        );

        // Second check: DOWN -> DOWN
        healthCheckService.saveResult(
                monitoredApi,
                downResult
        );

        assertEquals("DOWN", monitoredApi.getCurrentStatus());

        verify(alertEventRepository, times(1))
                .save(any(AlertEvent.class));

        verify(alertEventPublisher, times(1))
                .publish(any());
    }

    // DAY 27 TEST 3:
    // DOWN -> UP should resolve downtime and create RECOVERY event.
    @Test
    void shouldCreateRecoveryEventWhenApiRecovers() {

        monitoredApi.setCurrentStatus("DOWN");

        LocalDateTime downStartedAt =
                LocalDateTime.now().minusSeconds(120);

        AlertEvent downEvent = new AlertEvent();

        downEvent.setMonitoredApi(monitoredApi);
        downEvent.setEventType("DOWN");
        downEvent.setStartedAt(downStartedAt);
        downEvent.setDeliveryStatus("PENDING");

        when(alertEventRepository
                .findFirstByMonitoredApiIdAndEventTypeAndResolvedAtIsNullOrderByStartedAtDesc(
                        any(), eq("DOWN")))
                .thenReturn(Optional.of(downEvent));

        ProbeResult upResult = new ProbeResult(
                200, 200, 500, null, null
        );

        healthCheckService.saveResult(
                monitoredApi,
                upResult
        );

        assertEquals("UP", monitoredApi.getCurrentStatus());

        assertNotNull(downEvent.getResolvedAt());
        assertNotNull(downEvent.getDowntimeSeconds());

        assertTrue(downEvent.getDowntimeSeconds() >= 120);

        verify(alertEventRepository, times(2))
                .save(any(AlertEvent.class));

        verify(alertEventRepository)
                .save(argThat(event ->
                        "RECOVERY".equals(event.getEventType())
                                && event.getStartedAt() != null
                                && event.getDowntimeSeconds() != null
                ));

        verify(alertEventPublisher, times(1))
                .publish(any());
    }

    // DAY 27 TEST 4:
    // UP -> SLOW is still available; no alert should be created.
    @Test
    void shouldNotCreateAlertWhenApiBecomesSlow() {

        monitoredApi.setCurrentStatus("UP");

        ProbeResult slowResult = new ProbeResult(
                200, 1500, 500, null, null
        );

        healthCheckService.saveResult(
                monitoredApi,
                slowResult
        );

        assertEquals("SLOW", monitoredApi.getCurrentStatus());

        verify(alertEventRepository, never())
                .save(any(AlertEvent.class));

        verify(alertEventPublisher, never())
                .publish(any());
    }

    // DAY 27 TEST 5:
    // SLOW -> DOWN should create a DOWN event.
    @Test
    void shouldCreateDownEventWhenSlowApiGoesDown() {

        monitoredApi.setCurrentStatus("SLOW");

        when(alertEventRepository
                .findFirstByMonitoredApiIdAndEventTypeAndResolvedAtIsNullOrderByStartedAtDesc(
                        any(), eq("DOWN")))
                .thenReturn(Optional.empty());

        ProbeResult downResult = new ProbeResult(
                500, 300, 100, null, null
        );

        healthCheckService.saveResult(
                monitoredApi,
                downResult
        );

        assertEquals("DOWN", monitoredApi.getCurrentStatus());

        verify(alertEventRepository, times(1))
                .save(argThat(event ->
                        "DOWN".equals(event.getEventType())
                ));

        verify(alertEventPublisher, times(1))
                .publish(any());
    }
}




