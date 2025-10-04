package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import controller.LoginController;
import java.awt.*;
import java.awt.event.*;

public class LoginView extends JFrame {
    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JTextField textName;
    private JTextField textPass;
    public LoginController controller; // Tham chiếu đến controller

    public LoginView() {
        // Khởi tạo controller và truyền tham chiếu đến view
        controller = new LoginController(this);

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
                controller.doLogin();  // Gọi controller khi nhấn đăng nhập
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

    // Các phương thức để lấy thông tin người dùng và hiển thị thông báo
    public String getUsername() {
        return textName.getText().trim();
    }

    public String getPassword() {
        return textPass.getText().trim();
    }

    public void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    public void openChatWindow(String username) {
        ChatWindow chat = new ChatWindow();
        chat.setVisible(true);
        chat.setUser(username);
        // Add additional setup for the chat window
    }

    public void closeWindow() {
        this.dispose();
    }
}
