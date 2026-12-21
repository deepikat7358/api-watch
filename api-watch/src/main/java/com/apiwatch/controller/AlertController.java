
package com.apiwatch.controller;

import com.apiwatch.dto.AlertResponse;
import com.apiwatch.service.AlertService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/alerts")
@Tag(name = "Alerts", description = "API monitoring alerts and notifications")
@SecurityRequirement(name = "bearerAuth")
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping
    @Operation(
            summary = "Get user alerts",
            description = "Retrieves monitoring alerts belonging to the authenticated user."
    )
    public ResponseEntity<List<AlertResponse>> getAlerts(
            Authentication authentication) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                alertService.getAlerts(email)
        );
    }
}

