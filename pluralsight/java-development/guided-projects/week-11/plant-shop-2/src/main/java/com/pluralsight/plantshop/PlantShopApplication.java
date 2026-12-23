package com.pluralsight.plantshop;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// The starting point of the Plant Shop API.
// Spring looks for our classes in this package and below, nowhere else.
@SpringBootApplication
// Swagger: an Authorize button that takes a token, sent on every request as "Bearer <token>"
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
@OpenAPIDefinition(info = @Info(title = "Plant Shop API", version = "1.0"), security = @SecurityRequirement(name = "bearerAuth"))
public class PlantShopApplication {

	public static void main(String[] args) {
		SpringApplication.run(PlantShopApplication.class, args);
	}

}
