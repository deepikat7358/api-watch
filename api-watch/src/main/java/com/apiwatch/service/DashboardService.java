package com.apiwatch.service;

import com.apiwatch.dto.DashboardSummary;
import com.apiwatch.repository.MonitoredApiRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {

    private final MonitoredApiRepository monitoredApiRepository;

    public DashboardService(
            MonitoredApiRepository monitoredApiRepository) {
        this.monitoredApiRepository = monitoredApiRepository;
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

        return new DashboardSummary(
                totalApis,
                upCount,
                downCount,
                slowCount
        );
    }
}
