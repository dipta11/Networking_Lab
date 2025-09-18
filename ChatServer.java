import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class ChatServer {
    static ConcurrentHashMap<Integer, PrintWriter> clients = new ConcurrentHashMap<>();

    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(5000);
        System.out.println("Server listening on port 5000...");

        new Thread(() -> {
            Scanner scanner = new Scanner(System.in);
            while (true) {
                System.out.print("Enter <port>: <message> to send: ");
                String line = scanner.nextLine();
                int colon = line.indexOf(':');
                if (colon == -1) {
                    System.out.println("Invalid input format");
                    continue;
                }
                try {
                    int port = Integer.parseInt(line.substring(0, colon).trim());
                    String msg = line.substring(colon + 1).trim();
                    PrintWriter pw = clients.get(port);
                    if (pw != null) {
                        if ("Exit".equalsIgnoreCase(msg)) {
                            pw.println(msg);
                            pw.flush();
                            pw.close();
                            clients.remove(port);
                            System.out.println("Disconnected client by server command: port " + port);
                        } else {
                            pw.println("From server: " + msg);
                            pw.flush();
                            System.out.println("Message sent to client port " + port);
                        }
                    } else {
                        System.out.println("No client with port " + port);
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid port number");
                }
            }
        }).start();

        while (true) {
            Socket client = serverSocket.accept();
            System.out.println("Client connected from port " + client.getPort());

            PrintWriter out = new PrintWriter(client.getOutputStream(), true);
            clients.put(client.getPort(), out);

            new Thread(() -> {
                try (BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()))) {
                    String msg;
                    while ((msg = in.readLine()) != null) {
                        System.out.println("From client (" + client.getPort() + "): " + msg);
                    }
                } catch (IOException e) {
                    System.out.println("Client port " + client.getPort() + " disconnected");
                } finally {
                    clients.remove(client.getPort());
                    try { client.close(); } catch (IOException ignored) {}
                    System.out.println("disconnected client : " + client.getPort());
                }
            }).start();
        }
    }
}
