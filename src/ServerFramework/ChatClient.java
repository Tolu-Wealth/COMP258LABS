package ServerFramework;


import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;

/**
 * This class overrides some of the methods defined in the abstract
 * superclass in order to give more functionality to the client.
 */
public class ChatClient extends AbstractClient {
    
    private ChatIF clientUI;

    public ChatClient(String host, int port, ChatIF clientUI)
            throws IOException {

        super(host, port);
        this.clientUI = clientUI;
        openConnection();
    }

    // Receives messages and file responses from the server.
    @Override
    public void handleMessageFromServer(Object msg) {

        if (msg instanceof Envelope) {

            Envelope envelope = (Envelope) msg;
            String command = envelope.getCommand();

            if ("#ftpListResponse".equals(command)) {

                Object data = envelope.getArgs2();

                if (data instanceof ArrayList<?>) {
                    ArrayList<String> files = new ArrayList<>();

                    for (Object item : (ArrayList<?>) data) {
                        if (item instanceof String) {
                            files.add((String) item);
                        }
                    }

                    if (clientUI instanceof ChatClientGUI) {
                        ((ChatClientGUI) clientUI).updateFileList(files);
                    }

                    clientUI.display("Server file list received.");
                }

            } else if ("#ftpDownloadResponse".equals(command)) {

                saveDownloadedFile(
                    envelope.getArgs1(),
                    envelope.getArgs2()
                );

            } else if ("#ftpMessage".equals(command)) {

                clientUI.display(String.valueOf(envelope.getArgs2()));

            } else {
                clientUI.display("Received an unknown server response.");
            }

        } else {
            clientUI.display(String.valueOf(msg));
        }
    }

    // Handles ordinary chat messages and console commands.
    public void handleMessageFromClientUI(String message) {

        if (message == null || message.trim().isEmpty()) {
            return;
        }

        message = message.trim();

        try {
            if (message.equalsIgnoreCase("#quit")) {
                quit();
            } else if (message.equalsIgnoreCase("#logoff")) {
                closeConnection();
            } else if (message.startsWith("#")) {
                clientUI.display("Unknown command: " + message);
            } else {
                sendToServer(message);
            }

        } catch (IOException e) {
            clientUI.display("Unable to send message: " + e.getMessage());
        }
    }

    // Uploads a selected file to the server.
    public void uploadFile(File file) {

        if (file == null || !file.isFile()) {
            clientUI.display("Please select a valid file.");
            return;
        }

        try {
            byte[] fileData = Files.readAllBytes(file.toPath());

            Envelope envelope = new Envelope();
            envelope.setCommand("#ftpUpload");
            envelope.setArgs1(file.getName());
            envelope.setArgs2(fileData);

            sendToServer(envelope);

            clientUI.display("Uploading: " + file.getName());

        } catch (IOException e) {
            clientUI.display("Upload error: " + e.getMessage());
        }
    }

    // Requests the list of files stored on the server.
    public void requestFileList() {

        try {
            Envelope envelope = new Envelope();
            envelope.setCommand("#ftplist");

            sendToServer(envelope);

        } catch (IOException e) {
            clientUI.display("Could not request file list: " + e.getMessage());
        }
    }

    // Requests a file from the server.
    public void downloadFile(String filename) {

        if (filename == null || filename.trim().isEmpty()) {
            clientUI.display("Please select a file to download.");
            return;
        }

        try {
            Envelope envelope = new Envelope();
            envelope.setCommand("#ftpget");
            envelope.setArgs1(filename);

            sendToServer(envelope);

            clientUI.display("Requesting download: " + filename);

        } catch (IOException e) {
            clientUI.display("Download request error: " + e.getMessage());
        }
    }

    // Saves a downloaded file in the client's downloads folder.
    private void saveDownloadedFile(String filename, Object data) {

        if (filename == null || !(data instanceof byte[])) {
            clientUI.display("Invalid file received from server.");
            return;
        }

        // Prevent filenames from containing directory paths.
        if (filename.contains("/") || filename.contains("\\")) {
            clientUI.display("Invalid filename received.");
            return;
        }

        try {
            Path folder = Paths.get("downloads");
            Files.createDirectories(folder);

            Path destination = folder.resolve(filename);

            Files.write(destination, (byte[]) data);

            clientUI.display(
                "Download successful: " +
                destination.toAbsolutePath()
            );

        }  catch (Exception e) {
    e.printStackTrace();

    clientUI.display(
        "Download save error: " +
        e.getClass().getSimpleName() +
        " - " + e.getMessage()
    );
}
    }

    // Closes the client connection and exits.
    public void quit() {

        try {
            closeConnection();
        } catch (IOException e) {
            clientUI.display("Error closing connection: " + e.getMessage());
        }

        System.exit(0);
    }

    @Override
    protected void connectionException(Exception exception) {
        clientUI.display("Connection error: " + exception.getMessage());
    }

    @Override
    protected void connectionClosed() {
        clientUI.display("Connection closed.");
    }

    @Override
    protected void connectionEstablished() {
        clientUI.display("Connected to the FTP server.");
    }
}
