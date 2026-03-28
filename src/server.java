import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.io.IOException;
import java.util.ArrayList;

class Server {

    private static final int PORT = 1234;
    private static final int MAX_PLAYERS = 4;

    static int activePlayers = 0;
    static ArrayList<PrintWriter> allPlayers = new ArrayList<>();
    static ScoreManager scoreManager = new ScoreManager();

    public static synchronized void broadcast(String message){
        for(PrintWriter player : allPlayers){
            player.println(message);
        }
    }

    public static synchronized void playerFinished(GameLogic game){
        activePlayers--;
        if(activePlayers == 0){
            System.out.println("\nAll players done! Starting new game...\n");
            game.resetGame();
        }
    }

    public static void main(String[] args){
        System.out.println("Server starting...");

        try {
            ServerSocket serverSocket = new ServerSocket(PORT);
            System.out.println("Server started on port " + PORT);
            System.out.println("Waiting for players...\n");

            GameLogic game = new GameLogic();
            System.out.println("Target word set! (" + game.getTargetLength() + " letters)");

            int playerCount = 0;

            while(true){
                Socket clientSocket = serverSocket.accept();

                if(activePlayers >= MAX_PLAYERS){
                    PrintWriter reject = new PrintWriter(clientSocket.getOutputStream(), true);
                    reject.println("FULL");
                    reject.close();
                    clientSocket.close();
                    System.out.println("Rejected — server full!");
                    continue;
                }

                playerCount++;
                activePlayers++;
                System.out.println("Player " + playerCount + " connected! (" + activePlayers + "/" + MAX_PLAYERS + ")");

                ClientHandler handler = new ClientHandler(clientSocket, game, playerCount);
                new Thread(handler).start();
            }

        } catch(IOException e){
            System.out.println("Server error: " + e.getMessage());
        }
    }
}