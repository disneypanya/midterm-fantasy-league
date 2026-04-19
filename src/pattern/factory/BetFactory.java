package pattern.factory;

import pattern.strategy.Bet;
import pattern.strategy.ExactRankBet;
import pattern.strategy.HeadToHeadBet;
import pattern.strategy.OverUnderBet;
import pattern.strategy.LadderBet;
import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class BetFactory {

    public static class GameConfig {
        public List<String> players = new ArrayList<>();
        public List<Bet> bets = new ArrayList<>();
    }

    public static GameConfig loadConfigFromFile(String filepath) {
        GameConfig config = new GameConfig();
        try {
            String content = new String(Files.readAllBytes(Paths.get(filepath)));
            JSONObject rootConfig = new JSONObject(content);

            JSONArray playersArray = rootConfig.getJSONArray("players");
            for (int i = 0; i < playersArray.length(); i++) {
                config.players.add(playersArray.getString(i));
            }

            JSONArray betsArray = rootConfig.getJSONArray("bets");
            for (int i = 0; i < betsArray.length(); i++) {
                JSONObject obj = betsArray.getJSONObject(i);
                String type = obj.getString("type");

                switch (type) {
                    case "ExactRank":
                        config.bets.add(new ExactRankBet(
                                obj.getString("player"),
                                obj.getString("subject"),
                                obj.getInt("predictedRank"),
                                obj.getInt("pointsAwarded")
                        ));
                        break;

                    case "HeadToHead":
                        config.bets.add(new HeadToHeadBet(
                                obj.getString("player1"),
                                obj.getString("subject1"),
                                obj.getString("player2"),
                                obj.getString("subject2"),
                                obj.getString("predictedWinner"),
                                obj.getInt("pointsAwarded")
                        ));
                        break;

                    case "OverUnder":
                        config.bets.add(new OverUnderBet(
                                obj.getString("metricType"),
                                obj.getString("subject"),
                                obj.getDouble("targetValue"),
                                obj.getBoolean("betOver"),
                                obj.getInt("pointsAwarded")
                        ));
                        break;

                    case "Ladder":
                        JSONArray orderArray = obj.getJSONArray("predictedOrder");
                        List<String> predictedOrder = new ArrayList<>();
                        for (int j = 0; j < orderArray.length(); j++) {
                            predictedOrder.add(orderArray.getString(j));
                        }
                        config.bets.add(new LadderBet(
                                obj.getString("subject"),
                                predictedOrder
                        ));
                        break;

                    default:
                        System.out.println("unknown bet type in config: " + type);
                }
            }
        } catch (Exception e) {
            System.out.println("error reading the config file: " + e.getMessage());
        }
        return config;
    }
}