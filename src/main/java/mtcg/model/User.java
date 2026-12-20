package mtcg.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class User {
    private int id;
    private String username;
    private int coins;
    private int elo;
    private int wins;
    private int losses;
    private int draws;

    public User() {
    }

    public User(int id, String username, int coins, int elo, int wins, int losses, int draws) {
        this.id = id;
        this.username = username;
        this.coins = coins;
        this.elo = elo;
        this.wins = wins;
        this.losses = losses;
        this.draws = draws;
    }

    public int getGamesPlayed() {
        return wins + losses + draws;
    }

    @JsonIgnore
    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public int getCoins() {
        return coins;
    }

    public int getElo() {
        return elo;
    }

    public int getWins() {
        return wins;
    }

    public int getLosses() {
        return losses;
    }

    public int getDraws() {
        return draws;
    }
}
