package com.pluralsight.gamelibrary.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

// One game in the library, and one row of the games table.
// Code first: we write this class, and Hibernate creates the table from it.
// @Entity: this class is mapped to a table. @Table gives the table its name,
// @Column gives each field its column name.
@Entity
@Table(name = "games")
public class Game {
    // The primary key. IDENTITY means MySQL gives the number itself (AUTO_INCREMENT),
    // so we never choose an id when we create a game.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "game_id")
    private int gameId;

    // Validation rules (constraints). The controller checks them wherever @Valid is
    // written, before our code runs, and answers 400 when one is broken.
    @NotBlank(message = "Title is required")
    @Column(name = "title")
    private String title;

    @NotBlank(message = "Genre is required")
    @Column(name = "genre")
    private String genre;

    @NotNull(message = "Price is required")
    @Min(value = 0, message = "Price cannot be negative")
    @Column(name = "price")
    private BigDecimal price;

    @Min(value = 1970, message = "Release year must be 1970 or later")
    @Column(name = "release_year")
    private int releaseYear;

    @Column(name = "multiplayer")
    private boolean multiplayer;

    // JPA needs the empty constructor: it creates an empty Game, then fills each
    // field from the columns of the row. Jackson does the same with a JSON body.
    public Game() {
    }

    public Game(int gameId, String title, String genre, BigDecimal price, int releaseYear, boolean multiplayer) {
        this.gameId = gameId;
        this.title = title;
        this.genre = genre;
        this.price = price;
        this.releaseYear = releaseYear;
        this.multiplayer = multiplayer;
    }

    public int getGameId() {
        return gameId;
    }

    public void setGameId(int gameId) {
        this.gameId = gameId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getReleaseYear() {
        return releaseYear;
    }

    public void setReleaseYear(int releaseYear) {
        this.releaseYear = releaseYear;
    }

    public boolean isMultiplayer() {
        return multiplayer;
    }

    public void setMultiplayer(boolean multiplayer) {
        this.multiplayer = multiplayer;
    }
}
