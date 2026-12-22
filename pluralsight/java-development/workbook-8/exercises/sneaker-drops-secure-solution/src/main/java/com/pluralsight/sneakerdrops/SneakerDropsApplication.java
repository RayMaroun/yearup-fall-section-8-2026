package com.pluralsight.sneakerdrops;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// The starting point of the application.
// Spring looks for controllers in this package (com.pluralsight.sneakerdrops) and in every package below it.
@SpringBootApplication
// Swagger: an Authorize button that takes a token, sent on every request as "Bearer <token>"
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
@OpenAPIDefinition(security = @SecurityRequirement(name = "bearerAuth"))
public class SneakerDropsApplication {

    public static void main(String[] args) {
        SpringApplication.run(SneakerDropsApplication.class, args);
    }

}
