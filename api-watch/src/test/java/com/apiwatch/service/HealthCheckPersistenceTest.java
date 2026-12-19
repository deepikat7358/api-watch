
package com.apiwatch.service;

import com.apiwatch.dto.ProbeResult;
import com.apiwatch.entity.HealthCheck;
import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.entity.Project;
import com.apiwatch.entity.User;
import com.apiwatch.repository.HealthCheckRepository;
import com.apiwatch.repository.MonitoredApiRepository;
import com.apiwatch.repository.ProjectRepository;
import com.apiwatch.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class HealthCheckPersistenceTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private MonitoredApiRepository monitoredApiRepository;

    @Autowired
    private HealthCheckRepository healthCheckRepository;

    @Autowired
    private HealthCheckService healthCheckService;

    @Test
    void shouldSaveAndRetrieveHealthCheckFromDatabase() {

        // 1. Create User
        User user = new User();
        user.setName("Test User");
        user.setEmail("test-" + UUID.randomUUID() + "@example.com");
        user.setPasswordHash("test-password-hash");

        user = userRepository.save(user);

        // 2. Create Project
        Project project = new Project();
        project.setName("Test Project");
        project.setDescription("Health check persistence test");
        project.setUser(user);

        project = projectRepository.save(project);

        // 3. Create Monitored API
        MonitoredApi api = new MonitoredApi();
        api.setName("Test API");
        api.setUrl("https://example.com");
        api.setHttpMethod("GET");
        api.setIntervalSeconds(60);
        api.setTimeoutMs(5000);
        api.setSlowThresholdMs(1000);
        api.setIsActive(true);
        api.setCurrentStatus("UNKNOWN");
        api.setProject(project);

        api = monitoredApiRepository.save(api);

        // 4. Create Probe Result
        ProbeResult probeResult = new ProbeResult(
                200,
                250,
                128,
                null,
                null
        );

        // 5. Save Health Check
        HealthCheck saved =
                healthCheckService.saveResult(api, probeResult);

        // 6. Verify saved record
        assertNotNull(saved.getId());
        assertEquals("UP", saved.getStatus());
        assertEquals(200, saved.getHttpStatusCode());
        assertEquals(250L, saved.getResponseTimeMs());
        assertNotNull(saved.getCheckedAt());

        // 7. Retrieve paginated history from database
        Page<HealthCheck> history =
                healthCheckRepository
                        .findByMonitoredApiIdOrderByCheckedAtDesc(
                                api.getId(),
                                PageRequest.of(0, 10)
                        );

        assertEquals(1, history.getTotalElements());
        assertEquals(1, history.getContent().size());
        assertEquals(saved.getId(), history.getContent().get(0).getId());
        assertEquals("UP", history.getContent().get(0).getStatus());
    }
}


