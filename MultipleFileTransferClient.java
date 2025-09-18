import java.io.*;
import java.net.*;

public class MultipleFileTransferClient {
    public static void main(String[] args) throws Exception {
        Socket s = new Socket("localhost", 5500);

      
        DataInputStream dis = new DataInputStream(new BufferedInputStream(s.getInputStream()));
        BufferedWriter sw = new BufferedWriter(new OutputStreamWriter(s.getOutputStream()));
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));

        while (true) {
           
            String prompt = dis.readLine();
            if (prompt == null) break;
            System.out.print(prompt);

            String f = in.readLine();
            sw.write(f + "\n");
            sw.flush();

            if (f.equalsIgnoreCase("ls")) {
                String response = dis.readLine();
                System.out.println("List of files on the server:\n" + response);
                continue;
            }
            if (f.equalsIgnoreCase("exit")) break;

            String resp = dis.readLine();
            if ("FOUND".equals(resp)) {
                System.out.println("Server response: " + resp);

                long fs = dis.readLong();
                System.out.println("File size received: " + fs + " bytes");

                File downloadedFile = new File("downloaded_" + f);
                try (FileOutputStream fos = new FileOutputStream(downloadedFile)) {
                    byte[] buf = new byte[4096];
                    long r = 0;
                    while (r < fs) {
                        int n = dis.read(buf, 0, (int) Math.min(buf.length, fs - r));
                        if (n == -1) {
                            System.out.println("Connection closed prematurely.");
                            break;
                        }
                        fos.write(buf, 0, n);
                        r += n;
                    }
                } catch (Exception e) {
                    System.err.println("Error during file download: " + e.getMessage());
                }
                System.out.println("File downloaded as downloaded_" + f);
            } else if ("NOT_FOUND".equals(resp)) {
                System.out.println("File doesn't exist on the server.");
            } else {
                System.out.println("Unexpected server response: " + resp);
            }
        }

        sw.close();
        dis.close();
        s.close();
        System.out.println("Connection closed.");
    }
}
