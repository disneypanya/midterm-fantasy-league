import core.GameController;
import model.ExamResult;
import model.Gambler;
import pattern.factory.BetFactory;
import pattern.strategy.Bet;
import pattern.strategy.ExactRankBet;
import pattern.strategy.HeadToHeadBet;
import pattern.strategy.OverUnderBet;
import pattern.strategy.LadderBet;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

public class FantasyLeagueApp extends JFrame {

    private GameController gameController;
    private List<String> allPlayers;

    private JTextField nameField;
    private JTextField rankInput;
    private JComboBox<String> headToHeadInput;
    private JComboBox<String> overUnderInput;
    private JComboBox<String>[] ladderInputs;

    public FantasyLeagueApp() {
        gameController = new GameController();

        // load the dynamic config
        BetFactory.GameConfig config = BetFactory.loadConfigFromFile("bets.json");
        allPlayers = config.players;
        String[] playerArray = allPlayers.toArray(new String[0]);

        setTitle("midterm fantasy league kiosk");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 750);
        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        mainPanel.add(new JLabel("enter your name:"));
        nameField = new JTextField();
        nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        mainPanel.add(nameField);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        mainPanel.add(new JLabel("bet 1: what is ten's exact global rank in calculus ii?"));
        rankInput = new JTextField();
        rankInput.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        mainPanel.add(rankInput);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        mainPanel.add(new JLabel("bet 2: who scores higher in english?"));
        String[] h2hPlayers = {"Disney", "Ice"};
        headToHeadInput = new JComboBox<>(h2hPlayers);
        headToHeadInput.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        mainPanel.add(headToHeadInput);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        mainPanel.add(new JLabel("bet 3: will physics b+ count be over or under 2.5?"));
        String[] options = {"Over", "Under"};
        overUnderInput = new JComboBox<>(options);
        overUnderInput.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        mainPanel.add(overUnderInput);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        mainPanel.add(new JLabel("bet 4: physics ii ladder (1st to " + allPlayers.size() + "th)"));
        ladderInputs = new JComboBox[allPlayers.size()];
        for (int i = 0; i < allPlayers.size(); i++) {
            ladderInputs[i] = new JComboBox<>(playerArray);
            ladderInputs[i].setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
            mainPanel.add(ladderInputs[i]);
        }
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        JButton submitButton = new JButton("submit predictions");
        submitButton.addActionListener(this::submitBets);
        mainPanel.add(submitButton);

        add(new JScrollPane(mainPanel), BorderLayout.CENTER);

        JPanel adminPanel = new JPanel();
        JButton adminButton = new JButton("admin resolve");
        adminButton.setForeground(Color.RED);
        adminButton.addActionListener(this::openAdminPanel);
        adminPanel.add(adminButton);
        add(adminPanel, BorderLayout.SOUTH);
    }

    private void submitBets(ActionEvent e) {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "please enter a name first.");
            return;
        }

        try {
            Gambler gambler = gameController.getOrCreateGambler(name);

            int rank = Integer.parseInt(rankInput.getText());
            Bet bet1 = new ExactRankBet("Ten", "Calculus II", rank, 2);

            String h2hWinner = (String) headToHeadInput.getSelectedItem();
            Bet bet2 = new HeadToHeadBet("Disney", "English", "Ice", "English", h2hWinner, 4);

            boolean isOver = overUnderInput.getSelectedItem().equals("Over");
            Bet bet3 = new OverUnderBet("B_PLUS_COUNT", "Physics", 2.5, isOver, 3);

            List<String> ladderPrediction = new ArrayList<>();
            for (int i = 0; i < allPlayers.size(); i++) {
                ladderPrediction.add((String) ladderInputs[i].getSelectedItem());
            }
            Bet bet4 = new LadderBet("Physics II", ladderPrediction);

            gameController.placeBet(gambler, bet1);
            gameController.placeBet(gambler, bet2);
            gameController.placeBet(gambler, bet3);
            gameController.placeBet(gambler, bet4);

            JOptionPane.showMessageDialog(this, "bets saved for " + name + "!");

            nameField.setText("");
            rankInput.setText("");
            headToHeadInput.setSelectedIndex(0);
            overUnderInput.setSelectedIndex(0);
            for (int i = 0; i < allPlayers.size(); i++) {
                ladderInputs[i].setSelectedIndex(0);
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "please enter a valid number for the rank.");
        }
    }

    private void openAdminPanel(ActionEvent e) {
        JTextField realRankField = new JTextField();
        JTextField disneyEnglishField = new JTextField();
        JTextField iceEnglishField = new JTextField();
        JTextField bPlusCountField = new JTextField();

        List<Object> messageList = new ArrayList<>();
        messageList.add("real rank for ten in calculus ii:");
        messageList.add(realRankField);
        messageList.add("real english score for disney:");
        messageList.add(disneyEnglishField);
        messageList.add("real english score for ice:");
        messageList.add(iceEnglishField);
        messageList.add("total number of b+ in physics:");
        messageList.add(bPlusCountField);

        messageList.add("--- physics ii actual scores ---");
        JTextField[] physFields = new JTextField[allPlayers.size()];
        for (int i = 0; i < allPlayers.size(); i++) {
            physFields[i] = new JTextField();
            messageList.add(allPlayers.get(i) + "'s score:");
            messageList.add(physFields[i]);
        }

        int option = JOptionPane.showConfirmDialog(this, messageList.toArray(), "enter official exam results", JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {
            try {
                ExamResult finalResults = new ExamResult();
                finalResults.setRank("Calculus II", "Ten", Integer.parseInt(realRankField.getText()));
                finalResults.setScore("English", "Disney", Double.parseDouble(disneyEnglishField.getText()));
                finalResults.setScore("English", "Ice", Double.parseDouble(iceEnglishField.getText()));
                finalResults.setBPlusCount("Physics", Integer.parseInt(bPlusCountField.getText()));

                for (int i = 0; i < allPlayers.size(); i++) {
                    finalResults.setScore("Physics II", allPlayers.get(i), Double.parseDouble(physFields[i].getText()));
                }

                gameController.resolveGame(finalResults);

                StringBuilder resultsText = new StringBuilder("final leaderboard:\n\n");
                for (Gambler g : gameController.getGamblers()) {
                    resultsText.append(g.getName()).append(": ").append(g.getTotalScore()).append(" points\n");
                }

                JOptionPane.showMessageDialog(this, resultsText.toString(), "results are in", JOptionPane.INFORMATION_MESSAGE);

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "invalid input. make sure all fields are numbers.");
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new FantasyLeagueApp().setVisible(true);
        });
    }
}