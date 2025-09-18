import java.io.*;
import java.net.*;

public class MultipleFileTransferServer{
    public static void main(String[] args) throws Exception {
        ServerSocket handshakingSocket = new ServerSocket(5500);
        System.out.println("Server started on port 5500, waiting for connections...");

        while (true) {
            Socket communicationSocket = handshakingSocket.accept();
            System.out.println("Client connected: " + communicationSocket.getInetAddress());

            ClientHandler clientHandler = new ClientHandler(communicationSocket);

            clientHandler.start();
        }
    }
}

class ClientHandler extends Thread {
    private Socket clientSocket;

    public ClientHandler(Socket socket) {
        this.clientSocket = socket;
    }

    public void run() {
        BufferedReader bufferedReader = null;
        BufferedWriter bufferedWriter = null;
        DataOutputStream dataOutputStream = null;

        try {
            bufferedReader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));

            bufferedWriter = new BufferedWriter(new OutputStreamWriter(clientSocket.getOutputStream()));

            dataOutputStream = new DataOutputStream(clientSocket.getOutputStream());

            while (true) {
                bufferedWriter
                        .write("Enter the file name you want to download, 'ls' to list files, or 'exit' to quit:\n");
                bufferedWriter.flush();

                String fileName = bufferedReader.readLine();

                if (fileName == null || fileName.trim().equalsIgnoreCase("exit")) {
                    System.out.println("Client requested to exit");
                    break;
                }

                if (fileName.trim().equalsIgnoreCase("ls")) {
                    System.out.println("Client requested file list");

                    File currentDirectory = new File(".");
                    File[] files = currentDirectory.listFiles();

                    StringBuilder fileList = new StringBuilder();

                    if (files != null && files.length > 0) {
                        for (File file : files) {
                            if (file.isFile()) {
                                if (fileList.length() > 0) {
                                    fileList.append(",");
                                }
                                fileList.append(file.getName());
                            }
                        }
                    }

                    if (fileList.length() > 0) {
                        bufferedWriter.write("FILE_LIST:" + fileList.toString() + "\n");
                    } else {
                        bufferedWriter.write("FILE_LIST:NO_FILES\n");
                    }
                    bufferedWriter.flush();
                    System.out.println("File list sent to client: " + fileList.toString());
                    continue;
                }

                System.out.println("Client requested file: " + fileName);

                File requestedFile = new File(fileName.trim());

                if (requestedFile.exists() && requestedFile.isFile()) {
                    System.out.println("File found: " + fileName + ", preparing to send...");

                    bufferedWriter.write("FOUND\n");
                    bufferedWriter.flush();

                    long fileSize = requestedFile.length();
                    dataOutputStream.writeLong(fileSize);
                    System.out.println("Sent file size: " + fileSize + " bytes");

                    FileInputStream fileInputStream = new FileInputStream(requestedFile);

                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    long totalBytesSent = 0;

                    while ((bytesRead = fileInputStream.read(buffer)) > 0) {
                        dataOutputStream.write(buffer, 0, bytesRead);
                        totalBytesSent += bytesRead;
                    }

                    fileInputStream.close();

                    System.out.println("File successfully sent: " + fileName + " (" + totalBytesSent + " bytes)");

                } else {
                    System.out.println("File not found: " + fileName);
                    bufferedWriter.write("NOT_FOUND\n");
                    bufferedWriter.flush();
                }
            }

        } catch (IOException e) {
            System.out.println("Error handling client: " + e.getMessage());
        } finally {
            try {
                if (dataOutputStream != null) {
                    dataOutputStream.close();
                }
                if (bufferedWriter != null) {
                    bufferedWriter.close();
                }
                if (bufferedReader != null) {
                    bufferedReader.close();
                }
                if (clientSocket != null) {
                    clientSocket.close();
                }
                System.out.println("Client disconnected and all connections closed successfully");
            } catch (IOException e) {
                System.out.println("Error closing connections: " + e.getMessage());
            }
        }
    }
}
