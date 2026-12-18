/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ServerFramework;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
/**
 *
 * @author olani
 */
public class ChatClientGUI extends JFrame implements ChatIF{
    

    private static final long serialVersionUID = 1L;

    private ChatClient client;

    private final String serverHost;
    private final int serverPort;

    private JTextArea chatArea;
    private JTextField messageField;
    private JLabel selectedFileLabel;
    private JComboBox<String> fileList;

    private JMenuItem openMenuItem;
    private JMenuItem closeMenuItem;

    private File selectedFile;

    public ChatClientGUI(String host, int port) {

        serverHost = host;
        serverPort = port;

        setTitle("COMP258 FTP Client");
        setSize(700, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        buildInterface();
        buildMenu();

        display("Disconnected. Select Server > Open to connect.");
    }

    // Creates the Server menu.
    private void buildMenu() {

        JMenuBar menuBar = new JMenuBar();

        JMenu serverMenu = new JMenu("Server");

        openMenuItem = new JMenuItem("Open");
        closeMenuItem = new JMenuItem("Close");

        openMenuItem.addActionListener(e -> connectToServer());
        closeMenuItem.addActionListener(e -> disconnectFromServer());

        serverMenu.add(openMenuItem);
        serverMenu.add(closeMenuItem);

        menuBar.add(serverMenu);

        setJMenuBar(menuBar);

        closeMenuItem.setEnabled(false);
    }

    // Connects to the FTP server.
    private void connectToServer() {

        if (client != null && client.isConnected()) {
            display("Already connected to the server.");
            return;
        }

        try {
            client = new ChatClient(serverHost, serverPort, this);

            openMenuItem.setEnabled(false);
            closeMenuItem.setEnabled(true);

            display("Connected to " + serverHost + ":" + serverPort);

            refreshFileList();

        } catch (IOException e) {

            client = null;

            openMenuItem.setEnabled(true);
            closeMenuItem.setEnabled(false);

            display("Could not connect to server: " + e.getMessage());

            JOptionPane.showMessageDialog(
                this,
                "Could not connect to the server.\n" + e.getMessage(),
                "Connection Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Disconnects from the FTP server without closing the GUI.
    private void disconnectFromServer() {

        if (client == null) {
            display("You are not connected to the server.");
            return;
        }

        try {
            client.closeConnection();
            client = null;

            openMenuItem.setEnabled(true);
            closeMenuItem.setEnabled(false);

            display("Disconnected from the server.");

        } catch (IOException e) {

            display("Error disconnecting: " + e.getMessage());
        }
    }

    // Creates all the graphical interface components.
    private void buildInterface() {

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Chat display.
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);

        JScrollPane chatScroll = new JScrollPane(chatArea);

        // Chat message controls.
        JPanel messagePanel = new JPanel(new BorderLayout(5, 5));

        messageField = new JTextField();

        JButton sendButton = new JButton("Send");
        sendButton.addActionListener(e -> sendMessage());

        messageField.addActionListener(e -> sendMessage());

        messagePanel.add(messageField, BorderLayout.CENTER);
        messagePanel.add(sendButton, BorderLayout.EAST);

        JPanel chatPanel = new JPanel(new BorderLayout(5, 5));
        chatPanel.add(new JLabel("Chat Messages"), BorderLayout.NORTH);
        chatPanel.add(chatScroll, BorderLayout.CENTER);
        chatPanel.add(messagePanel, BorderLayout.SOUTH);

        // File selection controls.
        JPanel uploadPanel = new JPanel(new GridLayout(3, 1, 5, 5));

        JButton browseButton = new JButton("Browse");
        JButton saveButton = new JButton("Save / Upload");

        selectedFileLabel = new JLabel("No file selected");

        browseButton.addActionListener(e -> browseForFile());
        saveButton.addActionListener(e -> uploadSelectedFile());

        JPanel browseRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        browseRow.add(browseButton);
        browseRow.add(selectedFileLabel);

        JPanel uploadRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        uploadRow.add(saveButton);

        uploadPanel.add(new JLabel("Upload a file to the server"));
        uploadPanel.add(browseRow);
        uploadPanel.add(uploadRow);

        // Server file list controls.
        JPanel downloadPanel = new JPanel(new GridLayout(3, 1, 5, 5));

        fileList = new JComboBox<>();

        JButton refreshButton = new JButton("Refresh File List");
        JButton downloadButton = new JButton("Download");

        refreshButton.addActionListener(e -> refreshFileList());
        downloadButton.addActionListener(e -> downloadSelectedFile());

        JPanel fileRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fileRow.add(new JLabel("Available server files:"));
        fileRow.add(fileList);

        JPanel downloadButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        downloadButtons.add(refreshButton);
        downloadButtons.add(downloadButton);

        downloadPanel.add(new JLabel("Download a file from the server"));
        downloadPanel.add(fileRow);
        downloadPanel.add(downloadButtons);

        // FTP controls.
        JPanel ftpPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        ftpPanel.add(uploadPanel);
        ftpPanel.add(downloadPanel);

        mainPanel.add(chatPanel, BorderLayout.CENTER);
        mainPanel.add(ftpPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    // Opens the file chooser.
    private void browseForFile() {

        JFileChooser chooser = new JFileChooser();

        int result = chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {

            selectedFile = chooser.getSelectedFile();

            selectedFileLabel.setText(selectedFile.getName());

            display("Selected file: " + selectedFile.getName());
        }
    }

    // Uploads the selected file.
    private void uploadSelectedFile() {

        if (!isConnected()) {
            display("Not connected. Select Server > Open first.");
            return;
        }

        if (selectedFile == null) {
            JOptionPane.showMessageDialog(
                this,
                "Please browse and select a file first."
            );
            return;
        }

        client.uploadFile(selectedFile);
    }

    // Requests the server's file list.
    private void refreshFileList() {

        if (!isConnected()) {
            display("Not connected. Select Server > Open first.");
            return;
        }

        client.requestFileList();
    }

    // Downloads the selected server file.
    private void downloadSelectedFile() {

        if (!isConnected()) {
            display("Not connected. Select Server > Open first.");
            return;
        }

        String filename = (String) fileList.getSelectedItem();

        if (filename == null) {
            JOptionPane.showMessageDialog(
                this,
                "Please select a file from the server list."
            );
            return;
        }

        client.downloadFile(filename);
    }

    // Sends a normal chat message.
    private void sendMessage() {

        if (!isConnected()) {
            display("Not connected. Select Server > Open first.");
            return;
        }

        String message = messageField.getText().trim();

        if (!message.isEmpty()) {
            client.handleMessageFromClientUI(message);
            messageField.setText("");
        }
    }

    // Checks whether the client is connected.
    private boolean isConnected() {
        return client != null && client.isConnected();
    }

    // Updates the file list after receiving a server response.
    public void updateFileList(ArrayList<String> files) {

        SwingUtilities.invokeLater(() -> {

            fileList.removeAllItems();

            for (String filename : files) {
                fileList.addItem(filename);
            }

            if (files.isEmpty()) {
                display("The server currently has no uploaded files.");
            } else {
                display("Server file list updated.");
            }
        });
    }

    // Displays messages safely on the Swing event thread.
    @Override
    public void display(String message) {

        SwingUtilities.invokeLater(() -> {
            chatArea.append(message + "\n");
            chatArea.setCaretPosition(chatArea.getDocument().getLength());
        });
    }

    // Launches the graphical client.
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
                System.out.println("Invalid port. Using 5555.");
            }
        }

        final String serverHost = host;
        final int serverPort = port;

        SwingUtilities.invokeLater(() -> {
            ChatClientGUI gui =
                new ChatClientGUI(serverHost, serverPort);

            gui.setVisible(true);
        });
    }
}
