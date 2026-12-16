package com.pluralsight.gamelibrary.service;

import com.pluralsight.gamelibrary.models.Game;
import com.pluralsight.gamelibrary.repository.GameRepository;
import org.springframework.stereotype.Service;

import java.util.List;

// The service holds the work on games. The controller only handles requests
// and answers; it asks the service, and the service asks the repository.
// @Service: Spring creates one of these at startup (a bean) and hands it to
// every class that asks for it in its constructor.
@Service
public class GameService {
    private final GameRepository gameRepository;

    // Spring hands over the repository it built for us. We could not write
    // new GameRepository(): it is an interface, only Spring has the class.
    public GameService(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }

    public List<Game> getAll() {
        return gameRepository.findAll();
    }

    // Returns null when there is no game with this id. findById gives an Optional
    // (a box that may be empty); orElse(null) opens it.
    public Game getById(int id) {
        return gameRepository.findById(id).orElse(null);
    }
}
