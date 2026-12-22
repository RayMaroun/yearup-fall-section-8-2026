package com.pluralsight.sneakerdrops.service;

import com.pluralsight.sneakerdrops.models.Brand;
import com.pluralsight.sneakerdrops.repository.BrandRepository;
import org.springframework.stereotype.Service;

import java.util.List;

// Holds the work on brands. The brands now come from MySQL,
// through the repository Spring hands over, the same way the sneakers do.
@Service
public class BrandService {

    private final BrandRepository brandRepository;

    public BrandService(BrandRepository brandRepository) {
        this.brandRepository = brandRepository;
    }

    // Every row of the brands table.
    public List<Brand> getAll() {
        return brandRepository.findAll();
    }
}
