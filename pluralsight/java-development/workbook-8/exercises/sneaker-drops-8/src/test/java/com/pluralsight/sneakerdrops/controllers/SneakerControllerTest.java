package com.pluralsight.sneakerdrops.controllers;

import com.pluralsight.sneakerdrops.models.Sneaker;
import com.pluralsight.sneakerdrops.service.SneakerService;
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

// Tests for the web layer: requests sent to the SneakerController without starting the server.
// @WebMvcTest starts only the controller; the service is a mock, so no database is needed.
// MockMvc sends the request and checks the status and the JSON of the answer.
@WebMvcTest(SneakerController.class)
class SneakerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SneakerService sneakerService;

    @Test
    void getById_ExistingId_Returns200WithModel() throws Exception {
        // arrange
        Sneaker sneaker = new Sneaker(1, "Nike", "Air Max 90", new BigDecimal("130.00"), 2020, false);
        when(sneakerService.getById(1)).thenReturn(sneaker);

        // act and assert
        mockMvc.perform(get("/sneakers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model").value("Air Max 90"));
    }

    @Test
    void getById_UnknownId_Returns404() throws Exception {
        // arrange: the service finds nothing
        when(sneakerService.getById(999)).thenReturn(null);

        // act and assert
        mockMvc.perform(get("/sneakers/999"))
                .andExpect(status().isNotFound());
    }
}
