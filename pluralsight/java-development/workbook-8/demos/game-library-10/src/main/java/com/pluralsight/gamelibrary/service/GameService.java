package com.pluralsight.gamelibrary.service;

import com.pluralsight.gamelibrary.models.Game;
import com.pluralsight.gamelibrary.repository.GameRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

// The service holds the work on games. The controller only handles requests
// and answers; it asks the service, and the service asks the repository.
// @Service: Spring creates one of these at startup (a bean) and hands it to
// every class that asks for it in its constructor.
@Service
public class GameService {
    private final GameRepository gameRepository;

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

    // One search for every combination of filters. Each filter is optional:
    // a null value means "do not filter on this", so that line lets every game through.
    // BigDecimal is compared with compareTo, never with == or equals.
    public List<Game> search(String genre, BigDecimal minPrice, BigDecimal maxPrice, Integer releaseYear, Boolean multiplayer) {
        List<Game> games = gameRepository.findAll();

        return games.stream()
                .filter(game -> genre == null || game.getGenre().equalsIgnoreCase(genre))
                .filter(game -> minPrice == null || game.getPrice().compareTo(minPrice) >= 0)
                .filter(game -> maxPrice == null || game.getPrice().compareTo(maxPrice) <= 0)
                .filter(game -> releaseYear == null || game.getReleaseYear() == releaseYear)
                .filter(game -> multiplayer == null || game.isMultiplayer() == multiplayer)
                .collect(Collectors.toList());
    }

    // null when a game with this title already exists: nothing is saved
    public Game create(Game game) {
        if (gameRepository.existsByTitle(game.getTitle())) {
            return null;
        }

        // save inserts when the id is 0 and updates when the id exists. Setting the id
        // to 0 makes sure a POST always creates a new row, whatever id the body carried.
        game.setGameId(0);
        return gameRepository.save(game);
    }

    // Returns null when there is no game with this id. findById gives an Optional
    // (a box that may be empty); orElse(null) opens it.
    public Game update(int id, Game game) {
        Game existing = gameRepository.findById(id).orElse(null);
        if (existing == null) {
            return null;
        }

        // PUT replaces the whole game, so every field is copied, not only the changed ones.
        existing.setTitle(game.getTitle());
        existing.setGenre(game.getGenre());
        existing.setPrice(game.getPrice());
        existing.setReleaseYear(game.getReleaseYear());
        existing.setMultiplayer(game.isMultiplayer());

        // existing carries its id, so save runs an UPDATE on that row.
        return gameRepository.save(existing);
    }

    // Returns false when there was nothing to delete, so the controller can answer 404.
    public boolean delete(int id) {
        if (!gameRepository.existsById(id)) {
            return false;
        }

        gameRepository.deleteById(id);
        return true;
    }
}
