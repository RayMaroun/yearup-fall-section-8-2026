package com.pluralsight.plantshop.repository;

import com.pluralsight.plantshop.models.Plant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Tests PlantRepository against a test database that lives only while the test runs.
@DataJpaTest
class PlantRepositoryTest {
    @Autowired
    private PlantRepository plantRepository;

    @Test
    public void findByCategory_TwoFernsAndOneSucculent_ReturnsTheTwoFerns() {
        // Arrange
        plantRepository.save(new Plant(0, "Boston Fern", "Fern", new BigDecimal("18.50"), 12, true));
        plantRepository.save(new Plant(0, "Maidenhair Fern", "Fern", new BigDecimal("15.00"), 0, true));
        plantRepository.save(new Plant(0, "Echeveria", "Succulent", new BigDecimal("7.25"), 30, true));

        // Act
        List<Plant> actual = plantRepository.findByCategory("Fern");

        // Assert
        assertEquals(2, actual.size());
    }
}
