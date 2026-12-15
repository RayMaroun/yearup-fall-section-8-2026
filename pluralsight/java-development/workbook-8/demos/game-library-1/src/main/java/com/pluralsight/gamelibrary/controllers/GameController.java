package com.pluralsight.gamelibrary.controllers;

import com.pluralsight.gamelibrary.models.Game;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// The controller receives every request for /games and decides the answer:
// which status, and which body. One controller per resource.
// @RestController: what each method returns is the answer itself, as JSON.
@RestController
@RequestMapping("/games")
public class GameController {

    // GET /games answers with every game
    // We return a plain Java list; Spring turns it into a JSON array (serialization).
    @GetMapping
    public List<Game> getAll() {
        List<Game> games = new ArrayList<>();
        games.add(new Game(1, "Stardew Valley", "Simulation", new BigDecimal("14.99"), 2016, true));
        games.add(new Game(2, "Hades", "Action", new BigDecimal("24.99"), 2020, false));
        games.add(new Game(3, "Minecraft", "Sandbox", new BigDecimal("29.99"), 2011, true));
        games.add(new Game(4, "Celeste", "Platformer", new BigDecimal("19.99"), 2018, false));
        games.add(new Game(5, "Rocket League", "Sports", new BigDecimal("0.00"), 2015, true));
        return games;
    }
}
