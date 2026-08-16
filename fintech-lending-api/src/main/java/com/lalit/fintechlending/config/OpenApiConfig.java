package com.lalit.fintechlending.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI fintechLendingOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Fintech Digital Lending API Service")
                .description("Simulates dynamic credit decisioning and digital loan origination workflows.")
                .version("1.0.0")
                .contact(new Contact().name("Lalit Suthar").url("https://github.com/lalit017")));
    }
}
