package com.pluralsight.gamelibrary;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// The starting point of the API. Running main starts Spring, which starts the
// built-in web server and waits for requests (that is why the program keeps running).
// @SpringBootApplication turns on component scanning: Spring looks for our classes
// in this package (com.pluralsight.gamelibrary) and the packages below it, nowhere else.
// A controller placed outside this package is never found, and its address answers 404.
@SpringBootApplication
public class GameLibrary1Application {

    public static void main(String[] args) {
        SpringApplication.run(GameLibrary1Application.class, args);
    }

}
