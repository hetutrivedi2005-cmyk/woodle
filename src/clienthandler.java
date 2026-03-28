import java.io.*;
import java.net.Socket;

class ClientHandler implements Runnable {

    private Socket clientSocket;
    private GameLogic game;
    private int playerNumber;
    private PrintWriter out;
    private String playerName;
    private volatile boolean guessReceived = false;
    private static final int TIME_LIMIT = 15;

    public ClientHandler(Socket socket, GameLogic game, int playerNumber){
        this.clientSocket = socket;
        this.game = game;
        this.playerNumber = playerNumber;
    }

    @Override
    public void run(){
        try {
            out = new PrintWriter(clientSocket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(clientSocket.getInputStream())
            );

            Server.allPlayers.add(out);

            // get player name
            playerName = in.readLine();
            System.out.println("Player " + playerNumber + " name: " + playerName);
            Server.broadcast(playerName + " joined the game!");

            out.println("Welcome " + playerName + "!");
            out.println("Guess the " + game.getTargetLength() + "-letter word. You have 6 attempts.");
            out.println("You have " + TIME_LIMIT + " seconds per guess!");

            // show leaderboard
            out.println("──────────────────");
            out.println("LEADERBOARD");
            try {
                BufferedReader br = new BufferedReader(new FileReader("scores.txt"));
                String line;
                while((line = br.readLine()) != null){
                    out.println("  " + line);
                }
                br.close();
            } catch(Exception e){
                out.println("  No scores yet!");
            }
            out.println("──────────────────");
            out.println("START");

            String guess;
            int attempts = 0;
            int maxAttempts = 6;

            while(attempts < maxAttempts){
                attempts++;
                guessReceived = false;

                // timer thread
                Thread timer = new Thread(() -> {
                    try {
                        for(int i = TIME_LIMIT; i > 0; i--){
                            if(guessReceived) return;
                            out.println("TIMER:" + i);
                            Thread.sleep(1000);
                        }
                        if(!guessReceived){
                            out.println("TIMEOUT");
                            out.println("GAMEOVER:" + game.getTargetWord());
                            Server.broadcast(playerName + " ran out of time!");
                            Server.broadcast("RESTART");
                        }
                    } catch(InterruptedException e){
                        Thread.currentThread().interrupt();
                    }
                });
                timer.start();

                guess = in.readLine();
                guessReceived = true;
                timer.interrupt();

                if(guess == null) break;

                if(game.iscorrect(guess)){
                    out.println("WIN in " + attempts + " attempts!");
                    Server.broadcast(playerName + " won in " + attempts + " attempts!");
                    Server.scoreManager.saveScore(playerName, attempts);
                    System.out.println(playerName + " won!");
                    Server.broadcast("RESTART");
                    break;
                }

                String hint = game.checkGuess(guess);
                int attemptsLeft = maxAttempts - attempts;

                if(hint.equals("WRONGLEN")){
                    out.println("HINT:Enter a " + game.getTargetLength() + "-letter word! (" + attemptsLeft + " left)");
                    attempts--;
                } else {
                    out.println("HINT:" + hint + " (" + attemptsLeft + " attempts left)");
                }

                if(attempts >= maxAttempts){
                    Server.broadcast(playerName + " ran out of attempts!");
                    out.println("GAMEOVER:" + game.getTargetWord());
                    Server.broadcast("RESTART");
                    break;
                }
            }

            Server.allPlayers.remove(out);
            in.close();
            out.close();
            clientSocket.close();
            System.out.println(playerName + " disconnected.");
            Server.playerFinished(game);

        } catch(IOException e){
            System.out.println("Player " + playerNumber + " error: " + e.getMessage());
        }
    }
}