

package com.apiwatch.repository;

import com.apiwatch.entity.HealthCheck;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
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

    // Count all health checks within the date range
    // Start is inclusive and end is exclusive
    long countByMonitoredApiIdAndCheckedAtGreaterThanEqualAndCheckedAtLessThan(
            Long monitoredApiId,
            LocalDateTime from,
            LocalDateTime to
    );

    // Count available health checks (UP and SLOW)
    // Start is inclusive and end is exclusive
    long countByMonitoredApiIdAndStatusInAndCheckedAtGreaterThanEqualAndCheckedAtLessThan(
            Long monitoredApiId,
            Collection<String> statuses,
            LocalDateTime from,
            LocalDateTime to
    );
}
