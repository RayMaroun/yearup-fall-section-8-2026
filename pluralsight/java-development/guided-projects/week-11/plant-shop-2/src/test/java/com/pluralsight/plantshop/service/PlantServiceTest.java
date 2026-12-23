package com.pluralsight.plantshop.service;

import com.pluralsight.plantshop.models.Plant;
import com.pluralsight.plantshop.repository.PlantRepository;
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

// Tests PlantService on its own: the repository is a stand-in, no database is used.
@ExtendWith(MockitoExtension.class)
class PlantServiceTest {
    @Mock
    private PlantRepository plantRepository;

    @Test
    public void getById_PlantExists_ReturnsThePlant() {
        // Arrange
        Plant fern = new Plant(1, "Boston Fern", "Fern", new BigDecimal("18.50"), 12, true);
        when(plantRepository.findById(1)).thenReturn(Optional.of(fern));
        PlantService plantService = new PlantService(plantRepository);

        // Act
        Plant actual = plantService.getById(1);

        // Assert
        assertEquals("Boston Fern", actual.getName());
    }

    @Test
    public void getById_UnknownId_ReturnsNull() {
        // Arrange
        when(plantRepository.findById(99)).thenReturn(Optional.empty());
        PlantService plantService = new PlantService(plantRepository);

        // Act
        Plant actual = plantService.getById(99);

        // Assert
        assertNull(actual);
    }

    @Test
    public void create_NameAlreadyExists_ReturnsNullAndSavesNothing() {
        // Arrange
        Plant fern = new Plant(0, "Boston Fern", "Fern", new BigDecimal("18.50"), 3, true);
        when(plantRepository.existsByName("Boston Fern")).thenReturn(true);
        PlantService plantService = new PlantService(plantRepository);

        // Act
        Plant actual = plantService.create(fern);

        // Assert
        assertNull(actual);
        verify(plantRepository, never()).save(any());
    }
}
