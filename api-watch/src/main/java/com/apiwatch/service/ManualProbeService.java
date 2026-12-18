

package com.apiwatch.service;

import com.apiwatch.dto.ProbeResult;
import com.apiwatch.entity.HealthCheck;
import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.repository.MonitoredApiRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ManualProbeService {

    private final MonitoredApiRepository monitoredApiRepository;
    private final HttpProbeService httpProbeService;
    private final HealthCheckService healthCheckService;

    public ManualProbeService(
            MonitoredApiRepository monitoredApiRepository,
            HttpProbeService httpProbeService,
            HealthCheckService healthCheckService) {

        this.monitoredApiRepository = monitoredApiRepository;
        this.httpProbeService = httpProbeService;
        this.healthCheckService = healthCheckService;
    }

    @Transactional
    public HealthCheck probeApi(Long apiId, Long userId) {

        MonitoredApi api = monitoredApiRepository
                .findByIdAndProject_User_Id(apiId, userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "API not found or access denied"
                        )
                );

        return executeProbe(api);
    }

    @Transactional
    public HealthCheck probeScheduledApi(Long apiId) {

        MonitoredApi api = monitoredApiRepository
                .findById(apiId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Scheduled API not found"
                        )
                );

        if (!Boolean.TRUE.equals(api.getIsActive())) {
            throw new IllegalStateException(
                    "Cannot check an inactive API"
            );
        }

        return executeProbe(api);
    }

    private HealthCheck executeProbe(MonitoredApi api) {

        ProbeResult result;

        if ("GET".equalsIgnoreCase(api.getHttpMethod())) {

            result = httpProbeService.sendGetRequest(api.getUrl());

        } else if ("HEAD".equalsIgnoreCase(api.getHttpMethod())) {

            result = httpProbeService.sendHeadRequest(api.getUrl());

        } else {

            throw new IllegalArgumentException(
                    "Unsupported HTTP method"
            );
        }

        return healthCheckService.saveResult(api, result);
    }
}
