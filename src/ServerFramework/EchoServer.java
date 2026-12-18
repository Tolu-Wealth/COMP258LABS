
package ServerFramework;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;

public class EchoServer extends AbstractServer {

    public static final int DEFAULT_PORT = 5555;

    private final Path uploadFolder = Paths.get("uploads");

    public EchoServer(int port) {
        super(port);

        try {
            Files.createDirectories(uploadFolder);
            listen();
        } catch (IOException e) {
            System.out.println("Could not start server: " + e.getMessage());
        }
    }

    // Processes messages received from connected clients.
    @Override
    public void handleMessageFromClient(
            Object msg, ConnectionToClient client) {

        try {

            if (msg instanceof Envelope) {

                Envelope envelope = (Envelope) msg;
                String command = envelope.getCommand();

                if ("#ftpUpload".equals(command)) {
                    receiveUpload(envelope, client);

                } else if ("#ftplist".equals(command)) {
                    sendFileList(client);

                } else if ("#ftpget".equals(command)) {
                    sendRequestedFile(envelope, client);

                } else {
                    sendMessage(client, "Unknown FTP command.");
                }

            } else if (msg instanceof String) {

                String message = (String) msg;

                System.out.println("Client message: " + message);

                // Broadcast ordinary chat messages to connected clients.
                sendToAllClients(message);

            } else {
                sendMessage(client, "Unsupported message received.");
            }

        } catch (Exception e) {
            sendMessage(client, "Server error: " + e.getMessage());
        }
    }

    // Receives and saves an uploaded file.
    private void receiveUpload(
            Envelope envelope, ConnectionToClient client) {

        String filename = envelope.getArgs1();
        Object data = envelope.getArgs2();

        if (!isSafeFilename(filename)) {
            sendMessage(client, "Invalid filename.");
            return;
        }

        if (!(data instanceof byte[])) {
            sendMessage(client, "Invalid file data.");
            return;
        }

        try {
            Files.createDirectories(uploadFolder);

            Path destination = uploadFolder.resolve(filename);

            Files.write(destination, (byte[]) data);

            System.out.println("File uploaded: " + filename);

            sendMessage(client, "Upload successful: " + filename);

        } catch (IOException e) {
            sendMessage(client, "Upload failed: " + e.getMessage());
        }
    }

    // Returns the names of files in the uploads folder.
    private void sendFileList(ConnectionToClient client) {

        try {
            Files.createDirectories(uploadFolder);

            ArrayList<String> filenames = new ArrayList<>();

            File[] files = uploadFolder.toFile().listFiles();

            if (files != null) {
                for (File file : files) {
                    if (file.isFile()) {
                        filenames.add(file.getName());
                    }
                }
            }

            Envelope response = new Envelope();
            response.setCommand("#ftpListResponse");
            response.setArgs2(filenames);

            client.sendToClient(response);

        } catch (Exception e) {
            sendMessage(client, "Could not retrieve file list.");
        }
    }

    // Sends a requested file to the client.
    private void sendRequestedFile(
            Envelope envelope, ConnectionToClient client) {

        String filename = envelope.getArgs1();

        if (!isSafeFilename(filename)) {
            sendMessage(client, "Invalid filename.");
            return;
        }

        try {
            Path filePath = uploadFolder.resolve(filename);

            if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
                sendMessage(client, "File not found: " + filename);
                return;
            }

            byte[] fileData = Files.readAllBytes(filePath);

            Envelope response = new Envelope();
            response.setCommand("#ftpDownloadResponse");
            response.setArgs1(filename);
            response.setArgs2(fileData);

            client.sendToClient(response);

            System.out.println("File downloaded by client: " + filename);

        } catch (IOException e) {
            sendMessage(client, "Download failed: " + e.getMessage());
        }
    }

    // Sends a text response to one client.
    private void sendMessage(
            ConnectionToClient client, String message) {

        try {
            Envelope response = new Envelope();
            response.setCommand("#ftpMessage");
            response.setArgs2(message);

            client.sendToClient(response);

        } catch (IOException e) {
            System.out.println("Could not send message: " + e.getMessage());
        }
    }

    // Rejects empty names and names containing directory paths.
    private boolean isSafeFilename(String filename) {

        return filename != null
                && !filename.trim().isEmpty()
                && !filename.equals(".")
                && !filename.equals("..")
                && !filename.contains("/")
                && !filename.contains("\\");
    }

    // Starts the server.
    public static void main(String[] args) {

        int port = DEFAULT_PORT;

        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.out.println("Invalid port. Using default port.");
            }
        }

        System.out.println("Starting FTP server on port " + port);

        new EchoServer(port);
    }
}
