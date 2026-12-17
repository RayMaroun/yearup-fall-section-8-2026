package com.pluralsight.sneakerdrops.service;

import com.pluralsight.sneakerdrops.models.Sneaker;
import com.pluralsight.sneakerdrops.repository.SneakerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

// Holds the work on sneakers, so the controller only deals with requests and answers.
// The sneakers now come from MySQL, through the repository Spring hands over.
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
}
