
package com.apiwatch.repository;

import com.apiwatch.entity.MonitoredApi;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MonitoredApiRepository
        extends JpaRepository<MonitoredApi, Long> {

    // Get all monitored APIs belonging to a project
    List<MonitoredApi> findByProject_Id(Long projectId);

    // Get an API only if its project belongs to the logged-in user
    Optional<MonitoredApi> findByIdAndProject_User_Id(
            Long apiId,
            Long userId
    );
}

