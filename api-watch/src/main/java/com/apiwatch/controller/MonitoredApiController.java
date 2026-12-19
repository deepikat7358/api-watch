

package com.apiwatch.controller;

import com.apiwatch.dto.MonitoredApiRequest;
import com.apiwatch.dto.MonitoredApiResponse;
import com.apiwatch.dto.MonitoredApiActiveRequest;
import com.apiwatch.dto.HealthCheckResponse;

import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.entity.HealthCheck;
import com.apiwatch.entity.User;

import com.apiwatch.repository.UserRepository;

import com.apiwatch.service.MonitoredApiService;
import com.apiwatch.service.ManualProbeService;
import com.apiwatch.service.HealthCheckService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class MonitoredApiController {

    private final MonitoredApiService monitoredApiService;
    private final ManualProbeService manualProbeService;
    private final HealthCheckService healthCheckService;
    private final UserRepository userRepository;

    public MonitoredApiController(
            MonitoredApiService monitoredApiService,
            ManualProbeService manualProbeService,
            HealthCheckService healthCheckService,
            UserRepository userRepository) {

        this.monitoredApiService = monitoredApiService;
        this.manualProbeService = manualProbeService;
        this.healthCheckService = healthCheckService;
        this.userRepository = userRepository;
    }

    // Add a monitored API to a project
    @PostMapping("/projects/{projectId}/apis")
    public ResponseEntity<MonitoredApiResponse> addMonitoredApi(
            @PathVariable Long projectId,
            @Valid @RequestBody MonitoredApiRequest request,
            Authentication authentication) {

        MonitoredApi api = monitoredApiService.addMonitoredApi(
                projectId,
                request,
                authentication.getName()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new MonitoredApiResponse(api));
    }

    // Get all monitored APIs belonging to a project
    @GetMapping("/projects/{projectId}/apis")
    public ResponseEntity<List<MonitoredApiResponse>> getMonitoredApis(
            @PathVariable Long projectId,
            Authentication authentication) {

        List<MonitoredApiResponse> response =
                monitoredApiService.getMonitoredApis(
                        projectId,
                        authentication.getName()
                )
                .stream()
                .map(MonitoredApiResponse::new)
                .toList();

        return ResponseEntity.ok(response);
    }

    // Get a specific monitored API
    @GetMapping("/apis/{apiId}")
    public ResponseEntity<MonitoredApiResponse> getMonitoredApiById(
            @PathVariable Long apiId,
            Authentication authentication) {

        MonitoredApi api = monitoredApiService.getMonitoredApiById(
                apiId,
                authentication.getName()
        );

        return ResponseEntity.ok(new MonitoredApiResponse(api));
    }

    // Update an existing monitored API
    @PutMapping("/apis/{apiId}")
    public ResponseEntity<MonitoredApiResponse> updateMonitoredApi(
            @PathVariable Long apiId,
            @Valid @RequestBody MonitoredApiRequest request,
            Authentication authentication) {

        MonitoredApi api = monitoredApiService.updateMonitoredApi(
                apiId,
                request,
                authentication.getName()
        );

        return ResponseEntity.ok(new MonitoredApiResponse(api));
    }

    // Pause or resume a monitored API
    @PatchMapping("/apis/{apiId}/active")
    public ResponseEntity<MonitoredApiResponse> updateMonitoredApiActive(
            @PathVariable Long apiId,
            @Valid @RequestBody MonitoredApiActiveRequest request,
            Authentication authentication) {

        MonitoredApi api = monitoredApiService.updateMonitoredApiActive(
                apiId,
                request,
                authentication.getName()
        );

        return ResponseEntity.ok(new MonitoredApiResponse(api));
    }

    // Manually probe an API and save its health check history
    @PostMapping("/apis/{apiId}/probe")
    public ResponseEntity<HealthCheckResponse> probeApi(
            @PathVariable Long apiId,
            Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        HealthCheck healthCheck =
                manualProbeService.probeApi(apiId, user.getId());

        return ResponseEntity.ok(
                new HealthCheckResponse(healthCheck)
        );
    }

    // Get paginated health-check history
    @GetMapping("/apis/{apiId}/checks")
    public ResponseEntity<Page<HealthCheckResponse>> getHealthCheckHistory(
            @PathVariable Long apiId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {

        // Validate API ownership
        monitoredApiService.getMonitoredApiById(
                apiId,
                authentication.getName()
        );

        // Validate pagination values
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Invalid pagination values. Page must be >= 0 "
                    + "and size must be between 1 and 100."
            );
        }

        Pageable pageable = PageRequest.of(page, size);

        Page<HealthCheckResponse> response =
                healthCheckService.getHealthCheckHistory(
                        apiId,
                        pageable
                );

        return ResponseEntity.ok(response);
    }

    // Get API uptime percentage for a date range
    @GetMapping("/apis/{apiId}/uptime")
    public ResponseEntity<Double> getApiUptime(
            @PathVariable Long apiId,
            @RequestParam LocalDate from,
            @RequestParam LocalDate to,
            Authentication authentication) {

        // Validate API ownership
        monitoredApiService.getMonitoredApiById(
                apiId,
                authentication.getName()
        );

        // Calculate uptime percentage
        double uptime =
                healthCheckService.calculateUptime(
                        apiId,
                        from,
                        to
                );

        return ResponseEntity.ok(uptime);
    }

    // Delete a monitored API
    @DeleteMapping("/apis/{apiId}")
    public ResponseEntity<Void> deleteMonitoredApi(
            @PathVariable Long apiId,
            Authentication authentication) {

        monitoredApiService.deleteMonitoredApi(
                apiId,
                authentication.getName()
        );

        return ResponseEntity.noContent().build();
    }
}

