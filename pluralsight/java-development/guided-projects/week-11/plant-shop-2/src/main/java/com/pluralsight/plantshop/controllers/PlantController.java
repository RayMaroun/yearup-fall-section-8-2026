package com.pluralsight.plantshop.controllers;

import com.pluralsight.plantshop.models.Plant;
import com.pluralsight.plantshop.service.PlantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

// Receives every request for /plants and decides the answer.
@RestController
@CrossOrigin
@RequestMapping("/plants")
public class PlantController {
    private final PlantService plantService;

    // Spring creates the PlantService and hands it over here
    public PlantController(PlantService plantService) {
        this.plantService = plantService;
    }

    // GET /plants, GET /plants?category=Fern, GET /plants?minPrice=10&maxPrice=20&petSafe=true
    @GetMapping
    @PreAuthorize("permitAll()")
    public List<Plant> getAll(@RequestParam(required = false) String category,
                              @RequestParam(required = false) BigDecimal minPrice,
                              @RequestParam(required = false) BigDecimal maxPrice,
                              @RequestParam(required = false) Boolean petSafe) {
        return plantService.search(category, minPrice, maxPrice, petSafe);
    }

    // GET /plants/3
    @GetMapping("/{id}")
    @PreAuthorize("permitAll()")
    public Plant getById(@PathVariable int id) {
        Plant plant = plantService.getById(id);
        if (plant == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No plant with id " + id);
        }
        return plant;
    }

    // POST /plants with a plant in the body
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Plant> create(@Valid @RequestBody Plant plant) {
        Plant saved = plantService.create(plant);
        if (saved == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A plant named " + plant.getName() + " already exists");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // PUT /plants/3 with the new values of every field in the body
    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public Plant update(@PathVariable int id, @Valid @RequestBody Plant plant) {
        Plant saved = plantService.update(id, plant);
        if (saved == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No plant with id " + id);
        }
        return saved;
    }

    // DELETE /plants/3
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        Plant plant = plantService.getById(id);
        if (plant == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No plant with id " + id);
        }
        plantService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
