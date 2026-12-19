package com.apiwatch.repository;

import com.apiwatch.entity.AlertEvent;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.List;

public interface AlertEventRepository extends JpaRepository<AlertEvent, Long> {

    Optional<AlertEvent>
    findFirstByMonitoredApiIdAndEventTypeAndResolvedAtIsNullOrderByStartedAtDesc(
            Long monitoredApiId, String eventType
    );

    @Query("""
            SELECT alert FROM AlertEvent alert
            JOIN FETCH alert.monitoredApi api
            JOIN FETCH api.project project
            WHERE project.user.email = :email
            ORDER BY alert.startedAt DESC
            """)
    List<AlertEvent> findAllByUserEmail(
            @Param("email") String email
    );
}

