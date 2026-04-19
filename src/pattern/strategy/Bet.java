package pattern.strategy;

import model.ExamResult;

public interface Bet {
    int calculatePoints(ExamResult results);
    String getDescription();
    boolean isResolved();
}