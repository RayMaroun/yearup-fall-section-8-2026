package com.pluralsight.sneakerdrops.service;

import com.pluralsight.sneakerdrops.models.Sneaker;
import com.pluralsight.sneakerdrops.repository.SneakerRepository;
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

// Unit tests for the SneakerService, on its own: no Spring, no MySQL.
// The repository is a mock (a stand-in): each test decides what it answers.
// This works because the service receives its repository in its constructor.
@ExtendWith(MockitoExtension.class)
class SneakerServiceTest {

    @Mock
    private SneakerRepository sneakerRepository;

    private SneakerService sneakerService;

    @BeforeEach
    void setUp() {
        sneakerService = new SneakerService(sneakerRepository);
    }

    @Test
    void getById_ExistingId_ReturnsSneaker() {
        // arrange: the repository has sneaker 1
        Sneaker sneaker = new Sneaker(1, "Nike", "Air Max 90", new BigDecimal("130.00"), 2020, false);
        when(sneakerRepository.findById(1)).thenReturn(Optional.of(sneaker));

        // act
        Sneaker actual = sneakerService.getById(1);

        // assert: the service gives back the sneaker the repository gave it
        assertEquals(1, actual.getSneakerId());
        assertEquals("Air Max 90", actual.getModel());
    }

    @Test
    void getById_UnknownId_ReturnsNull() {
        // arrange: the repository has no sneaker 999, so it answers an empty Optional
        when(sneakerRepository.findById(999)).thenReturn(Optional.empty());

        // act
        Sneaker actual = sneakerService.getById(999);

        // assert
        assertNull(actual);
    }

    @Test
    void create_DuplicateSneaker_ReturnsNullAndSavesNothing() {
        // arrange: a sneaker with this brand and model is already in the table
        Sneaker sneaker = new Sneaker(0, "Nike", "Air Max 90", new BigDecimal("130.00"), 2020, false);
        when(sneakerRepository.existsByBrandAndModel("Nike", "Air Max 90")).thenReturn(true);

        // act
        Sneaker actual = sneakerService.create(sneaker);

        // assert: refused, and save was never called
        assertNull(actual);
        verify(sneakerRepository, never()).save(any(Sneaker.class));
    }
}
