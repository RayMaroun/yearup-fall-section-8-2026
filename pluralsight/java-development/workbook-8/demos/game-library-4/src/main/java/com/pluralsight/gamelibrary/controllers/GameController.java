package com.pluralsight.gamelibrary.controllers;

import com.pluralsight.gamelibrary.models.Game;
import com.pluralsight.gamelibrary.service.GameService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

// The controller receives every request for /games and decides the answer:
// which status, and which body. One controller per resource.
// @RestController: what each method returns is the answer itself, as JSON.
@RestController
@RequestMapping("/games")
public class GameController {
    private final GameService gameService;

    // Constructor injection: we never write new GameService(). Spring creates the
    // service first, then passes it in here when it creates the controller.
    // The field is final: once handed over, it never changes.
    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    // GET /games answers with every game
    @GetMapping
    public List<Game> getAll() {
        return gameService.getAll();
    }

    // GET /games/5: @PathVariable takes the 5 from the address and converts it to an int.
    // /games/abc cannot be converted, so Spring answers 400 before this method runs.
    @GetMapping("/{id}")
    public Game getById(@PathVariable int id) {
        Game game = gameService.getById(id);

        // No game: a 200 with an empty body would be a lie. ResponseStatusException
        // stops the method and sends a 404 with our message.
        if (game == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No game with id " + id);
        }

        return game;
    }
}
