package pattern.strategy;

import model.ExamResult;

public class HeadToHeadBet implements Bet {
    private String player1;
    private String subject1;
    private String player2;
    private String subject2;
    private String predictedWinner;
    private int pointsAwarded;
    private boolean resolved = false;

    public HeadToHeadBet(String player1, String subject1, String player2, String subject2, String predictedWinner, int pointsAwarded) {
        this.player1 = player1;
        this.subject1 = subject1;
        this.player2 = player2;
        this.subject2 = subject2;
        this.predictedWinner = predictedWinner;
        this.pointsAwarded = pointsAwarded;
    }

    @Override
    public int calculatePoints(ExamResult results) {
        resolved = true;
        double score1 = results.getScore(subject1, player1);
        double score2 = results.getScore(subject2, player2);

        String actualWinner = (score1 > score2) ? player1 : player2;

        if (score1 == score2) {
            return 0;
        }

        if (actualWinner.equals(predictedWinner)) {
            return pointsAwarded;
        }
        return 0;
    }

    @Override
    public String getDescription() {
        return "head to head: " + player1 + " vs " + player2;
    }

    @Override
    public boolean isResolved() {
        return resolved;
    }
}