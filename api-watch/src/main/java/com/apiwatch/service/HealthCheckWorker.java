
package com.apiwatch.service;

import com.apiwatch.entity.HealthCheck;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.RejectedExecutionException;

@Component
public class HealthCheckWorker {

    private static final Logger logger =
            LoggerFactory.getLogger(HealthCheckWorker.class);

    private final ThreadPoolTaskExecutor healthCheckExecutor;
    private final ManualProbeService manualProbeService;

    private final Set<Long> inProgressApiIds =
            ConcurrentHashMap.newKeySet();

    public HealthCheckWorker(
            @Qualifier("healthCheckExecutor")
            ThreadPoolTaskExecutor healthCheckExecutor,
            ManualProbeService manualProbeService) {

        this.healthCheckExecutor = healthCheckExecutor;
        this.manualProbeService = manualProbeService;
    }

    public void submit(Long apiId) {

        if (!inProgressApiIds.add(apiId)) {

            logger.info(
                    "Skipping API ID {} because a health check is already running",
                    apiId
            );

            return;
        }

        try {

            healthCheckExecutor.execute(() -> {

                try {

                    logger.info(
                            "Worker started for API ID: {}",
                            apiId
                    );

                    HealthCheck result =
                            manualProbeService.probeScheduledApi(apiId);

                    logger.info(
                            "Worker completed for API ID: {}, Status: {}",
                            apiId,
                            result.getStatus()
                    );

                } catch (Exception exception) {

                    logger.error(
                            "Health check failed for API ID: {}",
                            apiId,
                            exception
                    );

                } finally {

                    inProgressApiIds.remove(apiId);

                    logger.info(
                            "Released API ID: {}",
                            apiId
                    );
                }
            });

        } catch (RejectedExecutionException exception) {

            inProgressApiIds.remove(apiId);

            logger.warn(
                    "Health check task rejected for API ID: {}. Executor is full.",
                    apiId
            );
        }
    }
}

