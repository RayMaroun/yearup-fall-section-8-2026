package com.pluralsight.gamelibrary.service;

import com.pluralsight.gamelibrary.models.Game;
import com.pluralsight.gamelibrary.repository.GameRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Unit tests for the service alone. The repository is replaced by a mock, a stand-in
// whose answers we decide with when(...).thenReturn(...). No database, no server.
@ExtendWith(MockitoExtension.class)
class GameServiceTest {

    @Mock
    private GameRepository gameRepository;

    private GameService gameService;

    // Because the service receives its repository in the constructor, the test can
    // hand it the mock. This is what constructor injection makes possible.
    @BeforeEach
    void setUp() {
        gameService = new GameService(gameRepository);
    }

    @Test
    void getById_ExistingId_ReturnsGame() {
        // Arrange
        Game hades = new Game(2, "Hades", "Action", new BigDecimal("24.99"), 2020, false);
        when(gameRepository.findById(2)).thenReturn(Optional.of(hades));

        // Act
        Game actual = gameService.getById(2);

        // Assert
        assertEquals("Hades", actual.getTitle());
    }

    @Test
    void getById_UnknownId_ReturnsNull() {
        // Arrange
        when(gameRepository.findById(9999)).thenReturn(Optional.empty());

        // Act
        Game actual = gameService.getById(9999);

        // Assert
        assertNull(actual);
    }

    @Test
    void create_DuplicateTitle_ReturnsNullAndSavesNothing() {
        // Arrange
        Game copy = new Game(0, "Hades", "Action", new BigDecimal("24.99"), 2020, false);
        when(gameRepository.existsByTitle("Hades")).thenReturn(true);

        // Act
        Game actual = gameService.create(copy);

        // Assert
        assertNull(actual);
        verify(gameRepository, never()).save(any(Game.class));
    }
}
