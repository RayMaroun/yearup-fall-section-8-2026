package com.pluralsight.gamelibrary.controllers;

import com.pluralsight.gamelibrary.models.Game;
import com.pluralsight.gamelibrary.service.GameService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

// The controller receives every request for /games and decides the answer:
// which status, and which body. One controller per resource.
// Reading is public, creating and updating need a login, deleting needs an admin.
// No token where one is needed: 401. A valid token with the wrong role: 403.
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

    // GET /games                              every game
    // GET /games?genre=Action&maxPrice=30       only the games that match every filter given
    // @RequestParam reads a value from the query string. required = false: it may be missing.
    // The types are objects (Integer, BigDecimal, Boolean), never int or boolean:
    // only an object can be null, and null is how we know a filter was not sent.
    @GetMapping
    // Anyone may call this, with or without a token
    @PreAuthorize("permitAll()")
    public List<Game> search(@RequestParam(required = false) String genre,
                             @RequestParam(required = false) BigDecimal minPrice,
                             @RequestParam(required = false) BigDecimal maxPrice,
                             @RequestParam(required = false) Integer releaseYear,
                             @RequestParam(required = false) Boolean multiplayer) {
        return gameService.search(genre, minPrice, maxPrice, releaseYear, multiplayer);
    }

    // GET /games/5: @PathVariable takes the 5 from the address and converts it to an int.
    // /games/abc cannot be converted, so Spring answers 400 before this method runs.
    @GetMapping("/{id}")
    // Anyone may call this, with or without a token
    @PreAuthorize("permitAll()")
    public Game getById(@PathVariable int id) {
        Game game = gameService.getById(id);

        if (game == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No game with id " + id);
        }

        return game;
    }

    // POST /games: @RequestBody turns the JSON body into a Game (deserialization).
    // @Valid checks the rules written on Game first; a broken rule answers 400.
    // A title that already exists answers 409 Conflict. Otherwise 201 Created.
    @PostMapping
    // Needs a valid token. Without one the answer is 401
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Game> create(@Valid @RequestBody Game game) {
        Game saved = gameService.create(game);

        if (saved == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A game with the title " + game.getTitle() + " already exists");
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // PUT /games/5 replaces game 5 and answers 200 with it, or 404 if it does not exist.
    @PutMapping("/{id}")
    // Needs a valid token. Without one the answer is 401
    @PreAuthorize("isAuthenticated()")
    public Game update(@PathVariable int id, @Valid @RequestBody Game game) {
        Game updated = gameService.update(id, game);

        if (updated == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No game with id " + id);
        }

        return updated;
    }

    // DELETE /games/5 answers 204 No Content: it worked, and there is nothing to send back.
    // An id that does not exist answers 404.
    @DeleteMapping("/{id}")
    // Needs a token whose role is ADMIN. A normal user gets 403
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        boolean deleted = gameService.delete(id);

        if (!deleted) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No game with id " + id);
        }

        return ResponseEntity.noContent().build();
    }
}
