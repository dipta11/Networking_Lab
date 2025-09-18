import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ChatClient {
    public static void main(String[] args) throws Exception {
        Socket socket = new Socket("localhost", 5000);
        new Thread(() -> {
            try {
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                Scanner sc = new Scanner(System.in);
                while (true) {
                    String msg = sc.nextLine();
                    if (msg.equals("Exit")) {
                        socket.close();
                        break;
                    }
                    out.println(msg);
                    out.flush();
                    if ("exit".equalsIgnoreCase(msg)) break;
                }
                socket.close();
            } catch (IOException e) {
                System.out.println("Connection closed.");
            }
        }).start();

        new Thread(() -> {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                String msg;
                while ((msg = in.readLine()) != null) {
                    System.out.println("From server: " + msg);
                    if ("Exit".equalsIgnoreCase(msg.trim())) {
                        System.out.println("Disconnected by server command.");
                        socket.close();
                        System.exit(0);
                    }
                }
            } catch (IOException e) {
                System.out.println("Disconnected from server.");
            }
        }).start();
    }
}
