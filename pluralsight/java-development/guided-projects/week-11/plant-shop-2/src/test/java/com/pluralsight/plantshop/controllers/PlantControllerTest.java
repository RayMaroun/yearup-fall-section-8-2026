package com.pluralsight.plantshop.controllers;

import com.pluralsight.plantshop.models.Plant;
import com.pluralsight.plantshop.service.PlantService;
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

// Tests PlantController: requests are sent without starting the server.
@WebMvcTest(PlantController.class)
class PlantControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PlantService plantService;

    @Test
    public void getById_PlantExists_Returns200AndThePlant() throws Exception {
        // Arrange
        Plant fern = new Plant(1, "Boston Fern", "Fern", new BigDecimal("18.50"), 12, true);
        when(plantService.getById(1)).thenReturn(fern);

        // Act and Assert
        mockMvc.perform(get("/plants/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Boston Fern"));
    }

    @Test
    public void getById_UnknownId_Returns404() throws Exception {
        // Arrange
        when(plantService.getById(99)).thenReturn(null);

        // Act and Assert
        mockMvc.perform(get("/plants/99"))
                .andExpect(status().isNotFound());
    }
}
