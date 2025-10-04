package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import client.Client;

import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.Socket;
import java.util.Arrays;

import model.Friend;


public class LoginView extends JFrame {
    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JTextField textName;
    private JTextField textPass;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                LoginView frame = new LoginView();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public LoginView() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 627, 478);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        textName = new JTextField();
        textName.setBounds(126, 132, 238, 45);
        contentPane.add(textName);

        textPass = new JTextField();
        textPass.setBounds(126, 221, 238, 45);
        contentPane.add(textPass);

        JButton btnLogin = new JButton("Đăng nhập");
        btnLogin.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                doLogin();
            }
        });
        btnLogin.setBounds(126, 330, 172, 59);
        contentPane.add(btnLogin);

        JLabel lblNewLabel = new JLabel("Name");
        lblNewLabel.setBounds(38, 133, 78, 44);
        contentPane.add(lblNewLabel);

        JLabel lblNewLabel_1 = new JLabel("Password");
        lblNewLabel_1.setBounds(38, 221, 78, 45);
        contentPane.add(lblNewLabel_1);
    }

    private void doLogin() {
        String username = textName.getText().trim();
        String password = textPass.getText().trim();

        try {
            // Kết nối server
            Socket socket = new Socket("192.168.104.74", 2209);
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
            DataInputStream dis = new DataInputStream(socket.getInputStream());

            // Gửi request login
         // Gửi từng phần
            dos.writeUTF(username);
            dos.writeUTF(password);
            dos.flush();

            dos.flush();

            // Đọc phản hồi
            String response = dis.readUTF();
            if ("LOGIN_SUCCESS".equals(response)) {
                JOptionPane.showMessageDialog(this, "Đăng nhập thành công!");
               
                // Mở ChatWindow
                ChatWindow chat = new ChatWindow();
                chat.setVisible(true);
                chat.setUser(username);
                int size = dis.readInt();
                for(int i=0;i<=size-1;i++) {
                	int id = dis.readInt();
                    String friendName = dis.readUTF();
                    chat.updateFriendList(Arrays.asList(new Friend(id, friendName)));
                }
             
                // Khởi tạo client chat (truyền ChatWindow để hiển thị tin nhắn)
                Client client = new Client(chat);
                chat.setClient(client);

                // Gắn socket đã login vào client
                client.setSocket(socket, dis, dos);

                // Chạy client
                new Thread(client).start();

                // Đóng login
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Sai tài khoản hoặc mật khẩu!");
                socket.close();
            }

        } catch (IOException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Không kết nối được server!");
        }
    }
}
