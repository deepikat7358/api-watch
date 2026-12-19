
package com.apiwatch.repository;

import com.apiwatch.entity.MonitoredApi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MonitoredApiRepository extends JpaRepository<MonitoredApi, Long> {

    List<MonitoredApi> findByProject_Id(Long projectId);

    Optional<MonitoredApi> findByIdAndProject_User_Id(Long apiId, Long userId);

    @Query("""
            SELECT api FROM MonitoredApi api
            WHERE api.isActive = true
            AND (api.nextCheckAt IS NULL OR api.nextCheckAt <= :now)
            ORDER BY api.nextCheckAt ASC
            """)
    List<MonitoredApi> findDueApis(@Param("now") LocalDateTime now);
        @Query("""
            SELECT COUNT(api) FROM MonitoredApi api
            WHERE api.project.user.email = :email
            AND api.currentStatus = :status
            """)
    long countByUserEmailAndStatus(
            @Param("email") String email,
            @Param("status") String status
    );

    @Query("""
            SELECT COUNT(api) FROM MonitoredApi api
            WHERE api.project.user.email = :email
            """)
    long countByUserEmail(@Param("email") String email);
}


