package com.billing.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;

@Configuration
public class SwaggerConfig {
    
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Subscription Billing System API")
                .version("1.0.0")
                .description("Enterprise Subscription Billing System with complete CRUD operations, " +
                           "search/filter/pagination, status tracking, audit logging, and dashboard reporting.")
                .contact(new Contact()
                    .name("Support Team")
                    .email("support@billing.com")
                    .url("https://www.billing.com"))
                .license(new License()
                    .name("Apache 2.0")
                    .url("http://springdoc.org")))
            .servers(List.of(
                new Server().url("http://localhost:8080/api").description("Local Development Server"),
                new Server().url("https://api.billing.com/api").description("Production Server")
            ));
    }
}