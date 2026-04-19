package model;

import java.util.HashMap;
import java.util.Map;

public class ExamResult {
    private Map<String, Map<String, Double>> scores = new HashMap<>();
    private Map<String, Map<String, Integer>> ranks = new HashMap<>();
    private Map<String, Integer> bPlusCounts = new HashMap<>();
    private Map<String, Double> averages = new HashMap<>();

    public void setScore(String subject, String player, double score) {
        scores.computeIfAbsent(subject, k -> new HashMap<>()).put(player, score);
    }

    public double getScore(String subject, String player) {
        return scores.getOrDefault(subject, new HashMap<>()).getOrDefault(player, 0.0);
    }

    public void setRank(String subject, String player, int rank) {
        ranks.computeIfAbsent(subject, k -> new HashMap<>()).put(player, rank);
    }

    public int getRank(String subject, String player) {
        return ranks.getOrDefault(subject, new HashMap<>()).getOrDefault(player, -1);
    }

    public void setBPlusCount(String subject, int count) {
        bPlusCounts.put(subject, count);
    }

    public int getBPlusCount(String subject) {
        return bPlusCounts.getOrDefault(subject, 0);
    }

    public void setAverage(String subject, double average) {
        averages.put(subject, average);
    }

    public double getAverage(String subject) {
        return averages.getOrDefault(subject, 0.0);
    }
}