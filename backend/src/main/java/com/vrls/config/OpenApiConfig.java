package com.vrls.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME = "Bearer Authentication";

    @Bean
    public OpenAPI vehicleRegistrationOpenAPI() {

        return new OpenAPI()

                .info(new Info()
                        .title("Vehicle Registration & Licensing System API")
                        .description("""
                                REST API for managing:

                                • User Authentication
                                • Vehicle Registration
                                • Driving Licenses
                                • Traffic Fines
                                • Vehicle Inspections
                                • Notifications
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Basem Emad")
                                .email("YOUR_EMAIL@gmail.com"))
                        .license(new License()
                                .name("MIT License"))
                        .termsOfService(
                                "https://github.com/YOUR_GITHUB_USERNAME/vehicle-registration-system"
                        )
                )

                .addSecurityItem(
                        new SecurityRequirement().addList(SECURITY_SCHEME)
                )

                .components(
                        new Components()
                                .addSecuritySchemes(
                                        SECURITY_SCHEME,
                                        new SecurityScheme()
                                                .name(SECURITY_SCHEME)
                                                .type(SecurityScheme.Type.HTTP)
                                                .scheme("bearer")
                                                .bearerFormat("JWT")
                                )
                );
    }
}