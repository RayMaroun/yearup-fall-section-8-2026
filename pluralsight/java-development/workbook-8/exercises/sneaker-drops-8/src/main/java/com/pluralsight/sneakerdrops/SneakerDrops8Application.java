package com.pluralsight.sneakerdrops;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// The starting point of the application.
// Spring looks for controllers in this package (com.pluralsight.sneakerdrops) and in every package below it.
@SpringBootApplication
public class SneakerDrops8Application {

    public static void main(String[] args) {
        SpringApplication.run(SneakerDrops8Application.class, args);
    }

}
