package com.gubee.stockreconciliation.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI stockReconciliationOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Gubee Stock Reconciliation API")
                .description("REST API for stock event reconciliation, current balance queries and audit history.")
                .version("v1")
                .contact(new Contact().name("Gubee Challenge")));
    }
}
