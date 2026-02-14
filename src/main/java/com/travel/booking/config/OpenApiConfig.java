package com.travel.booking.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger/OpenAPI configuration
 * Provides interactive API documentation at /swagger-ui.html
 * Supports JWT authentication in Swagger UI
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .components(new Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Enter JWT token obtained from login/register endpoint")))
                .info(new Info()
                        .title("Travel Booking Management System API")
                        .version("1.0.0")
                        .description("Enterprise Travel Booking & Management System Backend API\n\n" +
                                "This API provides comprehensive travel booking functionality including:\n" +
                                "- User management with role-based access (ADMIN, AGENT, CUSTOMER)\n" +
                                "- Flight and hotel inventory management\n" +
                                "- Booking workflow with transaction management\n" +
                                "- Payment processing with automatic rollback on failure\n\n" +
                                "**Authentication:**\n" +
                                "1. Register a new user or login with existing credentials\n" +
                                "2. Copy the JWT token from the response\n" +
                                "3. Click 'Authorize' button and paste the token\n" +
                                "4. All subsequent requests will include the token automatically")
                        .contact(new Contact()
                                .name("Travel Booking System")
                                .email("support@travelbooking.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")));
    }
}
