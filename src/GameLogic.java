import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

class GameLogic {
    private ArrayList<String> wordList;
    private String targetword;
    private int maxattmpts = 6;
    public int score = 0;
    public ScoreManager scoreManager = new ScoreManager();
    public String playerName;

    public GameLogic(){
        wordList = new ArrayList<>();
        loadwords();
        targetword = pickRandomWord();
    }

    private void loadwords(){
        try {
            BufferedReader br = new BufferedReader(new FileReader("words.txt"));
            String word;
            while((word = br.readLine()) != null){
                if(!word.trim().isEmpty()){
                    wordList.add(word.trim().toLowerCase());
                }
            }
            br.close();
            System.out.println("Loaded " + wordList.size() + " words!");
        } catch(IOException e){
            // fallback words if file missing
            System.out.println("words.txt not found! Using backup words.");
            wordList.add("messi");
            wordList.add("pedri");
            wordList.add("salah");
            wordList.add("silva");
            wordList.add("kante");
        }
    }

    private String pickRandomWord(){
        Random rand = new Random();
        return wordList.get(rand.nextInt(wordList.size()));
    }

    public void resetGame(){
        targetword = pickRandomWord();
    }

    public int getTargetLength(){
        return targetword.length();
    }

    public String getTargetWord(){
        return targetword;
    }

    public synchronized String checkGuess(String guess){
        guess = guess.toLowerCase();
        if(guess.length() != targetword.length()){
            return "WRONGLEN";
        }
        char[] target = targetword.toCharArray();
        char[] guessarr = guess.toCharArray();
        StringBuilder result = new StringBuilder();

        for(int i = 0; i < targetword.length(); i++){
            if(guessarr[i] == target[i]){
                result.append("✅");
            } else if(targetword.contains(String.valueOf(guessarr[i]))){
                result.append("🟡");
            } else {
                result.append("❌");
            }
        }
        return result.toString();
    }

    public boolean iscorrect(String guess){
        return guess.equalsIgnoreCase(targetword);
    }

    public void startGame(Scanner sc){
        System.out.print("Enter your name: ");
        playerName = sc.nextLine().trim();
        scoreManager.showLeaderboard();
        System.out.println("Welcome " + playerName + "!");
        System.out.println("Guess the " + targetword.length() + "-letter word. You have " + maxattmpts + " attempts.\n");

        for(int attmpts = 1; attmpts <= maxattmpts; attmpts++){
            System.out.print("Attempt " + attmpts + "/" + maxattmpts + " -> ");
            String guess = sc.nextLine().trim().toLowerCase();

            if(guess.length() != targetword.length()){
                System.out.println("Enter a " + targetword.length() + "-letter word!\n");
                attmpts--;
                continue;
            }

            String hint = checkGuess(guess);
            System.out.println("HINT: " + hint + "\n");

            if(iscorrect(guess)){
                score++;
                System.out.println("You got it in " + attmpts + " attempt(s)!");
                return;
            }
        }
        System.out.println("Game Over! Word was: " + targetword.toUpperCase());
        System.out.println("Score: " + score);
    }

    public static void main(String[] args){
        Scanner sc = new Scanner(System.in);
        GameLogic game = new GameLogic();

        while(true){
            game.startGame(sc);
            System.out.print("\nPlay again? (yes/no) -> ");
            String choice = sc.nextLine().trim();
            if(!choice.equalsIgnoreCase("yes")){
                System.out.println("Final Score: " + game.score);
                game.scoreManager.saveScore(game.playerName, game.score);
                break;
            }
            game.resetGame();
        }
        sc.close();
    }
}