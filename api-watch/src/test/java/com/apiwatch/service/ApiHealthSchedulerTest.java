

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
    private ManualProbeService manualProbeService;

    @InjectMocks
    private ApiHealthScheduler apiHealthScheduler;

    @Test
    void shouldProbeAllDueApis() {

        MonitoredApi api1 = mock(MonitoredApi.class);
        MonitoredApi api2 = mock(MonitoredApi.class);

        when(api1.getId()).thenReturn(1L);
        when(api2.getId()).thenReturn(2L);

        when(monitoredApiRepository.findDueApis(any(LocalDateTime.class)))
                .thenReturn(List.of(api1, api2));

        apiHealthScheduler.checkDueApis();

        verify(manualProbeService).probeScheduledApi(1L);
        verify(manualProbeService).probeScheduledApi(2L);
    }

    @Test
    void shouldNotProbeWhenNoApisAreDue() {

        when(monitoredApiRepository.findDueApis(any(LocalDateTime.class)))
                .thenReturn(List.of());

        apiHealthScheduler.checkDueApis();

        verifyNoInteractions(manualProbeService);
    }

    @Test
    void shouldContinueWhenOneApiProbeFails() {

        MonitoredApi api1 = mock(MonitoredApi.class);
        MonitoredApi api2 = mock(MonitoredApi.class);

        when(api1.getId()).thenReturn(1L);
        when(api2.getId()).thenReturn(2L);

        when(monitoredApiRepository.findDueApis(any(LocalDateTime.class)))
                .thenReturn(List.of(api1, api2));

        doThrow(new RuntimeException("Connection failed"))
                .when(manualProbeService)
                .probeScheduledApi(1L);

        apiHealthScheduler.checkDueApis();

        verify(manualProbeService).probeScheduledApi(1L);
        verify(manualProbeService).probeScheduledApi(2L);
    }
}
