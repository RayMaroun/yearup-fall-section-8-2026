package com.pluralsight.plantshop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// The starting point of the Plant Shop API.
// Spring looks for our classes in this package and below, nowhere else.
@SpringBootApplication
public class PlantShopApplication {

	public static void main(String[] args) {
		SpringApplication.run(PlantShopApplication.class, args);
	}

}
