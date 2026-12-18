

package com.apiwatch.service;

import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.repository.MonitoredApiRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class ApiHealthScheduler {

    private static final Logger logger =
            LoggerFactory.getLogger(ApiHealthScheduler.class);

    private final MonitoredApiRepository monitoredApiRepository;
    private final HealthCheckWorker healthCheckWorker;

    public ApiHealthScheduler(
            MonitoredApiRepository monitoredApiRepository,
            HealthCheckWorker healthCheckWorker) {

        this.monitoredApiRepository = monitoredApiRepository;
        this.healthCheckWorker = healthCheckWorker;
    }

    @Scheduled(fixedDelay = 10000)
    public void checkDueApis() {

        LocalDateTime now = LocalDateTime.now();

        List<MonitoredApi> dueApis =
                monitoredApiRepository.findDueApis(now);

        logger.info("Found {} due APIs", dueApis.size());

        for (MonitoredApi api : dueApis) {

            try {

                logger.info(
                        "Submitting API ID {} to health check worker",
                        api.getId()
                );

                healthCheckWorker.submit(api.getId());

            } catch (Exception exception) {

                logger.error(
                        "Failed to submit health check for API ID: {}",
                        api.getId(),
                        exception
                );
            }
        }
    }
}
