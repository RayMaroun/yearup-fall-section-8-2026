package com.pluralsight.foodtruck.controllers;

import com.pluralsight.foodtruck.models.Truck;
import com.pluralsight.foodtruck.service.TruckService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Tests TruckController without starting the server. The service is a stand-in.
// addFilters = false: the security filters are left out, so no token is needed here.
@WebMvcTest(TruckController.class)
@AutoConfigureMockMvc(addFilters = false)
class TruckControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TruckService truckService;

    @Test
    void getById_ExistingId_Returns200WithTheTruck() throws Exception {
        // arrange
        Truck truck = new Truck(1, "Taco Loco", "Austin", "Mexican", "Street tacos.");
        when(truckService.getById(1)).thenReturn(truck);

        // act and assert
        mockMvc.perform(get("/trucks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Taco Loco"));
    }
}
