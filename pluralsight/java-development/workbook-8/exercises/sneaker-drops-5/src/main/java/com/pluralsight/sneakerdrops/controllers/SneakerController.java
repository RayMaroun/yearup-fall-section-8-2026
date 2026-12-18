package com.pluralsight.sneakerdrops.controllers;

import com.pluralsight.sneakerdrops.models.Sneaker;
import com.pluralsight.sneakerdrops.service.SneakerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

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

    // GET /sneakers: every sneaker, read from MySQL.
    @GetMapping
    public List<Sneaker> getAll() {
        return sneakerService.getAll();
    }

    // GET /sneakers/{id}: one sneaker.
    @GetMapping("/{id}")
    public Sneaker getById(@PathVariable int id) {
        // An id of zero or less can never exist: the client sent a wrong request, so 400 and not 404.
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
    @PostMapping
    public ResponseEntity<Sneaker> create(@RequestBody Sneaker sneaker) {
        Sneaker saved = sneakerService.create(sneaker);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // PUT /sneakers/{id}: replaces every field of one sneaker and answers 200 with the saved sneaker.
    @PutMapping("/{id}")
    public Sneaker update(@PathVariable int id, @RequestBody Sneaker sneaker) {
        Sneaker saved = sneakerService.update(id, sneaker);
        if (saved == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No sneaker with id " + id);
        }
        return saved;
    }

    // DELETE /sneakers/{id}: removes one sneaker and answers 204 No Content,
    // or 404 when no sneaker has this id.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        boolean deleted = sneakerService.delete(id);
        if (!deleted) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No sneaker with id " + id);
        }
        return ResponseEntity.noContent().build();
    }
}
