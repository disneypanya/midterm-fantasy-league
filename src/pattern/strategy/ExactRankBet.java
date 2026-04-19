package pattern.strategy;

import model.ExamResult;

public class ExactRankBet implements Bet {
    private String player;
    private String subject;
    private int predictedRank;
    private int pointsAwarded;
    private boolean resolved = false;

    public ExactRankBet(String player, String subject, int predictedRank, int pointsAwarded) {
        this.player = player;
        this.subject = subject;
        this.predictedRank = predictedRank;
        this.pointsAwarded = pointsAwarded;
    }

    @Override
    public int calculatePoints(ExamResult results) {
        resolved = true;
        int actualRank = results.getRank(subject, player);
        if (actualRank == predictedRank) {
            return pointsAwarded;
        }
        return 0;
    }

    @Override
    public String getDescription() {
        return "exact rank bet: " + player + " in " + subject + " rank " + predictedRank;
    }

    @Override
    public boolean isResolved() {
        return resolved;
    }
}