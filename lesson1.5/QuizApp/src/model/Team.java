package model;

import java.io.Serializable;

public class Team implements Serializable {
    private final String name;
    private int score;

    public Team(String name) {
        this.name = name;
        this.score = 0;
    }

    public String getName() {
        return name;
    }

    public int getScore() {
        return score;
    }

    // Единственный метод изменения состояния
    public void addScore(int points) {
        this.score += points;
    }

    @Override
    public String toString() {
        return name + " (Счет: " + score + ")";
    }
}