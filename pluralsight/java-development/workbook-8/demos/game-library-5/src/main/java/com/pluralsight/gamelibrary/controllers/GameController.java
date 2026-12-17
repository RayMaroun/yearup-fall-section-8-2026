package com.pluralsight.gamelibrary.controllers;

import com.pluralsight.gamelibrary.models.Game;
import com.pluralsight.gamelibrary.service.GameService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

// The controller receives every request for /games and decides the answer:
// which status, and which body. One controller per resource.
// @RestController: what each method returns is the answer itself, as JSON.
@RestController
@RequestMapping("/games")
// @CrossOrigin: a web page loaded from another address (another origin)
// may call this API from the browser.
@CrossOrigin
public class GameController {
    private final GameService gameService;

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

    // POST /games: @RequestBody turns the JSON body into a Game (deserialization).
    // ResponseEntity lets us choose the status: 201 Created, with the new game and its id.
    @PostMapping
    public ResponseEntity<Game> create(@RequestBody Game game) {
        Game saved = gameService.create(game);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // PUT /games/5 replaces game 5 and answers 200 with it, or 404 if it does not exist.
    @PutMapping("/{id}")
    public Game update(@PathVariable int id, @RequestBody Game game) {
        Game updated = gameService.update(id, game);

        if (updated == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No game with id " + id);
        }

        return updated;
    }

    // DELETE /games/5 answers 204 No Content: it worked, and there is nothing to send back.
    // An id that does not exist answers 404.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        boolean deleted = gameService.delete(id);

        if (!deleted) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No game with id " + id);
        }

        return ResponseEntity.noContent().build();
    }
}
