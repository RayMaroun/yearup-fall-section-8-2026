package com.pluralsight.sneakerdrops.controllers;

import com.pluralsight.sneakerdrops.models.Brand;
import com.pluralsight.sneakerdrops.service.BrandService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Receives every request that starts with /brands.
// Brands are their own resource, so they get their own controller: one controller per resource.
@RestController
@RequestMapping("/brands")
public class BrandController {

    private final BrandService brandService;

    // Spring hands over the BrandService it created.
    public BrandController(BrandService brandService) {
        this.brandService = brandService;
    }

    // GET /brands: every brand, each with its headquarters object inside.
    @GetMapping
    @PreAuthorize("permitAll()")
    public List<Brand> getAll() {
        return brandService.getAll();
    }
}
