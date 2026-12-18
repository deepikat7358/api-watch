

package com.apiwatch.service;

import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.repository.MonitoredApiRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApiHealthSchedulerTest {

    @Mock
    private MonitoredApiRepository monitoredApiRepository;

    @Mock
    private HealthCheckWorker healthCheckWorker;

    @InjectMocks
    private ApiHealthScheduler apiHealthScheduler;

    @Test
    void shouldSubmitAllDueApis() {

        MonitoredApi api1 = mock(MonitoredApi.class);
        MonitoredApi api2 = mock(MonitoredApi.class);

        when(api1.getId()).thenReturn(1L);
        when(api2.getId()).thenReturn(2L);

        when(monitoredApiRepository.findDueApis(any(LocalDateTime.class)))
                .thenReturn(List.of(api1, api2));

        apiHealthScheduler.checkDueApis();

        verify(healthCheckWorker).submit(1L);
        verify(healthCheckWorker).submit(2L);
    }

    @Test
    void shouldNotSubmitWhenNoApisAreDue() {

        when(monitoredApiRepository.findDueApis(any(LocalDateTime.class)))
                .thenReturn(List.of());

        apiHealthScheduler.checkDueApis();

        verifyNoInteractions(healthCheckWorker);
    }

    @Test
    void shouldContinueWhenOneSubmissionFails() {

        MonitoredApi api1 = mock(MonitoredApi.class);
        MonitoredApi api2 = mock(MonitoredApi.class);

        when(api1.getId()).thenReturn(1L);
        when(api2.getId()).thenReturn(2L);

        when(monitoredApiRepository.findDueApis(any(LocalDateTime.class)))
                .thenReturn(List.of(api1, api2));

        doThrow(new RuntimeException("Submission failed"))
                .when(healthCheckWorker)
                .submit(1L);

        apiHealthScheduler.checkDueApis();

        verify(healthCheckWorker).submit(1L);
        verify(healthCheckWorker).submit(2L);
    }
}

