package com.pluralsight.sneakerdrops.repository;

import com.pluralsight.sneakerdrops.models.Sneaker;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Tests for the data layer: the repository against a test database (H2, in memory).
// @DataJpaTest starts only JPA and the repositories. Before each test, @Sql loads a few rows;
// after each test, everything is rolled back, so every test starts from the same rows.
@DataJpaTest
@Sql(scripts = "classpath:test-sneakers.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class SneakerRepositoryTest {

    @Autowired
    private SneakerRepository sneakerRepository;

    @Test
    void findByBrand_ExistingBrand_ReturnsOnlyThatBrand() {
        // act
        List<Sneaker> sneakers = sneakerRepository.findByBrand("Nike");

        // assert: the two Nike rows, and nothing else
        assertEquals(2, sneakers.size());
        for (Sneaker sneaker : sneakers) {
            assertEquals("Nike", sneaker.getBrand());
        }
    }
}
