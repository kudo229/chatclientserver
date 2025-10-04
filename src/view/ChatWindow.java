package view;

import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import client.Client;
import model.Friend;

public class ChatWindow extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JTextField textField;

    private JLabel lbUserName;
    private JButton btnSend;
    private Client client;

    private JPanel messagePanel;
    private JScrollPane scrollPane;

    private DefaultListModel<Friend> friendListModel ;
    private JList<Friend> friendList ;
    private Friend friend;
    public void setClient(Client client) {
        this.client = client;
    }

    public void setUser(String user) {
        lbUserName.setText(user);
    }

    public void addMessage(String msg) {
        JLabel label = new JLabel(msg);
        messagePanel.add(label);
        messagePanel.revalidate();
        messagePanel.repaint();
    }

    public void addImage(File file) {
        ImageIcon icon = new ImageIcon(file.getAbsolutePath());
        Image img = icon.getImage().getScaledInstance(200, 200, Image.SCALE_SMOOTH);
        icon = new ImageIcon(img);

        JLabel imgLabel = new JLabel(icon);
        messagePanel.add(imgLabel);
        messagePanel.revalidate();
        messagePanel.repaint();
    }

    public void addFileMessage(File file) {
        javax.swing.filechooser.FileSystemView fileSystemView =
                javax.swing.filechooser.FileSystemView.getFileSystemView();
        javax.swing.Icon fileIcon = fileSystemView.getSystemIcon(file);

        JButton fileButton = new JButton(file.getName(), fileIcon);
        fileButton.setHorizontalAlignment(JButton.LEFT);

        fileButton.addActionListener(e -> {
            try {
                if (file.exists()) {
                    java.awt.Desktop.getDesktop().open(file);
                    new FileReader(file); // chỉ mở file, chưa dùng đọc nội dung
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        messagePanel.add(fileButton);
        messagePanel.revalidate();
        messagePanel.repaint();
    }

 // Cập nhật danh sách bạn bè
    public void updateFriendList(List<Friend> users) {
        friendListModel.clear();
        for (Friend user : users) {
            friendListModel.addElement(user);
        }
    }


    public ChatWindow() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 800, 500);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);

        // ====== Danh sách bạn bè bên trái ======
        friendListModel = new DefaultListModel<>();
        contentPane.setLayout(null);
        friendList = new JList<>(friendListModel);
        friendList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Friend selected = friendList.getSelectedValue();
                if (selected != null) {
                    System.out.println("Chọn user: " + selected.getName() + " - ID: " + selected.getId());
                   
                }
            }
        });
        
        JScrollPane friendScrollPane = new JScrollPane(friendList);
        friendScrollPane.setBounds(10, 51, 150, 410);
        contentPane.add(friendScrollPane);

        // ====== Panel chứa tin nhắn ======
        messagePanel = new JPanel();
        messagePanel.setBackground(Color.WHITE);
        messagePanel.setLayout(new BoxLayout(messagePanel, BoxLayout.Y_AXIS));

        scrollPane = new JScrollPane(messagePanel);
        scrollPane.setBounds(170, 51, 600, 350);
        contentPane.add(scrollPane);

        // ====== Label tên user ======
        lbUserName = new JLabel("Chưa đăng nhập");
        lbUserName.setBounds(28, 10, 200, 33);
        lbUserName.setFont(new Font("Tahoma", Font.BOLD, 14));
        contentPane.add(lbUserName);

        // ====== Ô nhập tin nhắn ======
        textField = new JTextField();
        textField.setBounds(227, 413, 420, 48);
        contentPane.add(textField);
        textField.setColumns(10);

        // ====== Nút gửi ======
        btnSend = new JButton("Gửi");
        btnSend.setBounds(685, 411, 85, 51);
        btnSend.addActionListener(e -> {
            if (client != null) {
                String msg = textField.getText();
                if (!msg.isEmpty()) {
                    addMessage("Bạn: " + msg);
                    try {
                        client.sendMessage(msg);
                    } catch (IOException e1) {
                        e1.printStackTrace();
                    }
                    textField.setText("");
                }
            }
        });
        contentPane.add(btnSend);

        // ====== Nút chọn file ======
        JButton btnFile = new JButton("📎");
        btnFile.setBounds(170, 412, 50, 48);
        btnFile.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            int response = fileChooser.showOpenDialog(null);
            if (response == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                try {
                    if (client != null) client.sendFile(file);
                } catch (IOException e1) {
                    e1.printStackTrace();
                }

                String name = file.getName().toLowerCase();
                if (name.endsWith(".jpg") || name.endsWith(".jpeg") ||
                    name.endsWith(".png") || name.endsWith(".gif")) {
                    addImage(file);
                } else {
                    addFileMessage(file);
                }
            }
        });
        contentPane.add(btnFile);
    }

  
}
