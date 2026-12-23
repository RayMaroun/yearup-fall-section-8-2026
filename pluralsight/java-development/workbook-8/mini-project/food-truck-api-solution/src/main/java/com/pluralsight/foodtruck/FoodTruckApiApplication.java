package com.pluralsight.foodtruck;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Starts the Food Truck API. Spring looks for our classes in this package and below.
@SpringBootApplication
public class FoodTruckApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(FoodTruckApiApplication.class, args);
    }
}
