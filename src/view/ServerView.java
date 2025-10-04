package view;



import javax.swing.*;

import client.Client;
import severapp.Server;

import java.awt.*;

public class ServerView extends JFrame {
    public JTextField inputField;
    public JTextArea chatArea;
    public JButton sendButton;
    public Server server;

    public void setServer(Server server) {
        this.server = server;
    }
    public void addMessage(String message) {
    	   chatArea.append(message + "\n"); 
    }
    public JTextArea getChatArea() {
        return chatArea;
    }
    public ServerView() {
        getContentPane().setBackground(new Color(0, 64, 128));
        getContentPane().setForeground(new Color(0, 64, 128));
        setTitle("Chat Server");
        setSize(601, 486);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setLayout(null);

        chatArea = new JTextArea();
        chatArea.setFont(new Font("Tahoma", Font.BOLD, 12));
        chatArea.setMargin(new Insets(10, 10, 10, 10)); 
        chatArea.setBounds(30, 52, 531, 274);
        getContentPane().add(chatArea);

        sendButton = new JButton("SEND");
        sendButton.setForeground(new Color(255, 255, 255));
       sendButton.setBackground(new Color(0, 128, 0));
        sendButton.setFont(new Font("Tahoma", Font.PLAIN, 16));
        sendButton.setBounds(409, 400, 152, 39);
        getContentPane().add(sendButton);

        inputField = new JTextField();
        inputField.setFont(new Font("Tahoma", Font.BOLD, 18));
        inputField.setBounds(30, 344, 531, 46);
        getContentPane().add(inputField);
        inputField.setColumns(10);

        JLabel lblNewLabel = new JLabel("SBTC Server Messenger");
        lblNewLabel.setForeground(new Color(255, 255, 255));
        lblNewLabel.setFont(new Font("Tahoma", Font.BOLD, 20));
        lblNewLabel.setBounds(185, 10, 257, 37);
        getContentPane().add(lblNewLabel);
    }

   
}
