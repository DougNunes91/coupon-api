package com.douglas.couponapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI couponOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Coupon API")
                .description("REST API for coupon management")
                .version("v1"));
    }
}
