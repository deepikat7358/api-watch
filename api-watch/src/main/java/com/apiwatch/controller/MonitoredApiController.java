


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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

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
@Tag(
        name = "Monitored APIs",
        description = "Manage monitored APIs, perform health checks and view uptime history"
)
@SecurityRequirement(name = "bearerAuth")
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

    @PostMapping("/projects/{projectId}/apis")
    @Operation(
            summary = "Add a monitored API",
            description = "Adds a new API endpoint to an existing project."
    )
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

    @GetMapping("/projects/{projectId}/apis")
    @Operation(
            summary = "Get project monitored APIs",
            description = "Retrieves all monitored APIs associated with a project."
    )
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

    @GetMapping("/apis/{apiId}")
    @Operation(
            summary = "Get monitored API by ID",
            description = "Retrieves the details of a specific monitored API."
    )
    public ResponseEntity<MonitoredApiResponse> getMonitoredApiById(
            @PathVariable Long apiId,
            Authentication authentication) {

        MonitoredApi api = monitoredApiService.getMonitoredApiById(
                apiId,
                authentication.getName()
        );

        return ResponseEntity.ok(new MonitoredApiResponse(api));
    }

    @PutMapping("/apis/{apiId}")
    @Operation(
            summary = "Update monitored API",
            description = "Updates the configuration of an existing monitored API."
    )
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

    @PatchMapping("/apis/{apiId}/active")
    @Operation(
            summary = "Pause or resume monitored API",
            description = "Changes the active monitoring state of an API."
    )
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

    @PostMapping("/apis/{apiId}/probe")
    @Operation(
            summary = "Manually probe an API",
            description = "Performs an immediate health check and saves its result."
    )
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

    @GetMapping("/apis/{apiId}/checks")
    @Operation(
            summary = "Get health check history",
            description = "Retrieves paginated health check records for a monitored API. Page starts at 0; size must be between 1 and 100."
    )
    public ResponseEntity<Page<HealthCheckResponse>> getHealthCheckHistory(
            @PathVariable Long apiId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {

        monitoredApiService.getMonitoredApiById(
                apiId,
                authentication.getName()
        );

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

    @GetMapping("/apis/{apiId}/uptime")
    @Operation(
            summary = "Calculate API uptime",
            description = "Calculates the API uptime percentage between the supplied start and end dates."
    )
    public ResponseEntity<Double> getApiUptime(
            @PathVariable Long apiId,
            @RequestParam LocalDate from,
            @RequestParam LocalDate to,
            Authentication authentication) {

        monitoredApiService.getMonitoredApiById(
                apiId,
                authentication.getName()
        );

        double uptime =
                healthCheckService.calculateUptime(
                        apiId,
                        from,
                        to
                );

        return ResponseEntity.ok(uptime);
    }

    @DeleteMapping("/apis/{apiId}")
    @Operation(
            summary = "Delete monitored API",
            description = "Deletes a monitored API belonging to the authenticated user."
    )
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

