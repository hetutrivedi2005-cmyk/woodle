import java.net.Socket;
import java.io.PrintWriter;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.util.Scanner;

class Client {

    private static final String HOST = "localhost";
    private static final int PORT = 1234;

    public static void main(String[] args){
        Scanner sc = new Scanner(System.in);

        while(true){
            System.out.println("Connecting to server...");

            try {
                Socket socket = new Socket(HOST, PORT);
                System.out.println("Connected!\n");

                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream())
                );

                // send name first
                System.out.print("Enter your name: ");
                String playerName = sc.nextLine().trim();
                out.println(playerName);

                boolean restart = false;

                String serverMsg;
                while((serverMsg = in.readLine()) != null){

                    if(serverMsg.equals("FULL")){
                        System.out.println("Server is full! Try again later.");
                        break;
                    }

                    if(serverMsg.equals("START")){

                        while(true){
                            System.out.print("\nYour guess -> ");

                            final String[] guessHolder = {null};
                            Thread inputThread = new Thread(() -> {
                                try {
                                    guessHolder[0] = sc.nextLine().trim().toLowerCase();
                                } catch(Exception e){
                                    Thread.currentThread().interrupt();
                                }
                            });
                            inputThread.start();

                            while(guessHolder[0] == null){
                                if(in.ready()){
                                    String msg = in.readLine();
                                    if(msg == null) break;
                                    if(msg.startsWith("TIMER:")){
                                        System.out.print("\rTime: " + msg.substring(6) + "s | Your guess -> ");
                                    } else if(msg.equals("TIMEOUT")){
                                        System.out.println("\nTime up!");
                                        String gameover = in.readLine();
                                        if(gameover != null){
                                            System.out.println("Word was: " + gameover.substring(9).toUpperCase());
                                        }
                                        restart = true;
                                        break;
                                    }
                                }
                                try { Thread.sleep(100); } catch(InterruptedException e){ break; }
                            }

                            if(restart) break;

                            String guess = guessHolder[0];
                            if(guess == null) break;
                            out.println(guess);

                            String response = in.readLine();
                            if(response == null) break;

                            if(response.startsWith("HINT:")){
                                System.out.println("HINT: " + response.substring(5) + "\n");
                            }
                            else if(response.startsWith("WIN")){
                                System.out.println("You " + response);
                                String broadcast = in.readLine();
                                if(broadcast != null) System.out.println(">> " + broadcast);
                                String restartMsg = in.readLine();
                                if("RESTART".equals(restartMsg)) restart = true;
                                break;
                            }
                            else if(response.startsWith("GAMEOVER:")){
                                System.out.println("Game Over! Word was: " + response.substring(9).toUpperCase());
                                String broadcast = in.readLine();
                                if(broadcast != null) System.out.println(">> " + broadcast);
                                String restartMsg = in.readLine();
                                if("RESTART".equals(restartMsg)) restart = true;
                                break;
                            }
                            else {
                                System.out.println(">> " + response);
                                String next = in.readLine();
                                if("RESTART".equals(next)) restart = true;
                                break;
                            }
                        }
                        break;
                    } else {
                        System.out.println(serverMsg);
                    }
                }

                in.close();
                out.close();
                socket.close();

                if(restart){
                    System.out.print("\nPlay again? (yes/no) -> ");
                    String choice = sc.nextLine().trim();
                    if(choice.equalsIgnoreCase("yes")) continue;
                }
                break;

            } catch(IOException e){
                System.out.println("Could not connect: " + e.getMessage());
                break;
            }
        }
        System.out.println("Thanks for playing!");
    }
}