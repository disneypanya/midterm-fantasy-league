package core;

import model.ExamResult;
import model.Gambler;
import pattern.observer.ScoreAnnouncer;
import pattern.strategy.Bet;

import java.util.ArrayList;
import java.util.List;

public class GameController {
    private List<Gambler> gamblers;
    private ScoreAnnouncer scoreAnnouncer;

    public GameController() {
        this.gamblers = new ArrayList<>();
        this.scoreAnnouncer = new ScoreAnnouncer();
    }

    public Gambler getOrCreateGambler(String name) {
        for (Gambler g : gamblers) {
            if (g.getName().equalsIgnoreCase(name)) {
                return g;
            }
        }
        Gambler newGambler = new Gambler(name);
        gamblers.add(newGambler);
        return newGambler;
    }

    public void placeBet(Gambler gambler, Bet bet) {
        scoreAnnouncer.registerBet(bet, gambler);
    }

    public void resolveGame(ExamResult finalResults) {
        scoreAnnouncer.announceScores(finalResults);
        printLeaderboard();
    }

    public void printLeaderboard() {
        System.out.println("\n--- final leaderboard ---");

        gamblers.stream()
                .sorted((g1, g2) -> Integer.compare(g2.getTotalScore(), g1.getTotalScore()))
                .forEach(g -> System.out.println(g.getName() + ": " + g.getTotalScore() + " points"));

        System.out.println("-------------------------");
    }

    public List<Gambler> getGamblers() {
        return gamblers;
    }
}