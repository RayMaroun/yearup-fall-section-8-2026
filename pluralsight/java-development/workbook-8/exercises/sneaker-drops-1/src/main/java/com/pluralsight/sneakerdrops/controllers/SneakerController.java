package com.pluralsight.sneakerdrops.controllers;

import com.pluralsight.sneakerdrops.models.Sneaker;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// Receives every request that starts with /sneakers and decides the answer.
// What a method returns is the answer itself: Spring turns the list into JSON.
@RestController
@RequestMapping("/sneakers")
public class SneakerController {

    // GET /sneakers: the first row of the design, the list of all sneakers.
    @GetMapping
    public List<Sneaker> getAll() {
        List<Sneaker> sneakers = new ArrayList<>();
        sneakers.add(new Sneaker(1, "Nike", "Air Max 90", new BigDecimal("130.00")));
        sneakers.add(new Sneaker(2, "Nike", "Air Jordan 1 High", new BigDecimal("180.00")));
        sneakers.add(new Sneaker(3, "Lacoste", "Carnaby", new BigDecimal("100.00")));
        sneakers.add(new Sneaker(4, "New Balance", "990", new BigDecimal("200.00")));
        sneakers.add(new Sneaker(5, "Fila", "Disruptor", new BigDecimal("150.00")));
        return sneakers;
    }
}
