
package com.apiwatch.service;

import com.apiwatch.entity.HealthCheck;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class HealthCheckWorkerTest {

    private ThreadPoolTaskExecutor executor;
    private ManualProbeService manualProbeService;
    private HealthCheckWorker worker;

    @BeforeEach
    void setUp() {

        executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(2);
        executor.setQueueCapacity(10);
        executor.initialize();

        manualProbeService = mock(ManualProbeService.class);

        worker = new HealthCheckWorker(
                executor,
                manualProbeService
        );
    }

    @Test
    void shouldPreventDuplicateSubmissionForSameApi()
            throws Exception {

        CountDownLatch probeStarted = new CountDownLatch(1);
        CountDownLatch allowProbeToFinish = new CountDownLatch(1);

        HealthCheck healthCheck = mock(HealthCheck.class);
        when(healthCheck.getStatus()).thenReturn("UP");

        when(manualProbeService.probeScheduledApi(1L))
                .thenAnswer(invocation -> {

                    probeStarted.countDown();

                    allowProbeToFinish.await(
                            5,
                            TimeUnit.SECONDS
                    );

                    return healthCheck;
                });

        try {

            worker.submit(1L);

            assertTrue(
                    probeStarted.await(5, TimeUnit.SECONDS)
            );

            worker.submit(1L);

            verify(manualProbeService, times(1))
                    .probeScheduledApi(1L);

        } finally {

            allowProbeToFinish.countDown();
            executor.shutdown();
        }
    }

    @Test
    void shouldRunDifferentApisInParallel()
            throws Exception {

        CountDownLatch bothStarted = new CountDownLatch(2);
        CountDownLatch allowFinish = new CountDownLatch(1);

        HealthCheck healthCheck = mock(HealthCheck.class);
        when(healthCheck.getStatus()).thenReturn("UP");

        when(manualProbeService.probeScheduledApi(anyLong()))
                .thenAnswer(invocation -> {

                    bothStarted.countDown();

                    allowFinish.await(
                            5,
                            TimeUnit.SECONDS
                    );

                    return healthCheck;
                });

        try {

            worker.submit(1L);
            worker.submit(2L);

            assertTrue(
                    bothStarted.await(5, TimeUnit.SECONDS),
                    "Both API checks should start simultaneously"
            );

            verify(manualProbeService, times(1))
                    .probeScheduledApi(1L);

            verify(manualProbeService, times(1))
                    .probeScheduledApi(2L);

        } finally {

            allowFinish.countDown();
            executor.shutdown();
        }
    }

    @Test
    void shouldAllowRetryAfterPreviousCheckFails()
            throws Exception {

        CountDownLatch firstAttemptFinished = new CountDownLatch(1);

        HealthCheck healthCheck = mock(HealthCheck.class);
        when(healthCheck.getStatus()).thenReturn("UP");

        when(manualProbeService.probeScheduledApi(1L))
                .thenAnswer(invocation -> {

                    if (invocation.getArguments().length > 0) {
                        if (mockingDetails(manualProbeService)
                                .getInvocations().size() == 1) {

                            firstAttemptFinished.countDown();

                            throw new RuntimeException(
                                    "Simulated probe failure"
                            );
                        }
                    }

                    return healthCheck;
                });

        try {

            worker.submit(1L);

            assertTrue(
                    firstAttemptFinished.await(5, TimeUnit.SECONDS)
            );

            long deadline = System.currentTimeMillis() + 5000;

            while (executor.getThreadPoolExecutor().getActiveCount() > 0
                    && System.currentTimeMillis() < deadline) {

                Thread.sleep(10);
            }

            worker.submit(1L);

            long secondAttemptDeadline =
                    System.currentTimeMillis() + 5000;

            while (mockingDetails(manualProbeService)
                    .getInvocations().size() < 2
                    && System.currentTimeMillis() < secondAttemptDeadline) {

                Thread.sleep(10);
            }

            verify(manualProbeService, times(2))
                    .probeScheduledApi(1L);

        } finally {

            executor.shutdown();
        }
    }
}


