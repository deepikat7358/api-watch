package com.apiwatch.repository;

import com.apiwatch.entity.HealthCheck;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;

@Repository
public interface HealthCheckRepository
        extends JpaRepository<HealthCheck, Long> {

    // Get paginated health-check history
    Page<HealthCheck> findByMonitoredApiIdOrderByCheckedAtDesc(
            Long monitoredApiId,
            Pageable pageable
    );

    // Count all health checks for one API within a date range
    long countByMonitoredApiIdAndCheckedAtGreaterThanEqualAndCheckedAtLessThan(
            Long monitoredApiId,
            LocalDateTime from,
            LocalDateTime to
    );

    // Count available checks (UP and SLOW) for one API
    long countByMonitoredApiIdAndStatusInAndCheckedAtGreaterThanEqualAndCheckedAtLessThan(
            Long monitoredApiId,
            Collection<String> statuses,
            LocalDateTime from,
            LocalDateTime to
    );

    // Count all health checks belonging to a user's APIs
    @Query("""
            SELECT COUNT(h) FROM HealthCheck h
            WHERE h.monitoredApi.project.user.email = :email
            AND h.checkedAt >= :from
            AND h.checkedAt < :to
            """)
    long countByUserEmailAndCheckedAtBetween(
            @Param("email") String email,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

    // Count available health checks (UP and SLOW) belonging to a user
    @Query("""
            SELECT COUNT(h) FROM HealthCheck h
            WHERE h.monitoredApi.project.user.email = :email
            AND h.status IN :statuses
            AND h.checkedAt >= :from
            AND h.checkedAt < :to
            """)
    long countAvailableByUserEmailAndCheckedAtBetween(
            @Param("email") String email,
            @Param("statuses") Collection<String> statuses,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );
}
