package com.apiwatch.service;

import com.apiwatch.dto.DashboardSummary;
import com.apiwatch.repository.HealthCheckRepository;
import com.apiwatch.repository.MonitoredApiRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DashboardService {

    private final MonitoredApiRepository monitoredApiRepository;
    private final HealthCheckRepository healthCheckRepository;

    public DashboardService(
            MonitoredApiRepository monitoredApiRepository,
            HealthCheckRepository healthCheckRepository) {

        this.monitoredApiRepository = monitoredApiRepository;
        this.healthCheckRepository = healthCheckRepository;
    }

    @Transactional(readOnly = true)
    public DashboardSummary getSummary(String email) {

        long totalApis =
                monitoredApiRepository.countByUserEmail(email);

        long upCount =
                monitoredApiRepository.countByUserEmailAndStatus(
                        email, "UP");

        long downCount =
                monitoredApiRepository.countByUserEmailAndStatus(
                        email, "DOWN");

        long slowCount =
                monitoredApiRepository.countByUserEmailAndStatus(
                        email, "SLOW");

        // Calculate uptime for the last 24 hours
        LocalDateTime to = LocalDateTime.now();
        LocalDateTime from = to.minusHours(24);

        long totalChecks =
                healthCheckRepository
                        .countByUserEmailAndCheckedAtBetween(
                                email,
                                from,
                                to
                        );

        double uptimePercentage = 0.0;

        if (totalChecks > 0) {

            long availableChecks =
                    healthCheckRepository
                            .countAvailableByUserEmailAndCheckedAtBetween(
                                    email,
                                    List.of("UP", "SLOW"),
                                    from,
                                    to
                            );

            uptimePercentage =
                    (availableChecks * 100.0) / totalChecks;
        }

        return new DashboardSummary(
                totalApis,
                upCount,
                downCount,
                slowCount,
                uptimePercentage
        );
    }
}
