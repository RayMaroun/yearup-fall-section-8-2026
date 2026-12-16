package com.pluralsight.sneakerdrops.service;

import com.pluralsight.sneakerdrops.models.Sneaker;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// Holds the work on sneakers, so the controller only deals with requests and answers.
// The list is still kept in memory: the Sneaker class now makes the table, and reading rows comes next.
// @Service tells Spring to create one SneakerService (a bean) and hand it to whoever needs it.
@Service
public class SneakerService {

    private final List<Sneaker> sneakers = new ArrayList<>();

    public SneakerService() {
        sneakers.add(new Sneaker(1, "Nike", "Air Max 90", new BigDecimal("130.00"), 2020, false));
        sneakers.add(new Sneaker(2, "Nike", "Air Jordan 1 High", new BigDecimal("180.00"), 2022, false));
        sneakers.add(new Sneaker(3, "Lacoste", "Carnaby", new BigDecimal("100.00"), 2023, false));
        sneakers.add(new Sneaker(4, "New Balance", "990", new BigDecimal("200.00"), 2023, false));
        sneakers.add(new Sneaker(5, "Fila", "Disruptor", new BigDecimal("150.00"), 2024, false));
    }

    public List<Sneaker> getAll() {
        return sneakers;
    }
}
