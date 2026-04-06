package com.zorvyn.finance.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.Components;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI/Swagger configuration for Finance Backend API.
 * Provides API documentation and JWT authentication scheme.
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Finance Dashboard Backend API")
                .description("Finance Data Processing and Access Control Backend API. " +
                    "Provides endpoints for user authentication, user management, financial record management, " +
                    "and financial dashboard summaries with role-based access control (VIEWER, ANALYST, ADMIN).")
                .version("v1.0.0")
                .contact(new Contact()
                    .name("Zorvyn Finance Team")
                    .url("https://www.zorvyn.com")))
            .addSecurityItem(new SecurityRequirement().addList("Bearer Auth"))
            .components(new Components()
                .addSecuritySchemes("Bearer Auth", new SecurityScheme()
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")
                    .description("JWT token for API authentication. " +
                        "Use the token obtained from /api/auth/login endpoint. " +
                        "Token expires after 24 hours.")));
    }
}
