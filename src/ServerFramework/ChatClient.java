package ServerFramework;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import javax.swing.SwingUtilities;

/**
 *
 * ChatClient handles communication between the
 * GUI FTP client and the server.
 *
 * Features:
 * 1. Chat messages
 * 2. File uploads
 * 3. Server file listing
 * 4. File downloads
 * 5. Connection management
 *
 * FTP Commands:
 * #ftpUpload
 * #ftplist
 * #ftpget
 */
public class ChatClient extends AbstractClient {

    // Reference to the client interface
    private final ChatIF clientUI;

    /**
     * Constructor.
     */
    public ChatClient(String host, int port, ChatIF clientUI)
            throws IOException {

        super(host, port);

        this.clientUI = clientUI;

        openConnection();
    }

    /**
     * Displays a message through the client interface.
     */
    private void displayMessage(String message) {

        SwingUtilities.invokeLater(() -> {
            clientUI.display(message);
        });
    }

    /**
     * Handles messages received from the server.
     */
    @Override
    public void handleMessageFromServer(Object msg) {

        // Check whether the received object is an Envelope
        if (msg instanceof Envelope) {

            Envelope envelope = (Envelope) msg;

            String command = envelope.getCommand();

            if (command == null) {
                displayMessage("Invalid server response.");
                return;
            }

            switch (command) {

                case "#ftpListResponse":

                    handleFileList(envelope);
                    break;

                case "#ftpDownloadResponse":

                    saveDownloadedFile(
                            envelope.getArgs1(),
                            envelope.getArgs2()
                    );
                    break;

                case "#ftpMessage":

                    displayMessage(
                            String.valueOf(envelope.getArgs2())
                    );
                    break;

                default:

                    displayMessage(
                            "Unknown server response: " + command
                    );
                    break;
            }

        } else {

            // Handle ordinary chat messages
            displayMessage(String.valueOf(msg));
        }
    }

    /**
     * Handles messages entered by the user.
     */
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

            } else if (message.equalsIgnoreCase("#ftplist")) {

                requestFileList();

            } else if (message.startsWith("#ftpget ")) {

                String filename = message.substring(8).trim();

                downloadFile(filename);

            } else if (message.startsWith("#")) {

                displayMessage(
                        "Unknown command: " + message
                );

            } else {

                // Send an ordinary chat message
                sendToServer(message);
            }

        } catch (IOException e) {

            displayMessage(
                    "Unable to send message: " + e.getMessage()
            );
        }
    }

    /**
     * FTP UPLOAD
     *
     * Converts a file into bytes and sends
     * it to the server using an Envelope.
     *
     * Command: #ftpUpload
     * Arg1: filename
     * Arg2: byte[]
     */
    @Override
    public void uploadFile(File file) {

        if (file == null || !file.isFile()) {

            displayMessage(
                    "Please select a valid file."
            );
            return;
        }

        if (!isConnected()) {

            displayMessage(
                    "Please connect to the server first."
            );
            return;
        }

        try {

            // Convert file contents into bytes
            byte[] fileData = Files.readAllBytes(
                    file.toPath()
            );

            // Create FTP Envelope
            Envelope envelope = new Envelope();

            envelope.setCommand("#ftpUpload");

            envelope.setArgs1(file.getName());

            envelope.setArgs2(fileData);

            // Send file to server
            sendToServer(envelope);

            displayMessage(
                    "Uploading file: " + file.getName()
            );

        } catch (IOException e) {

            displayMessage(
                    "Upload error: " + e.getMessage()
            );
        }
    }

    /**
     * FTP FILE LIST
     *
     * Requests the names of uploaded files.
     *
     * Command: #ftplist
     */
    @Override
    public void requestFileList() {

        if (!isConnected()) {

            displayMessage(
                    "Please connect to the server first."
            );
            return;
        }

        try {

            Envelope envelope = new Envelope();

            envelope.setCommand("#ftplist");

            sendToServer(envelope);

            displayMessage(
                    "Requesting server file list..."
            );

        } catch (IOException e) {

            displayMessage(
                    "File list error: " + e.getMessage()
            );
        }
    }

    /**
     * Handles the file list returned by the server.
     */
    private void handleFileList(Envelope envelope) {

        Object data = envelope.getArgs2();

        if (!(data instanceof ArrayList<?>)) {

            displayMessage(
                    "Invalid file list received from server."
            );
            return;
        }

        ArrayList<String> files = new ArrayList<>();

        for (Object item : (ArrayList<?>) data) {

            if (item instanceof String) {

                files.add((String) item);
            }
        }

        // Update the GUI combo box
        if (clientUI instanceof ChatClientGUI) {

            SwingUtilities.invokeLater(() -> {

                ((ChatClientGUI) clientUI)
                        .updateFileList(files);
            });
        }

        displayMessage(
                "File list received. "
                + files.size()
                + " file(s) available."
        );
    }

    /**
     * FTP DOWNLOAD
     *
     * Requests a file from the server.
     *
     * Command: #ftpget
     * Arg1: filename
     */
    public void downloadFile(String filename) {

        if (!isConnected()) {

            displayMessage(
                    "Please connect to the server first."
            );
            return;
        }

        if (filename == null
                || filename.trim().isEmpty()) {

            displayMessage(
                    "Please select a file to download."
            );
            return;
        }

        try {

            Envelope envelope = new Envelope();

            envelope.setCommand("#ftpget");

            envelope.setArgs1(filename);

            sendToServer(envelope);

            displayMessage(
                    "Downloading: " + filename
            );

        } catch (IOException e) {

            displayMessage(
                    "Download error: " + e.getMessage()
            );
        }
    }

    /**
     * Compatible with the FTP method in AbstractClient.
     */
    @Override
    public void requestFileDownload(String filename) {

        downloadFile(filename);
    }

    /**
     * Saves downloaded files in the downloads folder.
     */
    private void saveDownloadedFile(
            String filename, Object data) {

        if (filename == null
                || filename.isEmpty()
                || !(data instanceof byte[])) {

            displayMessage(
                    "Invalid downloaded file."
            );
            return;
        }

        // Prevent unsafe filenames
        if (filename.equals(".")
                || filename.equals("..")
                || filename.contains("/")
                || filename.contains("\\")
                || filename.contains(":")) {

            displayMessage(
                    "Invalid filename received."
            );
            return;
        }

        try {

            // Create downloads folder
            Path folder = Paths.get("downloads");

            Files.createDirectories(folder);

            // Set destination path
            Path destination = folder.resolve(filename);

            // Save bytes as a file
            Files.write(
                    destination,
                    (byte[]) data
            );

            displayMessage(
                    "Download successful: "
                    + destination.toAbsolutePath()
            );

        } catch (IOException e) {

            displayMessage(
                    "Error saving downloaded file: "
                    + e.getMessage()
            );
        }
    }

    /**
     * Closes the connection and exits the application.
     */
    public void quit() {

        try {

            if (isConnected()) {
                closeConnection();
            }

        } catch (IOException e) {

            displayMessage(
                    "Error closing connection: "
                    + e.getMessage()
            );
        }

        System.exit(0);
    }

    /**
     * Called when a connection is established.
     */
    @Override
    protected void connectionEstablished() {

        displayMessage(
                "Connected to the FTP server."
        );
    }

    /**
     * Called when the connection closes.
     */
    @Override
    protected void connectionClosed() {

        displayMessage(
                "Connection closed."
        );
    }

    /**
     * Called when a connection error occurs.
     */
    @Override
    protected void connectionException(Exception exception) {

        displayMessage(
                "Connection error: "
                + exception.getMessage()
        );
    }
}