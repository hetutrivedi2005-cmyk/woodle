import java.io.FileWriter;
import java.io.BufferedWriter;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

class ScoreManager {

    private String filename = "scores.txt";

    public void saveScore(String playerName, int score){
        try {
            FileWriter fw = new FileWriter(filename, true);
            BufferedWriter bw = new BufferedWriter(fw);
            bw.write(playerName + " - " + score + " points");
            bw.newLine();
            bw.close();
            System.out.println("Score saved!");
        } catch(IOException e){
            System.out.println("Could not save score: " + e.getMessage());
        }
    }

    public void showLeaderboard(){
        try {
            BufferedReader br = new BufferedReader(new FileReader(filename));
            String line;
            ArrayList<String> scores = new ArrayList<>();
            while((line = br.readLine()) != null){
                if(!line.trim().isEmpty()){
                    scores.add(line);
                }
            }
            br.close();

            scores.sort((a, b) -> {
                try {
                    int scoreA = Integer.parseInt(a.split(" ")[2]);
                    int scoreB = Integer.parseInt(b.split(" ")[2]);
                    return scoreB - scoreA;
                } catch(NumberFormatException e){
                    return 0;
                }
            });

            System.out.println("\nLEADERBOARD");
            System.out.println("──────────────────");
            if(scores.isEmpty()){
                System.out.println("  No scores yet!");
            } else {
                for(String s : scores){
                    System.out.println("  " + s);
                }
            }
            System.out.println("──────────────────\n");

        } catch(IOException e){
            System.out.println("No scores yet!\n");
        }
    }
}