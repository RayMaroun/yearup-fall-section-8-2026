package com.pluralsight.sneakerdrops.controllers;

import com.pluralsight.sneakerdrops.models.Sneaker;
import com.pluralsight.sneakerdrops.service.SneakerService;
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
import java.time.LocalDate;
import java.util.List;

// Receives every request that starts with /sneakers and decides the answer.
// The service does the work; the controller chooses the status.
// @CrossOrigin lets a web page served from another address (another origin) call this API.
@RestController
@RequestMapping("/sneakers")
@CrossOrigin
public class SneakerController {

    private final SneakerService sneakerService;

    public SneakerController(SneakerService sneakerService) {
        this.sneakerService = sneakerService;
    }

    // GET /sneakers: every sneaker, or only those that match the filters in the query string.
    // Every filter is optional and they combine:
    //   /sneakers?brand=Nike
    //   /sneakers?maxPrice=150
    //   /sneakers?minPrice=100&maxPrice=150
    //   /sneakers?brand=Nike&maxPrice=200&limited=false
    // The types are objects (String, BigDecimal, Boolean) so that a missing value can be null.
    @GetMapping
    @PreAuthorize("permitAll()")
    public List<Sneaker> getAll(@RequestParam(required = false) String brand,
                                @RequestParam(required = false) BigDecimal minPrice,
                                @RequestParam(required = false) BigDecimal maxPrice,
                                @RequestParam(required = false) Boolean limited) {
        return sneakerService.search(brand, minPrice, maxPrice, limited);
    }

    // GET /sneakers/{id}: one sneaker.
    // GET /sneakers/abc answers 400 from Spring itself: it cannot turn "abc" into an int,
    // so this method never runs.
    @GetMapping("/{id}")
    @PreAuthorize("permitAll()")
    public Sneaker getById(@PathVariable int id) {
        if (id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The id must be 1 or more, not " + id);
        }

        Sneaker sneaker = sneakerService.getById(id);
        if (sneaker == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No sneaker with id " + id);
        }
        return sneaker;
    }

    // POST /sneakers: creates a sneaker from the JSON body and answers 201 with the new row and its id.
    // @Valid checks the rules on Sneaker first: a bad body answers 400 and this method never runs.
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Sneaker> create(@Valid @RequestBody Sneaker sneaker) {
        checkReleaseYear(sneaker);

        Sneaker saved = sneakerService.create(sneaker);
        if (saved == null) {
            // 409 Conflict: the request is well formed, but it clashes with a row that is already there
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A sneaker " + sneaker.getBrand() + " " + sneaker.getModel() + " already exists");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // PUT /sneakers/{id}: replaces every field of one sneaker and answers 200 with the saved sneaker.
    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public Sneaker update(@PathVariable int id, @Valid @RequestBody Sneaker sneaker) {
        checkReleaseYear(sneaker);

        Sneaker saved = sneakerService.update(id, sneaker);
        if (saved == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No sneaker with id " + id);
        }
        return saved;
    }

    // DELETE /sneakers/{id}: removes one sneaker and answers 204 No Content.
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        boolean deleted = sneakerService.delete(id);
        if (!deleted) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No sneaker with id " + id);
        }
        return ResponseEntity.noContent().build();
    }

    // A release year cannot be later than next year.
    // An annotation such as @Max needs a fixed number, and next year changes every January,
    // so this rule is checked here, in code, with the year of today's date.
    private void checkReleaseYear(Sneaker sneaker) {
        int nextYear = LocalDate.now().getYear() + 1;
        if (sneaker.getReleaseYear() > nextYear) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "The release year can not be later than " + nextYear);
        }
    }
}
