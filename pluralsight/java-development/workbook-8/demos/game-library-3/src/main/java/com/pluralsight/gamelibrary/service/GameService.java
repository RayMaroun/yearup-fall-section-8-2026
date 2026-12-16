package com.pluralsight.gamelibrary.service;

import com.pluralsight.gamelibrary.models.Game;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// The service holds the games and the work on them. The controller only handles
// requests and answers; it asks the service for the data.
// @Service: Spring creates one of these at startup (a bean) and hands it to
// every class that asks for it in its constructor.
@Service
public class GameService {
    private final List<Game> games = new ArrayList<>();

    // Spring creates one GameService (a bean) at startup, so this runs once.
    public GameService() {
        games.add(new Game(1, "Stardew Valley", "Simulation", new BigDecimal("14.99"), 2016, true));
        games.add(new Game(2, "Hades", "Action", new BigDecimal("24.99"), 2020, false));
        games.add(new Game(3, "Minecraft", "Sandbox", new BigDecimal("29.99"), 2011, true));
        games.add(new Game(4, "Celeste", "Platformer", new BigDecimal("19.99"), 2018, false));
        games.add(new Game(5, "Rocket League", "Sports", new BigDecimal("0.00"), 2015, true));
    }

    public List<Game> getAll() {
        return games;
    }
}
