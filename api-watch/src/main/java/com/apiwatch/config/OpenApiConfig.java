
package com.apiwatch.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.tags.Tag;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "bearerAuth";

    @Bean
    public OpenAPI apiWatchOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("API Watch")
                        .description(
                                "Intelligent API Health Monitoring Platform. "
                                + "Monitor API availability, response time, "
                                + "health status and uptime."
                        )
                        .version("1.0.0")
                )
                .tags(java.util.List.of(
                        new Tag().name("Authentication")
                                .description("User registration and login"),
                        new Tag().name("Projects")
                                .description("Manage API monitoring projects"),
                        new Tag().name("Monitored APIs")
                                .description("Add, manage and monitor APIs"),
                        new Tag().name("Dashboard")
                                .description("View monitoring dashboard statistics"),
                        new Tag().name("Alerts")
                                .description("View API monitoring alerts"),
                        new Tag().name("User Profile")
                                .description("Manage and view user information"),
                        new Tag().name("Health")
                                .description("Check API Watch application health")
                ))
                .components(
                        new Components()
                                .addSecuritySchemes(
                                        SECURITY_SCHEME_NAME,
                                        new SecurityScheme()
                                                .name(SECURITY_SCHEME_NAME)
                                                .type(SecurityScheme.Type.HTTP)
                                                .scheme("bearer")
                                                .bearerFormat("JWT")
                                )
                );
    }
}


