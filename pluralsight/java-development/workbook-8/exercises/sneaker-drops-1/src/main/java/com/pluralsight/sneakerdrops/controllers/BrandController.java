package com.pluralsight.sneakerdrops.controllers;

import com.pluralsight.sneakerdrops.models.Brand;
import com.pluralsight.sneakerdrops.models.Headquarters;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

// Receives every request that starts with /brands.
// Brands are their own resource, so they get their own controller: one controller per resource.
@RestController
@RequestMapping("/brands")
public class BrandController {

    // GET /brands: every brand, each with its headquarters object inside.
    @GetMapping
    public List<Brand> getAll() {
        List<Brand> brands = new ArrayList<>();
        brands.add(new Brand(1, "Nike", new Headquarters("Beaverton", "United States")));
        brands.add(new Brand(2, "Lacoste", new Headquarters("Paris", "France")));
        brands.add(new Brand(3, "New Balance", new Headquarters("Boston", "United States")));
        brands.add(new Brand(4, "Fila", new Headquarters("Seoul", "South Korea")));
        return brands;
    }
}
