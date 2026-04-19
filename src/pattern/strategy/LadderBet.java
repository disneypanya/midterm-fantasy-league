package pattern.strategy;

import model.ExamResult;

import java.util.ArrayList;
import java.util.List;

public class LadderBet implements Bet {
    private String subject;
    private List<String> predictedOrder;
    private boolean resolved = false;

    // The points awarded for guessing the exact position correctly, based on the betting card
    private static final int[] SLOT_POINTS = {2, 3, 4, 4, 3, 2};
    private static final int FLAWLESS_BONUS = 6;

    public LadderBet(String subject, List<String> predictedOrder) {
        this.subject = subject;
        this.predictedOrder = predictedOrder;
    }

    @Override
    public int calculatePoints(ExamResult results) {
        resolved = true;

        // We need to figure out the actual relative order of the predicted players
        List<String> actualOrder = new ArrayList<>(predictedOrder);

        // Sort the players by their actual scores in descending order (highest to lowest)
        actualOrder.sort((p1, p2) -> {
            double score1 = results.getScore(subject, p1);
            double score2 = results.getScore(subject, p2);
            return Double.compare(score2, score1);
        });

        int totalPoints = 0;
        int exactMatches = 0;

        // Compare the predicted order to the actual order
        for (int i = 0; i < predictedOrder.size(); i++) {
            if (i < SLOT_POINTS.length && predictedOrder.get(i).equals(actualOrder.get(i))) {
                totalPoints += SLOT_POINTS[i];
                exactMatches++;
            }
        }

        // Add the flawless sequence bonus if they got all 6 right
        if (exactMatches == 6) {
            totalPoints += FLAWLESS_BONUS;
        }

        return totalPoints;
    }

    @Override
    public String getDescription() {
        return "ladder bet for " + subject + ": " + String.join(", ", predictedOrder);
    }

    @Override
    public boolean isResolved() {
        return resolved;
    }
}