



package com.apiwatch.controller;

import com.apiwatch.dto.MonitoredApiRequest;
import com.apiwatch.dto.MonitoredApiResponse;
import com.apiwatch.dto.MonitoredApiActiveRequest;
import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.service.MonitoredApiService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class MonitoredApiController {

    private final MonitoredApiService monitoredApiService;

    public MonitoredApiController(
            MonitoredApiService monitoredApiService) {
        this.monitoredApiService = monitoredApiService;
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
