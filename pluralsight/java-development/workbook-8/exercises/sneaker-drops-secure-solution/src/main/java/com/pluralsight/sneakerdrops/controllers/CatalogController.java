package com.pluralsight.sneakerdrops.controllers;

import com.pluralsight.sneakerdrops.models.Catalog;
import com.pluralsight.sneakerdrops.service.CatalogService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Receives GET /catalog: every sneaker and every brand in one answer.
@RestController
@RequestMapping("/catalog")
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    @PreAuthorize("permitAll()")
    public Catalog getCatalog() {
        return catalogService.getCatalog();
    }
}
