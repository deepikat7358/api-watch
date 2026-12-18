
package com.apiwatch.service;

import com.apiwatch.dto.ProbeResult;
import com.apiwatch.entity.HealthCheck;
import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.repository.HealthCheckRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class HealthCheckServiceTest {

    private HealthCheckRepository healthCheckRepository;

    private HealthCheckService healthCheckService;

    private MonitoredApi monitoredApi;

    @BeforeEach
    void setUp() {

        healthCheckRepository =
                mock(HealthCheckRepository.class);

        StatusClassifier statusClassifier =
                new StatusClassifier();

        healthCheckService = new HealthCheckService(
                healthCheckRepository,
                statusClassifier
        );

        monitoredApi = new MonitoredApi();

        monitoredApi.setSlowThresholdMs(1000);
        monitoredApi.setIntervalSeconds(60);
    }

    @Test
    void shouldSaveUpHealthCheck() {

        ProbeResult probeResult = new ProbeResult(
                200,
                200,
                500,
                null,
                null
        );

        when(healthCheckRepository.save(any(HealthCheck.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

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
                500,
                300,
                100,
                null,
                null
        );

        when(healthCheckRepository.save(any(HealthCheck.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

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
                200,
                1500,
                500,
                null,
                null
        );

        when(healthCheckRepository.save(any(HealthCheck.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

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

        when(healthCheckRepository.save(any(HealthCheck.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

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
                200,
                200,
                500,
                null,
                null
        );

        when(healthCheckRepository.save(any(HealthCheck.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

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
}


