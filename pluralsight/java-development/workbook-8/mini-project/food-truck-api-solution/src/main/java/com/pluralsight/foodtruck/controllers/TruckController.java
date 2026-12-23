package com.pluralsight.foodtruck.controllers;

import com.pluralsight.foodtruck.models.MenuItem;
import com.pluralsight.foodtruck.models.Truck;
import com.pluralsight.foodtruck.service.TruckService;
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

// Receives every request for /trucks and decides the answer.
// Ticket 5: the @PreAuthorize line above each method says who may call it.
// Reading is open to everyone, changing is for administrators only.
@RestController
@RequestMapping("/trucks")
@CrossOrigin
public class TruckController {
    private final TruckService truckService;

    public TruckController(TruckService truckService) {
        this.truckService = truckService;
    }

    // Ticket 3: the two filters are optional.
    // GET /trucks, GET /trucks?city=Austin, GET /trucks?city=Austin&foodType=Mexican
    @GetMapping
    @PreAuthorize("permitAll()")
    public List<Truck> getAll(@RequestParam(required = false) String city,
                              @RequestParam(required = false) String foodType) {
        return truckService.search(city, foodType);
    }

    // GET /trucks/2
    @GetMapping("/{id}")
    @PreAuthorize("permitAll()")
    public Truck getById(@PathVariable int id) {
        Truck truck = truckService.getById(id);
        if (truck == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No truck with id " + id);
        }
        return truck;
    }

    // GET /trucks/1/menu-items and GET /trucks/1/menu-items?maxPrice=10
    @GetMapping("/{id}/menu-items")
    @PreAuthorize("permitAll()")
    public List<MenuItem> getMenu(@PathVariable int id,
                                  @RequestParam(required = false) BigDecimal maxPrice) {
        if (truckService.getById(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No truck with id " + id);
        }
        return truckService.getMenu(id, maxPrice);
    }

    // POST /trucks
    // Ticket 4: @Valid switches on the @NotBlank rules of Truck (400), and a duplicate answers 409 Conflict
    @PostMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Truck> create(@Valid @RequestBody Truck truck) {
        Truck saved = truckService.create(truck);
        if (saved == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A truck named " + truck.getName() + " already works in " + truck.getCity());
        }
        // Ticket 6, report C: this answered 200 with ResponseEntity.ok(saved). A new row is 201 Created
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // PUT /trucks/2
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public Truck update(@PathVariable int id, @Valid @RequestBody Truck truck) {
        Truck updated = truckService.update(id, truck);
        if (updated == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No truck with id " + id);
        }
        return updated;
    }

    // DELETE /trucks/2
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        if (truckService.getById(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No truck with id " + id);
        }
        truckService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
