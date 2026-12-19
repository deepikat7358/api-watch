package com.apiwatch.service;

import com.apiwatch.dto.AlertResponse;
import com.apiwatch.entity.AlertEvent;
import com.apiwatch.repository.AlertEventRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AlertService {

    private final AlertEventRepository alertEventRepository;

    public AlertService(AlertEventRepository alertEventRepository) {
        this.alertEventRepository = alertEventRepository;
    }

    @Transactional(readOnly = true)
    public List<AlertResponse> getAlerts(String email) {

        List<AlertEvent> alerts =
                alertEventRepository.findAllByUserEmail(email);

        return alerts.stream()
                .map(alert -> new AlertResponse(
                        alert.getId(),
                        alert.getEventType(),
                        alert.getMonitoredApi().getName(),
                        alert.getMonitoredApi().getUrl(),
                        alert.getStartedAt(),
                        alert.getResolvedAt(),
                        alert.getDowntimeSeconds(),
                        alert.getDeliveryStatus()
                ))
                .toList();
    }
}
