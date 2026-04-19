package pattern.observer;

import model.ExamResult;
import model.Gambler;
import pattern.strategy.Bet;

import java.util.HashMap;
import java.util.Map;

public class ScoreAnnouncer {
    private Map<Bet, Gambler> betLedger = new HashMap<>();

    public void registerBet(Bet bet, Gambler gambler) {
        betLedger.put(bet, gambler);
    }

    public void announceScores(ExamResult finalResults) {
        System.out.println("scores are in. resolving all bets...");

        for (Map.Entry<Bet, Gambler> entry : betLedger.entrySet()) {
            Bet bet = entry.getKey();
            Gambler gambler = entry.getValue();

            if (!bet.isResolved()) {
                int earnedPoints = bet.calculatePoints(finalResults);
                if (earnedPoints > 0) {
                    gambler.addPoints(earnedPoints);
                }
            }
        }
    }
}