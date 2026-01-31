package com.fenix.commerce.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Multi-tenant Commerce Ingestion API")
                        .version("1.0.0")
                        .description("CRUD + search APIs for Organizations, Websites, Orders, Fulfillments, and Tracking. " +
                                "Supports date-time range filtering and pagination (page/size).")
                        .contact(new Contact()
                                .name("Fenix Commerce")
                                .email("support@fenixcommerce.com")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local Development")
                ));
    }
}
