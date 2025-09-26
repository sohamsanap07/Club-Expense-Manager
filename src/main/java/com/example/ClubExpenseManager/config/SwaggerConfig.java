package com.example.ClubExpenseManager.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI clubExpenseManagerOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Club Expense Manager API")
                        .description("API documentation for Club Expense Manager backend")
                        .version("1.0.0"));
    }

    @Bean
    public GroupedOpenApi publicApi() {
        return GroupedOpenApi.builder()
                .group("club-expense-manager")
                .packagesToScan("com.example.ClubExpenseManager.controller")
                .build();
    }
}

