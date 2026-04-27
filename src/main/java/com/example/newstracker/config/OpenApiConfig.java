package com.example.newstracker.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI newsTrackerOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("NewsTracker Service API")
                        .version("v1.0")
                        .description("CRUD API for NewsTracker microservice")
                        .contact(new Contact().name("Dev Team").email("dev@example.com"))
                        .license(new License().name("Apache 2.0")));
    }

    @Bean
    public GroupedOpenApi newsTrackerApi() {
        return GroupedOpenApi.builder()
                .group("newstracker-api")
                .pathsToMatch("/api/v1/**")
                .build();
    }
}
