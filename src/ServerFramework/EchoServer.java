
package ServerFramework;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;

/**
 *
 * GUI FTP Server
 *
 * Features:
 * 1. Client/server communication
 * 2. Chat messages
 * 3. File uploads
 * 4. File listing
 * 5. File downloads
 * 6. File validation
 *
 * FTP Commands:
 * #ftpUpload
 * #ftplist
 * #ftpget
 */
public class EchoServer extends AbstractServer {

    // Default server port
    public static final int DEFAULT_PORT = 5555;

    // Folder for uploaded files
    private final Path uploadFolder =
            Paths.get("uploads").toAbsolutePath().normalize();

    /**
     * Constructor.
     *
     * Creates the uploads folder and starts the server.
     */
    public EchoServer(int port) {

        super(port);

        try {

            // Create uploads folder if it does not exist
            Files.createDirectories(uploadFolder);

            // Start listening for client connections
            listen();

            System.out.println(
                    "FTP Server started on port " + port
            );

        } catch (IOException e) {

            System.out.println(
                    "Could not start server: "
                    + e.getMessage()
            );
        }
    }

    /**
     * Handles messages received from connected clients.
     */
    @Override
    public void handleMessageFromClient(
            Object msg, ConnectionToClient client) {

        try {

            // Check whether the received message is an Envelope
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

                    sendMessage(
                            client,
                            "Unknown FTP command: " + command
                    );
                }

            } else if (msg instanceof String) {

                // Handle ordinary chat messages
                String message = (String) msg;

                System.out.println(
                        "Client message: " + message
                );

                // Send the chat message to all clients
                sendToAllClients(message);

            } else {

                sendMessage(
                        client,
                        "Unsupported message received."
                );
            }

        } catch (Exception e) {

            System.out.println(
                    "Server error: " + e.getMessage()
            );

            sendMessage(
                    client,
                    "Server error: " + e.getMessage()
            );
        }
    }

    /**
     * FTP UPLOAD
     *
     * Receives a file from the client.
     *
     * Command: #ftpUpload
     * Arg1: filename
     * Arg2: byte[] file data
     *
     * Saves the file into the uploads folder.
     */
    private void receiveUpload(
            Envelope envelope,
            ConnectionToClient client) {

        String filename = envelope.getArgs1();

        Object data = envelope.getArgs2();

        // Validate the filename
        if (!isSafeFilename(filename)) {

            sendMessage(
                    client,
                    "Upload failed: Invalid filename."
            );

            return;
        }

        // Check that the file contains byte data
        if (!(data instanceof byte[])) {

            sendMessage(
                    client,
                    "Upload failed: Invalid file data."
            );

            return;
        }

        try {

            // Make sure uploads folder exists
            Files.createDirectories(uploadFolder);

            // Get destination file path
            Path destination =
                    uploadFolder.resolve(filename).normalize();

            // Confirm destination is inside uploads folder
            if (!destination.getParent().equals(uploadFolder)) {

                sendMessage(
                        client,
                        "Upload failed: Unsafe file path."
                );

                return;
            }

            // Save byte array to file
            Files.write(
                    destination,
                    (byte[]) data
            );

            System.out.println(
                    "File uploaded successfully: " + filename
            );

            // Confirm upload to client
            sendMessage(
                    client,
                    "Upload successful: " + filename
            );

            // Automatically refresh the client's file list
            sendFileList(client);

        } catch (IOException e) {

            sendMessage(
                    client,
                    "Upload failed: " + e.getMessage()
            );
        }
    }

    /**
     * FTP FILE LIST
     *
     * Command: #ftplist
     *
     * Reads all files stored in uploads folder.
     *
     * Returns:
     * Command: #ftpListResponse
     * Arg2: ArrayList<String>
     */
    private void sendFileList(
            ConnectionToClient client) {

        try {

            Files.createDirectories(uploadFolder);

            ArrayList<String> filenames =
                    new ArrayList<>();

            File[] files =
                    uploadFolder.toFile().listFiles();

            if (files != null) {

                for (File file : files) {

                    if (file.isFile()) {

                        filenames.add(
                                file.getName()
                        );
                    }
                }
            }

            // Sort filenames alphabetically
            Collections.sort(filenames);

            // Package filenames into an Envelope
            Envelope response = new Envelope();

            response.setCommand("#ftpListResponse");

            response.setArgs2(filenames);

            // Send response to client
            client.sendToClient(response);

            System.out.println(
                    "File list sent to client. "
                    + filenames.size()
                    + " file(s) available."
            );

        } catch (Exception e) {

            sendMessage(
                    client,
                    "Could not retrieve file list: "
                    + e.getMessage()
            );
        }
    }

    /**
     * FTP DOWNLOAD
     *
     * Command: #ftpget
     * Arg1: filename
     *
     * Reads the requested file and sends it
     * back to the client as a byte array.
     */
    private void sendRequestedFile(
            Envelope envelope,
            ConnectionToClient client) {

        String filename = envelope.getArgs1();

        // Validate requested filename
        if (!isSafeFilename(filename)) {

            sendMessage(
                    client,
                    "Download failed: Invalid filename."
            );

            return;
        }

        try {

            // Locate requested file
            Path filePath =
                    uploadFolder.resolve(filename).normalize();

            // Confirm file remains inside uploads folder
            if (!filePath.getParent().equals(uploadFolder)) {

                sendMessage(
                        client,
                        "Download failed: Unsafe file path."
                );

                return;
            }

            // Check whether requested file exists
            if (!Files.isRegularFile(filePath)) {

                sendMessage(
                        client,
                        "File not found: " + filename
                );

                return;
            }

            // Convert stored file to bytes
            byte[] fileData =
                    Files.readAllBytes(filePath);

            // Create download response Envelope
            Envelope response = new Envelope();

            response.setCommand("#ftpDownloadResponse");

            response.setArgs1(filename);

            response.setArgs2(fileData);

            // Send requested file to client
            client.sendToClient(response);

            System.out.println(
                    "File sent to client: " + filename
            );

        } catch (IOException e) {

            sendMessage(
                    client,
                    "Download failed: " + e.getMessage()
            );
        }
    }

    /**
     * Sends a text response to one client.
     *
     * Response command: #ftpMessage
     */
    private void sendMessage(
            ConnectionToClient client,
            String message) {

        try {

            Envelope response = new Envelope();

            response.setCommand("#ftpMessage");

            response.setArgs2(message);

            client.sendToClient(response);

        } catch (IOException e) {

            System.out.println(
                    "Could not send message: "
                    + e.getMessage()
            );
        }
    }

    /**
     * Checks whether a filename is safe.
     *
     * Prevents files from being saved outside
     * the server's uploads folder.
     */
    private boolean isSafeFilename(String filename) {

        if (filename == null
                || filename.trim().isEmpty()) {

            return false;
        }

        // Reject path characters and invalid names
        if (filename.equals(".")
                || filename.equals("..")
                || filename.contains("/")
                || filename.contains("\\")
                || filename.contains(":")) {

            return false;
        }

        // Resolve and normalize destination path
        Path destination =
                uploadFolder.resolve(filename).normalize();

        // Confirm parent directory is uploads
        return destination.getParent().equals(uploadFolder);
    }

    /**
     * Main method.
     *
     * Starts the FTP server.
     */
    public static void main(String[] args) {

        int port = DEFAULT_PORT;

        // Read optional port argument
        if (args.length > 0) {

            try {

                port = Integer.parseInt(args[0]);

                if (port < 1 || port > 65535) {

                    throw new NumberFormatException();
                }

            } catch (NumberFormatException e) {

                System.out.println(
                        "Invalid port. Using default port 5555."
                );

                port = DEFAULT_PORT;
            }
        }

        System.out.println(
                "Starting COMP 258 FTP Server..."
        );

        System.out.println(
                "Listening on port: " + port
        );

        new EchoServer(port);
    }
}