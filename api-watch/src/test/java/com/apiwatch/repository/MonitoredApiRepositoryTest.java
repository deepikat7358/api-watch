
package com.apiwatch.repository;

import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.entity.Project;
import com.apiwatch.entity.User;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class MonitoredApiRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private MonitoredApiRepository monitoredApiRepository;

    private Project createProject() {

        User user = new User();
        user.setName("Scheduler Test User");
        user.setEmail(
                "scheduler-" + UUID.randomUUID() + "@example.com"
        );
        user.setPasswordHash("test-password-hash");

        user = userRepository.save(user);

        Project project = new Project();
        project.setName("Scheduler Test Project");
        project.setDescription("Due API repository test");
        project.setUser(user);

        return projectRepository.save(project);
    }

    private MonitoredApi createApi(
            Project project,
            String name,
            boolean active,
            LocalDateTime nextCheckAt) {

        MonitoredApi api = new MonitoredApi();

        api.setName(name);
        api.setUrl("https://example.com");
        api.setHttpMethod("GET");
        api.setIntervalSeconds(60);
        api.setTimeoutMs(5000);
        api.setSlowThresholdMs(1000);
        api.setIsActive(active);
        api.setCurrentStatus("UNKNOWN");
        api.setNextCheckAt(nextCheckAt);
        api.setProject(project);

        return monitoredApiRepository.save(api);
    }

    @Test
    void shouldReturnOnlyActiveAndDueApis() {

        LocalDateTime now = LocalDateTime.now();

        Project project = createProject();

        MonitoredApi activeDueApi = createApi(
                project,
                "Active Due API",
                true,
                now.minusMinutes(5)
        );

        MonitoredApi inactiveDueApi = createApi(
                project,
                "Inactive Due API",
                false,
                now.minusMinutes(5)
        );

        MonitoredApi activeFutureApi = createApi(
                project,
                "Active Future API",
                true,
                now.plusMinutes(5)
        );

        List<MonitoredApi> dueApis =
                monitoredApiRepository.findDueApis(now);

        assertTrue(
                dueApis.stream().anyMatch(
                        api -> api.getId().equals(activeDueApi.getId())
                )
        );

        assertFalse(
                dueApis.stream().anyMatch(
                        api -> api.getId().equals(inactiveDueApi.getId())
                )
        );

        assertFalse(
                dueApis.stream().anyMatch(
                        api -> api.getId().equals(activeFutureApi.getId())
                )
        );
    }

    @Test
    void shouldIncludeActiveApisWithNullNextCheckAt() {

        Project project = createProject();

        MonitoredApi api = createApi(
                project,
                "New API Without Schedule",
                true,
                null
        );

        List<MonitoredApi> dueApis =
                monitoredApiRepository.findDueApis(
                        LocalDateTime.now()
                );

        assertTrue(
                dueApis.stream().anyMatch(
                        dueApi -> dueApi.getId().equals(api.getId())
                )
        );
    }
}

