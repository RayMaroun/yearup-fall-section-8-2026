package com.pluralsight.sneakerdrops.service;

import com.pluralsight.sneakerdrops.models.Brand;
import com.pluralsight.sneakerdrops.models.Headquarters;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

// Holds the work on brands. Spring creates one BrandService and hands it to the BrandController.
@Service
public class BrandService {

    private final List<Brand> brands = new ArrayList<>();

    public BrandService() {
        brands.add(new Brand(1, "Nike", new Headquarters("Beaverton", "United States")));
        brands.add(new Brand(2, "Lacoste", new Headquarters("Paris", "France")));
        brands.add(new Brand(3, "New Balance", new Headquarters("Boston", "United States")));
        brands.add(new Brand(4, "Fila", new Headquarters("Seoul", "South Korea")));
    }

    public List<Brand> getAll() {
        return brands;
    }
}
