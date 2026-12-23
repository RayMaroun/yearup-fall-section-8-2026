package com.pluralsight.plantshop.service;

import com.pluralsight.plantshop.models.Plant;
import com.pluralsight.plantshop.repository.PlantRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

// Does the work for plants, so the controller only handles requests and answers.
@Service
public class PlantService {
    private final PlantRepository plantRepository;

    // Spring creates the repository and hands it over here
    public PlantService(PlantRepository plantRepository) {
        this.plantRepository = plantRepository;
    }

    public List<Plant> getAll() {
        return plantRepository.findAll();
    }

    // Every filter that is null is skipped
    public List<Plant> search(String category, BigDecimal minPrice, BigDecimal maxPrice, Boolean petSafe) {
        List<Plant> plants;
        if (category == null) {
            plants = getAll();
        } else {
            plants = plantRepository.findByCategory(category);
        }

        return plants.stream()
                .filter(plant -> minPrice == null || plant.getPrice().compareTo(minPrice) >= 0)
                .filter(plant -> maxPrice == null || plant.getPrice().compareTo(maxPrice) <= 0)
                .filter(plant -> petSafe == null || plant.isPetSafe() == petSafe)
                .collect(Collectors.toList());
    }

    // Returns null when there is no plant with this id
    public Plant getById(int id) {
        return plantRepository.findById(id).orElse(null);
    }

    // Returns null when a plant with this name already exists
    public Plant create(Plant plant) {
        if (plantRepository.existsByName(plant.getName())) {
            return null;
        }
        // id 0 means "new": save inserts a row and MySQL gives the real id
        plant.setPlantId(0);
        return plantRepository.save(plant);
    }

    // Returns null when there is no plant with this id
    public Plant update(int id, Plant plant) {
        Plant existing = plantRepository.findById(id).orElse(null);
        if (existing == null) {
            return null;
        }
        existing.setName(plant.getName());
        existing.setCategory(plant.getCategory());
        existing.setPrice(plant.getPrice());
        existing.setStock(plant.getStock());
        existing.setPetSafe(plant.isPetSafe());
        return plantRepository.save(existing);
    }

    public void delete(int id) {
        plantRepository.deleteById(id);
    }
}
