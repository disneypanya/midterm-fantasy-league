package pattern.strategy;

import model.ExamResult;

public class OverUnderBet implements Bet {
    private String metricType;
    private String subject;
    private double targetValue;
    private boolean betOver;
    private int pointsAwarded;
    private boolean resolved = false;

    public OverUnderBet(String metricType, String subject, double targetValue, boolean betOver, int pointsAwarded) {
        this.metricType = metricType;
        this.subject = subject;
        this.targetValue = targetValue;
        this.betOver = betOver;
        this.pointsAwarded = pointsAwarded;
    }

    @Override
    public int calculatePoints(ExamResult results) {
        resolved = true;
        double actualValue = 0.0;

        if (metricType.equals("AVERAGE_SCORE")) {
            actualValue = results.getAverage(subject);
        } else if (metricType.equals("B_PLUS_COUNT")) {
            actualValue = results.getBPlusCount(subject);
        }

        boolean isActuallyOver = actualValue > targetValue;

        if (isActuallyOver == betOver) {
            return pointsAwarded;
        }
        return 0;
    }

    @Override
    public String getDescription() {
        String direction = betOver ? "over" : "under";
        return "over/under bet: " + metricType + " for " + subject + " " + direction + " " + targetValue;
    }

    @Override
    public boolean isResolved() {
        return resolved;
    }
}