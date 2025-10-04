package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class ConnectDatabase {
    public static Connection getConnection() {
        Connection con = null;
        try {
            // Load driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Thay username, password và dbname
            String url = "jdbc:mysql://127.0.0.1:3306/chat_app?useSSL=false&serverTimezone=UTC";
            String user = "root";
            String password = "12345";
            
            // Kết nối
            con = DriverManager.getConnection(url, user, password);
            System.out.println("Kết nối thành công!");
        } catch (ClassNotFoundException e) {
            System.out.println("Driver MySQL không tìm thấy!");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("Lỗi kết nối DB!");
            e.printStackTrace();
        }
        return con;
    }
    public static boolean checkLogin(String username, String password) {
        String sql = "SELECT * FROM users WHERE username=? AND password=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();
            return rs.next(); // true nếu có user tồn tại

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    public static int idUser(String username, String password) {
        String sql = "SELECT id FROM users WHERE username=? AND password=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("id"); // trả về id nếu login đúng
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; // -1 = login fail
    }
    public static Map<Integer, String> getAllUsers() {
        Map<Integer, String> users = new HashMap<>();
        String sql = "SELECT id, username FROM users";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("username");
                users.put(id, name); // lưu id -> name
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }



    // Test kết nối
    public static void main(String[] args) {
        Connection connection = getConnection();
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
