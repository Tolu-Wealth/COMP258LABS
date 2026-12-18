/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ServerFramework;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
/**
 *
 * @author olani
 */

/**
 *
 * GUI FTP Client
 *
 * Features:
 * - Host and Port
 * - User ID
 * - Chat messages
 * - Login and Logout
 * - Browse and Save
 * - File List
 * - Download
 * - Quit
 */
public class ChatClientGUI extends JFrame implements ChatIF {

    private static final long serialVersionUID = 1L;

    // Client connection
    private ChatClient client;

    // GUI fields
    private JTextField hostField;
    private JTextField portField;
    private JTextField userField;
    private JTextField messageField;

    // Chat display
    private JTextArea chatArea;

    // FTP components
    private JComboBox<String> fileList;
    private JLabel selectedFileLabel;

    // Selected file
    private File selectedFile;

    // Buttons
    private JButton loginButton;
    private JButton logoutButton;
    private JButton sendButton;
    private JButton browseButton;
    private JButton saveButton;
    private JButton fileListButton;
    private JButton downloadButton;
    private JButton quitButton;

    /**
     * Constructor
     */
    public ChatClientGUI(String host, int port) {

        setTitle("COMP 258 - GUI FTP Client");

        setSize(620, 560);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);

        setResizable(true);

        buildInterface();

        hostField.setText(host);
        portField.setText(String.valueOf(port));

        updateConnectionButtons(false);

