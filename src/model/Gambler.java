package model;

public class Gambler {
    private String name;
    private int totalScore;

    public Gambler(String name) {
        this.name = name;
        this.totalScore = 0;
    }

    public String getName() {
        return name;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public void addPoints(int points) {
        this.totalScore += points;
    }
}