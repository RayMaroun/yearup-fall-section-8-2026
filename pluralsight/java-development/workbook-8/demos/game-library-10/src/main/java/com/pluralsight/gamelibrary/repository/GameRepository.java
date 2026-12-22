package com.pluralsight.gamelibrary.repository;

import com.pluralsight.gamelibrary.models.Game;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.List;

// The repository talks to the games table. We write only the interface:
// Spring writes the class at startup, with findAll, findById, save, deleteById,
// existsById and count already inside.
public interface GameRepository extends JpaRepository<Game, Integer> {

    // Finder methods: Spring reads the method name and writes the query.
    // findBy + the field name (as in the class, not the column) + an optional keyword.
    // A typo in the field name stops the app at startup, with an error naming it.
    // Becomes: SELECT ... FROM games WHERE genre = ?
    List<Game> findByGenre(String genre);

    // Becomes: SELECT ... FROM games WHERE price < ?
    List<Game> findByPriceLessThan(BigDecimal price);

    // Becomes a query on the title that only answers true or false.
    boolean existsByTitle(String title);
}
