package com.pluralsight.gamelibrary.repository;

import com.pluralsight.gamelibrary.models.Game;
import org.springframework.data.jpa.repository.JpaRepository;

// The repository talks to the games table. We write only the interface:
// Spring writes the class at startup, with findAll, findById, save, deleteById,
// existsById and count already inside.
// <Game, Integer>: the entity, and the type of its id. Between the angle brackets
// Java accepts only object types, so the int id is written Integer here.
public interface GameRepository extends JpaRepository<Game, Integer> {
}
