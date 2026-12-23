package com.pluralsight.foodtruck.controllers;

import com.pluralsight.foodtruck.models.MenuItem;
import com.pluralsight.foodtruck.service.MenuItemService;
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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

// Receives every request for /menu-items and decides the answer.
// Ticket 1: the annotations, the constructor and the five methods.
// Ticket 5: the @PreAuthorize line above each method says who may call it.
@RestController
@RequestMapping("/menu-items")
@CrossOrigin
public class MenuItemController {
    private final MenuItemService menuItemService;

    public MenuItemController(MenuItemService menuItemService) {
        this.menuItemService = menuItemService;
    }

    // GET /menu-items
    @GetMapping
    @PreAuthorize("permitAll()")
    public List<MenuItem> getAll() {
        return menuItemService.getAll();
    }

    // GET /menu-items/3
    @GetMapping("/{id}")
    @PreAuthorize("permitAll()")
    public MenuItem getById(@PathVariable int id) {
        MenuItem menuItem = menuItemService.getById(id);
        if (menuItem == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No menu item with id " + id);
        }
        return menuItem;
    }

    // POST /menu-items
    @PostMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<MenuItem> create(@RequestBody MenuItem menuItem) {
        MenuItem saved = menuItemService.create(menuItem);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // PUT /menu-items/3
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public MenuItem update(@PathVariable int id, @RequestBody MenuItem menuItem) {
        MenuItem updated = menuItemService.update(id, menuItem);
        if (updated == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No menu item with id " + id);
        }
        return updated;
    }

    // DELETE /menu-items/3
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        if (menuItemService.getById(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No menu item with id " + id);
        }
        menuItemService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
