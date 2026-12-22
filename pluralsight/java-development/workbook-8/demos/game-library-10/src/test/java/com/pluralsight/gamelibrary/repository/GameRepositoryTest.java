package com.pluralsight.gamelibrary.repository;

import com.pluralsight.gamelibrary.models.Game;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Tests the data layer (@DataJpaTest) against a test database: H2, a database that
// lives in memory while the tests run. MySQL is never touched.
// The rows come from src/test/resources/test-games.sql, loaded before every test.
// Each test is rolled back at the end, so every test starts from the same rows.
@DataJpaTest
@Sql(scripts = "classpath:test-games.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class GameRepositoryTest {

    @Autowired
    private GameRepository gameRepository;

    @Test
    void findByGenre_ExistingGenre_ReturnsOnlyThatGenre() {
        // Act
        List<Game> actual = gameRepository.findByGenre("Action");

        // Assert
        assertEquals(2, actual.size());
        for (Game game : actual) {
            assertEquals("Action", game.getGenre());
        }
    }

    @Test
    void findByGenre_UnknownGenre_ReturnsEmptyList() {
        // Act
        List<Game> actual = gameRepository.findByGenre("Horror");

        // Assert
        assertEquals(0, actual.size());
    }
}
