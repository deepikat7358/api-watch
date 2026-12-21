

package com.apiwatch;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(
        name = "Health",
        description = "API Watch application health status"
)
public class HealthController {

    @GetMapping("/health")
    @Operation(
            summary = "Check application health",
            description = "Checks whether the API Watch backend application is running.",
            tags = {"Health"}
    )
    public String checkHealth() {
        return "API Watch is UP!";
    }
}

