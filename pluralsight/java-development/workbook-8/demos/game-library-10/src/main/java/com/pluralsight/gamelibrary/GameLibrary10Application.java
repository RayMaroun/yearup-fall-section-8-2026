package com.pluralsight.gamelibrary;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// The starting point of the API. Running main starts Spring, which starts the
// built-in web server and waits for requests (that is why the program keeps running).
// @SpringBootApplication turns on component scanning: Spring looks for our classes
// in this package (com.pluralsight.gamelibrary) and the packages below it, nowhere else.
// A controller placed outside this package is never found, and its address answers 404.
@SpringBootApplication
// Swagger (springdoc) builds a documentation page from our controllers:
// /swagger-ui.html. These two annotations add the Authorize button: paste a token
// once, and Swagger sends it as "Authorization: Bearer <token>" on every request.
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
@OpenAPIDefinition(security = @SecurityRequirement(name = "bearerAuth"))
public class GameLibrary10Application {

    public static void main(String[] args) {
        SpringApplication.run(GameLibrary10Application.class, args);
    }

}