        display("Welcome to COMP 258 FTP Client.");
        display("Enter server information and click Login.");
    }

    /**
     * Builds the instructor-style GUI.
     */
    private void buildInterface() {

        JPanel mainPanel = new JPanel(
                new BorderLayout(10, 10)
        );

        mainPanel.setBorder(
                new EmptyBorder(15, 15, 15, 15)
        );

        // ====================================
        // CONNECTION INFORMATION
        // ====================================

        JPanel connectionPanel = new JPanel(
                new GridBagLayout()
        );

        connectionPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Client Information"
                )
        );

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Host
        gbc.gridx = 0;
        gbc.gridy = 0;

        connectionPanel.add(
                new JLabel("Host:"), gbc
        );

        hostField = new JTextField("localhost", 18);

        gbc.gridx = 1;
        gbc.weightx = 1.0;

        connectionPanel.add(hostField, gbc);

        // Port
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;

        connectionPanel.add(
                new JLabel("Port:"), gbc
        );

        portField = new JTextField("5555", 18);

        gbc.gridx = 1;
        gbc.weightx = 1.0;

        connectionPanel.add(portField, gbc);

        // User ID
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;

        connectionPanel.add(
                new JLabel("User ID:"), gbc
        );

        userField = new JTextField(18);

        gbc.gridx = 1;
        gbc.weightx = 1.0;

        connectionPanel.add(userField, gbc);

        // Message
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;

        connectionPanel.add(
                new JLabel("Message:"), gbc
        );

        messageField = new JTextField(18);

        gbc.gridx = 1;
        gbc.weightx = 1.0;

        connectionPanel.add(messageField, gbc);

        // ====================================
        // BUTTONS
        // ====================================

        loginButton = new JButton("Login");
        logoutButton = new JButton("Logout");

        sendButton = new JButton("Send");

        browseButton = new JButton("Browse");
        saveButton = new JButton("Save");

        fileListButton = new JButton("File List");
        downloadButton = new JButton("Download");

        quitButton = new JButton("Quit");

        JPanel buttonPanel = new JPanel(
                new GridLayout(4, 2, 10, 10)
        );

        buttonPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Commands"
                )
        );

        buttonPanel.add(loginButton);
        buttonPanel.add(logoutButton);

        buttonPanel.add(sendButton);
        buttonPanel.add(fileListButton);

        buttonPanel.add(browseButton);
        buttonPanel.add(saveButton);

        buttonPanel.add(downloadButton);
        buttonPanel.add(quitButton);

        // ====================================
        // FTP FILE SELECTION
        // ====================================

        JPanel ftpPanel = new JPanel(
                new GridLayout(2, 1, 5, 5)
        );

        ftpPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "FTP File Transfer"
                )
        );

        selectedFileLabel = new JLabel(
                "No file selected"
        );

        JPanel selectedPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        selectedPanel.add(
                new JLabel("Selected File:")
        );

        selectedPanel.add(selectedFileLabel);

        fileList = new JComboBox<>();

        JPanel listPanel = new JPanel(
                new BorderLayout(5, 5)
        );

        listPanel.add(
                new JLabel("Server Files:"),
                BorderLayout.WEST
        );

        listPanel.add(
                fileList,
                BorderLayout.CENTER
        );

        ftpPanel.add(selectedPanel);
        ftpPanel.add(listPanel);

        // ====================================
        // CHAT DISPLAY
        // ====================================

        chatArea = new JTextArea();

        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(
                chatArea
        );

        scrollPane.setBorder(
                BorderFactory.createTitledBorder(
                        "Server Messages"
                )
        );

        // ====================================
        // CENTER PANEL
        // ====================================

        JPanel centerPanel = new JPanel(
                new BorderLayout(10, 10)
        );

        JPanel controlsPanel = new JPanel(
                new BorderLayout(5, 5)
        );

        controlsPanel.add(
                buttonPanel,
                BorderLayout.NORTH
        );

        controlsPanel.add(
                ftpPanel,
                BorderLayout.SOUTH
        );

        centerPanel.add(
                controlsPanel,
                BorderLayout.NORTH
        );

        centerPanel.add(
                scrollPane,
                BorderLayout.CENTER
        );

        // ====================================
        // MAIN WINDOW
        // ====================================

        mainPanel.add(
                connectionPanel,
                BorderLayout.NORTH
        );

        mainPanel.add(
                centerPanel,
                BorderLayout.CENTER
        );

        setContentPane(mainPanel);

        // ====================================
        // BUTTON EVENTS
        // ====================================

        loginButton.addActionListener(
                e -> connectToServer()
        );

        logoutButton.addActionListener(
                e -> disconnectFromServer()
        );

        sendButton.addActionListener(
                e -> sendMessage()
        );

        messageField.addActionListener(
                e -> sendMessage()
        );

        browseButton.addActionListener(
                e -> browseForFile()
        );

        saveButton.addActionListener(
                e -> uploadSelectedFile()
        );

        fileListButton.addActionListener(
                e -> refreshFileList()
        );

        downloadButton.addActionListener(
                e -> downloadSelectedFile()
        );

        quitButton.addActionListener(
                e -> quitApplication()
        );
    }

    /**
     * Enables or disables buttons based on connection.
     */
    private void updateConnectionButtons(boolean connected) {

        loginButton.setEnabled(!connected);

        logoutButton.setEnabled(connected);

        sendButton.setEnabled(connected);

        saveButton.setEnabled(connected);

        fileListButton.setEnabled(connected);

        downloadButton.setEnabled(connected);

        hostField.setEditable(!connected);

        portField.setEditable(!connected);

        userField.setEditable(!connected);
    }

    /**
     * Connects client to server.
     */
    private void connectToServer() {

        if (isConnected()) {
            display("Already connected.");
            return;
        }

        String host = hostField.getText().trim();

        String portText = portField.getText().trim();

        String username = userField.getText().trim();

        if (host.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a server host."
            );

            return;
        }

        if (username.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter your User ID."
            );

            return;
        }

        int port;

        try {

            port = Integer.parseInt(portText);

            if (port < 1 || port > 65535) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid port number."
            );

            return;
        }

        loginButton.setEnabled(false);
        display("Connecting to server...");

        // Connect in the background so the GUI stays responsive.
        SwingWorker<ChatClient, Void> worker =
                new SwingWorker<ChatClient, Void>() {

            @Override
            protected ChatClient doInBackground()
                    throws Exception {

                return new ChatClient(
                        host,
                        port,
                        ChatClientGUI.this
                );
            }

            @Override
            protected void done() {

                try {

                    client = get();

                    updateConnectionButtons(true);

                    display(
                            "Logged in as: " + username
                    );

                    display(
                            "Connected to "
                            + host + ":" + port
                    );

                    refreshFileList();

                } catch (Exception e) {

                    client = null;

                    updateConnectionButtons(false);

                    display(
                            "Connection failed: "
                            + e.getMessage()
                    );

                    JOptionPane.showMessageDialog(
                            ChatClientGUI.this,
                            "Could not connect to server.\n"
                            + e.getMessage(),
                            "Connection Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }

    /**
     * Disconnects from server.
     */
    private void disconnectFromServer() {

        if (!isConnected()) {

            display("Not connected.");
            return;
        }

        try {

            client.closeConnection();

            client = null;

            fileList.removeAllItems();

            updateConnectionButtons(false);

            display("Logged out successfully.");

        } catch (IOException e) {

            display(
                    "Logout error: " + e.getMessage()
            );
        }
    }

    /**
     * Sends chat message.
     */
    private void sendMessage() {

        if (!isConnected()) {

            display("Please login first.");
            return;
        }

        String message = messageField
                .getText().trim();

        if (message.isEmpty()) {
            return;
        }

        client.handleMessageFromClientUI(message);

        messageField.setText("");
    }

    /**
     * Opens JFileChooser.
     */
    private void browseForFile() {

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle(
                "Select File to Upload"
        );

        int result = chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {

            selectedFile = chooser.getSelectedFile();

            selectedFileLabel.setText(
                    selectedFile.getName()
            );

            display(
                    "Selected file: "
                    + selectedFile.getName()
            );
        }
    }

    /**
     * Uploads selected file.
     */
    private void uploadSelectedFile() {

        if (!isConnected()) {

            display("Please login first.");
            return;
        }

        if (selectedFile == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a file using Browse."
            );

            return;
        }

        File fileToUpload = selectedFile;

        saveButton.setEnabled(false);

        // Read and upload without freezing the GUI.
        SwingWorker<Void, Void> worker =
                new SwingWorker<Void, Void>() {

            @Override
            protected Void doInBackground() {

                client.uploadFile(fileToUpload);

                return null;
            }

            @Override
            protected void done() {

                saveButton.setEnabled(isConnected());
            }
        };

        worker.execute();
    }

    /**
     * Requests file list from server.
     */
    private void refreshFileList() {

        if (!isConnected()) {

            display("Please login first.");
            return;
        }

        client.requestFileList();
    }

    /**
     * Downloads selected file.
     */
    private void downloadSelectedFile() {

        if (!isConnected()) {

            display("Please login first.");
            return;
        }

        String filename =
                (String) fileList.getSelectedItem();

        if (filename == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a file to download."
            );

            return;
        }

        client.downloadFile(filename);
    }

    /**
     * Updates the JComboBox.
     *
     * Called by ChatClient after receiving
     * #ftpListResponse.
     */
    public void updateFileList(ArrayList<String> files) {

        SwingUtilities.invokeLater(() -> {

            fileList.removeAllItems();

            if (files != null) {

                for (String filename : files) {

                    fileList.addItem(filename);
                }
            }

            if (fileList.getItemCount() == 0) {

                display(
                        "No files available on server."
                );

            } else {

                display(
                        "Server file list updated."
                );
            }
        });
    }

    /**
     * Checks connection status.
     */
    private boolean isConnected() {

        return client != null && client.isConnected();
    }

    /**
     * Displays server messages.
     */
    @Override
    public void display(String message) {

        SwingUtilities.invokeLater(() -> {

            if (chatArea != null) {

                chatArea.append(message + "\n");

                chatArea.setCaretPosition(
                        chatArea.getDocument().getLength()
                );
            }
        });
    }

    /**
     * Quits the program.
     */
    private void quitApplication() {

        if (isConnected()) {

            try {

                client.closeConnection();

            } catch (IOException e) {

                display(
                        "Error closing connection: "
                        + e.getMessage()
                );
            }
        }

        dispose();

        System.exit(0);
    }

    /**
     * Main method.
     */
    public static void main(String[] args) {

        String host = "localhost";
        int port = 5555;

        if (args.length > 0) {
            host = args[0];
        }

        if (args.length > 1) {

            try {

                port = Integer.parseInt(args[1]);

            } catch (NumberFormatException e) {

                System.out.println(
                        "Invalid port. Using 5555."
                );
            }
        }

        final String serverHost = host;
        final int serverPort = port;

        SwingUtilities.invokeLater(() -> {

            ChatClientGUI gui =
                    new ChatClientGUI(
                            serverHost,
                            serverPort
                    );

            gui.setVisible(true);
        });
    }
}