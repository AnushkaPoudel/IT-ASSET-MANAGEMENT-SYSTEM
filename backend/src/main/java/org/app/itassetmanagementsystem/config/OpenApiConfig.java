package org.app.itassetmanagementsystem.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI itAssetManagementOpenAPI() {

        final String securitySchemeName = "Bearer Authentication";

        return new OpenAPI()

                // ===============================
                // API Information
                // ===============================
                .info(new Info()

                        .title("IT Asset Management System API")

                        .description(
                                "REST APIs for Employee, Asset, Request, Manager Approval, Admin Operations and Asset History Management.")

                        .version("1.0.0")

                        .contact(new Contact()
                                .name("Navneet Kumar"))

                        .license(new License()
                                .name("For Academic Use")))

                // ===============================
                // JWT Authentication
                // ===============================
                .addSecurityItem(
                        new SecurityRequirement()
                                .addList(securitySchemeName))

                .components(
                        new Components()
                                .addSecuritySchemes(
                                        securitySchemeName,

                                        new SecurityScheme()
                                                .name(securitySchemeName)
                                                .type(SecurityScheme.Type.HTTP)
                                                .scheme("bearer")
                                                .bearerFormat("JWT")))

                // ===============================
                // Documentation
                // ===============================
                .externalDocs(

                        new ExternalDocumentation()

                                .description("Project Documentation")

                                .url("https://github.com/"));
    }
}