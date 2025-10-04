package controller;

// đã tách Lớp loginView ra thành loginView và LoginController để điều khiển giao diện và lớp main để chạy client.

import view.LoginView;
import java.io.*;
import java.net.Socket;
import model.Friend;
import client.Client;
import java.util.Arrays;
import view.ChatWindow;

public class LoginController {
    private LoginView view;
    private ChatWindow chat;

    // Constructor để nhận tham chiếu tới LoginView
    public LoginController(LoginView view) {
        this.view = view;
        
    }

    // Phương thức để thực hiện đăng nhập
    public void doLogin() {
        String username = view.getUsername();
        String password = view.getPassword();

        try {
            // Kết nối server
            Socket socket = new Socket("127.0.0.1", 2209);
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
            DataInputStream dis = new DataInputStream(socket.getInputStream());

            // Gửi request login
            dos.writeUTF(username);
            dos.writeUTF(password);
            dos.flush();

            // Đọc phản hồi
            String response = dis.readUTF();
            if ("LOGIN_SUCCESS".equals(response)) {
                view.showMessage("Đăng nhập thành công!");

                // Mở cửa sổ chat
                view.openChatWindow(username);

                int size = dis.readInt();
                for (int i = 0; i <= size - 1; i++) {
                    int id = dis.readInt();
                    String friendName = dis.readUTF();
                    // Cập nhật danh sách bạn bè
                    // You can update the friend list here.
                }

                // Khởi tạo client chat (truyền ChatWindow để hiển thị tin nhắn)
                Client client = new Client(chat);
                
                // Gắn socket đã login vào client
                client.setSocket(socket, dis, dos);

                // Chạy client
                new Thread(client).start();

                // Đóng cửa sổ login
                view.closeWindow();
            } else {
                view.showMessage("Sai tài khoản hoặc mật khẩu!");
                socket.close();
            }

        } catch (IOException ex) {
            ex.printStackTrace();
            view.showMessage("Không kết nối được server!");
        }
    }

    // Phương thức main để chạy ứng dụng từ LoginController
    public static void main(String[] args) {
        // Khởi tạo LoginView và hiển thị giao diện người dùng
        LoginView frame = new LoginView();
        frame.setVisible(true);
    }
}
