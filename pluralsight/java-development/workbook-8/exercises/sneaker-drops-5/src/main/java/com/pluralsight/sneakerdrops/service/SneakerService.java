package com.pluralsight.sneakerdrops.service;

import com.pluralsight.sneakerdrops.models.Sneaker;
import com.pluralsight.sneakerdrops.repository.SneakerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

// Holds the work on sneakers, so the controller only deals with requests and answers.
// The sneakers come from MySQL, through the repository Spring hands over.
@Service
public class SneakerService {

    private final SneakerRepository sneakerRepository;

    public SneakerService(SneakerRepository sneakerRepository) {
        this.sneakerRepository = sneakerRepository;
    }

    // Every row of the sneakers table. In the console: Hibernate: select ... from sneakers s1_0
    public List<Sneaker> getAll() {
        return sneakerRepository.findAll();
    }

    // One sneaker, or null when no row has this id.
    // findById gives an Optional (a box that may be empty); orElse(null) opens it.
    public Sneaker getById(int id) {
        return sneakerRepository.findById(id).orElse(null);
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
