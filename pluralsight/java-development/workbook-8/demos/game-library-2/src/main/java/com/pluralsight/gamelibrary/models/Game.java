package com.pluralsight.gamelibrary.models;

import java.math.BigDecimal;

// One game in the library. Each object becomes one JSON object in the answer.
public class Game {
    private int gameId;
    private String title;
    private String genre;
    private BigDecimal price;
    private int releaseYear;
    private boolean multiplayer;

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

    // The getters are what turns a Game into JSON: each getter becomes one key.
    // A class without getters would come out as an empty object: {}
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
