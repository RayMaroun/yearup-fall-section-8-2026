package com.pluralsight.gamelibrary.controllers;

import com.pluralsight.gamelibrary.models.Game;
import com.pluralsight.gamelibrary.service.GameService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Tests the web layer only (@WebMvcTest): MockMvc sends a request to the controller
// without starting the server, and we check the status and the JSON that come out.
@WebMvcTest(GameController.class)
class GameControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // A mock service: Spring puts it in the controller's constructor instead of the real one.
    @MockitoBean
    private GameService gameService;

    @Test
    void getById_ExistingId_Returns200WithGame() throws Exception {
        // Arrange
        Game hades = new Game(2, "Hades", "Action", new BigDecimal("24.99"), 2020, false);
        when(gameService.getById(2)).thenReturn(hades);

        // Act and Assert
        mockMvc.perform(get("/games/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Hades"));
    }

    @Test
    void getById_UnknownId_Returns404() throws Exception {
        // Arrange
        when(gameService.getById(9999)).thenReturn(null);

        // Act and Assert
        mockMvc.perform(get("/games/9999"))
                .andExpect(status().isNotFound());
    }
}
