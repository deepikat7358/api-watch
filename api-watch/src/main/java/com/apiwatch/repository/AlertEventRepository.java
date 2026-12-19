
package com.apiwatch.repository;

import com.apiwatch.entity.AlertEvent;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AlertEventRepository
        extends JpaRepository<AlertEvent, Long> {

    // Find the latest unresolved DOWN event for an API.
    Optional<AlertEvent>
    findFirstByMonitoredApiIdAndEventTypeAndResolvedAtIsNullOrderByStartedAtDesc(
            Long monitoredApiId,
            String eventType
    );
}

