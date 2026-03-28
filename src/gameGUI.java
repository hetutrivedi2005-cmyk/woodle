import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;

class GameGUI {

    private JFrame frame;
    private JPanel gridPanel;
    private JTextField guessField;
    private JButton guessButton;
    private JLabel messageLabel;
    private JLabel wordLengthLabel;
    private GameLogic game;
    private int currentRow = 0;
    private int maxAttempts = 6;
    private JLabel[][] gridBoxes;

    public GameGUI(){
        game = new GameLogic();
        buildWindow();
    }

    private void buildWindow(){
        frame = new JFrame("Woodle - Word Guess Game");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 700);
        frame.setLayout(new BorderLayout(10, 10));
        frame.getContentPane().setBackground(new Color(18, 18, 19));

        JLabel title = new JLabel("WOODLE", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 36));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(15, 0, 5, 0));
        frame.add(title, BorderLayout.NORTH);

        wordLengthLabel = new JLabel(
                "Guess the " + game.getTargetLength() + "-letter word!",
                SwingConstants.CENTER
        );
        wordLengthLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        wordLengthLabel.setForeground(new Color(150, 150, 150));

        int cols = game.getTargetLength();
        gridPanel = new JPanel(new GridLayout(maxAttempts, cols, 5, 5));
        gridPanel.setBackground(new Color(18, 18, 19));
        gridPanel.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));

        gridBoxes = new JLabel[maxAttempts][cols];
        for(int row = 0; row < maxAttempts; row++){
            for(int col = 0; col < cols; col++){
                JLabel box = new JLabel("", SwingConstants.CENTER);
                box.setFont(new Font("Arial", Font.BOLD, 22));
                box.setForeground(Color.WHITE);
                box.setOpaque(true);
                box.setBackground(new Color(18, 18, 19));
                box.setBorder(BorderFactory.createLineBorder(new Color(58, 58, 60), 2));
                box.setPreferredSize(new Dimension(60, 60));
                gridBoxes[row][col] = box;
                gridPanel.add(box);
            }
        }

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(new Color(18, 18, 19));
        centerPanel.add(wordLengthLabel, BorderLayout.NORTH);
        centerPanel.add(gridPanel, BorderLayout.CENTER);
        frame.add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.setBackground(new Color(18, 18, 19));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 30, 15, 30));

        messageLabel = new JLabel("Type your guess and press Enter!", SwingConstants.CENTER);
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        messageLabel.setForeground(new Color(150, 150, 150));

        JPanel inputPanel = new JPanel(new BorderLayout(5, 0));
        inputPanel.setBackground(new Color(18, 18, 19));

        guessField = new JTextField();
        guessField.setFont(new Font("Arial", Font.BOLD, 18));
        guessField.setBackground(new Color(30, 30, 30));
        guessField.setForeground(Color.WHITE);
        guessField.setCaretColor(Color.WHITE);
        guessField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(58, 58, 60), 2),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        guessButton = new JButton("GUESS");
        guessButton.setFont(new Font("Arial", Font.BOLD, 14));
        guessButton.setBackground(new Color(83, 141, 78));
        guessButton.setForeground(Color.WHITE);
        guessButton.setFocusPainted(false);
        guessButton.setBorderPainted(false);
        guessButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        guessButton.setPreferredSize(new Dimension(90, 45));

        inputPanel.add(guessField, BorderLayout.CENTER);
        inputPanel.add(guessButton, BorderLayout.EAST);

        bottomPanel.add(messageLabel, BorderLayout.NORTH);
        bottomPanel.add(inputPanel, BorderLayout.CENTER);
        frame.add(bottomPanel, BorderLayout.SOUTH);

        guessButton.addActionListener(e -> handleGuess());
        guessField.addActionListener(e -> handleGuess());

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        guessField.requestFocus();
    }

    private void handleGuess(){
        String guess = guessField.getText().trim().toLowerCase();
        guessField.setText("");

        if(guess.isEmpty()) return;

        if(guess.length() != game.getTargetLength()){
            messageLabel.setText("Enter a " + game.getTargetLength() + "-letter word!");
            messageLabel.setForeground(new Color(220, 100, 100));
            return;
        }

        colorRow(guess);
        currentRow++;

        if(game.iscorrect(guess)){
            messageLabel.setText("You got it in " + currentRow + " attempt(s)!");
            messageLabel.setForeground(new Color(83, 141, 78));
            game.score++;
            guessButton.setEnabled(false);
            guessField.setEnabled(false);
            showEndDialog(true);
            return;
        }

        if(currentRow >= maxAttempts){
            messageLabel.setText("Game Over! Word was: " + game.getTargetWord().toUpperCase());
            messageLabel.setForeground(new Color(220, 100, 100));
            guessButton.setEnabled(false);
            guessField.setEnabled(false);
            showEndDialog(false);
            return;
        }

        int attemptsLeft = maxAttempts - currentRow;
        messageLabel.setText(attemptsLeft + " attempts left!");
        messageLabel.setForeground(new Color(150, 150, 150));
    }

    private void colorRow(String guess){
        String target = game.getTargetWord();
        char[] guessChars = guess.toCharArray();

        for(int col = 0; col < guessChars.length; col++){
            JLabel box = gridBoxes[currentRow][col];
            box.setText(String.valueOf(guessChars[col]).toUpperCase());

            Color boxColor;
            if(col < target.length() && guessChars[col] == target.charAt(col)){
                boxColor = new Color(83, 141, 78);   // green
            } else if(target.contains(String.valueOf(guessChars[col]))){
                boxColor = new Color(181, 159, 59);  // yellow
            } else {
                boxColor = new Color(58, 58, 60);    // grey
            }

            box.setBackground(boxColor);
            box.setBorder(BorderFactory.createLineBorder(boxColor, 2));
        }
    }

    private void showEndDialog(boolean won){
        String playerName = JOptionPane.showInputDialog(
                frame,
                "Enter your name for leaderboard:",
                "Save Score",
                JOptionPane.PLAIN_MESSAGE
        );

        if(playerName != null && !playerName.trim().isEmpty()){
            game.scoreManager.saveScore(playerName.trim(), game.score);
        }

        showLeaderboard();

        int choice = JOptionPane.showConfirmDialog(
                frame,
                won ? "Congratulations! Play again?" : "Better luck next time! Play again?",
                "Game Over",
                JOptionPane.YES_NO_OPTION
        );

        if(choice == JOptionPane.YES_OPTION){
            resetGUI();
        } else {
            System.exit(0);
        }
    }

    private void showLeaderboard(){
        StringBuilder sb = new StringBuilder();
        sb.append("LEADERBOARD\n");
        sb.append("──────────────────\n");

        try {
            BufferedReader br = new BufferedReader(new FileReader("scores.txt"));
            ArrayList<String> scores = new ArrayList<>();
            String line;
            while((line = br.readLine()) != null){
                if(!line.trim().isEmpty()) scores.add(line);
            }
            br.close();

            scores.sort((a, b) -> {
                try {
                    int sA = Integer.parseInt(a.split(" ")[2]);
                    int sB = Integer.parseInt(b.split(" ")[2]);
                    return sB - sA;
                } catch(NumberFormatException e){
                    return 0;
                }
            });

            if(scores.isEmpty()){
                sb.append("  No scores yet!");
            } else {
                for(String s : scores){
                    sb.append("  ").append(s).append("\n");
                }
            }
        } catch(Exception e){
            sb.append("  No scores yet!");
        }

        JOptionPane.showMessageDialog(
                frame, sb.toString(),
                "Leaderboard",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void resetGUI(){
        game.resetGame();
        currentRow = 0;

        for(int row = 0; row < maxAttempts; row++){
            for(int col = 0; col < gridBoxes[row].length; col++){
                gridBoxes[row][col].setText("");
                gridBoxes[row][col].setBackground(new Color(18, 18, 19));
                gridBoxes[row][col].setBorder(
                        BorderFactory.createLineBorder(new Color(58, 58, 60), 2)
                );
            }
        }

        wordLengthLabel.setText("Guess the " + game.getTargetLength() + "-letter word!");
        messageLabel.setText("Type your guess and press Enter!");
        messageLabel.setForeground(new Color(150, 150, 150));
        guessButton.setEnabled(true);
        guessField.setEnabled(true);
        guessField.requestFocus();
    }

    public static void main(String[] args){
        SwingUtilities.invokeLater(() -> new GameGUI());
    }
}
