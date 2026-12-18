package com.pluralsight.sneakerdrops.service;

import com.pluralsight.sneakerdrops.models.Sneaker;
import com.pluralsight.sneakerdrops.repository.SneakerRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

// Holds the work on sneakers, so the controller only deals with requests and answers.
// The sneakers come from MySQL, through the repository Spring hands over.
@Service
public class SneakerService {

    private final SneakerRepository sneakerRepository;

    public SneakerService(SneakerRepository sneakerRepository) {
        this.sneakerRepository = sneakerRepository;
    }

    // Every row of the sneakers table.
    public List<Sneaker> getAll() {
        return sneakerRepository.findAll();
    }

    // One sneaker, or null when no row has this id.
    public Sneaker getById(int id) {
        return sneakerRepository.findById(id).orElse(null);
    }

    // The first version of search, from task 2: one filter only, the brand.
    // Task 4 replaced it with the version below, which has four filters.
    //
    // public List<Sneaker> search(String brand) {
    //     if (brand != null) {
    //         return sneakerRepository.findByBrand(brand);
    //     }
    //     return sneakerRepository.findAll();
    // }

    // The sneakers that match every filter that was given. A filter that is null is skipped,
    // so with no filter at all this returns every sneaker.
    // The brand uses the finder method: MySQL does that filtering. The other filters run here, on the list.
    public List<Sneaker> search(String brand, BigDecimal minPrice, BigDecimal maxPrice, Boolean limited) {
        List<Sneaker> sneakers;
        if (brand != null) {
            sneakers = sneakerRepository.findByBrand(brand);
        } else {
            sneakers = sneakerRepository.findAll();
        }

        // BigDecimal is compared with compareTo: below 0 means smaller, 0 equal, above 0 bigger
        return sneakers.stream()
                .filter(sneaker -> minPrice == null || sneaker.getPrice().compareTo(minPrice) >= 0)
                .filter(sneaker -> maxPrice == null || sneaker.getPrice().compareTo(maxPrice) <= 0)
                .filter(sneaker -> limited == null || sneaker.isLimitedEdition() == limited)
                .collect(Collectors.toList());
    }

    // Saves a new sneaker and gives it back with the id MySQL chose.
    //
    // A POST that carries an id in its body must still create a new row.
    // save looks at the id: 0 means "insert a new row", any other id means "update that row".
    // Setting the id to 0 first means a POST can never overwrite an existing sneaker.
    public Sneaker create(Sneaker sneaker) {
        sneaker.setSneakerId(0);
        return sneakerRepository.save(sneaker);
    }

    // Replaces every field of an existing sneaker. Returns null when no row has this id.
    public Sneaker update(int id, Sneaker sneaker) {
        Sneaker existing = sneakerRepository.findById(id).orElse(null);
        if (existing == null) {
            return null;
        }

        existing.setBrand(sneaker.getBrand());
        existing.setModel(sneaker.getModel());
        existing.setPrice(sneaker.getPrice());
        existing.setReleaseYear(sneaker.getReleaseYear());
        existing.setLimitedEdition(sneaker.isLimitedEdition());

        // existing still has its own id, so save updates the row instead of inserting a new one
        return sneakerRepository.save(existing);
    }

    // Removes a sneaker. Returns false when no row has this id, so the controller can answer 404.
    public boolean delete(int id) {
        if (!sneakerRepository.existsById(id)) {
            return false;
        }

        sneakerRepository.deleteById(id);
        return true;
    }
}
