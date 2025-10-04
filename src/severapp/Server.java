package severapp;



import java.io.*;
import java.net.*;
import java.nio.file.Files;
import java.util.*;

import config.ConnectDatabase;
import view.ServerView;

public class Server {
	private ServerView view;
	

	static class ClientHandler {
        int userId;
        String username;
        Socket socket;
        DataInputStream dis;
        DataOutputStream dos;

        public ClientHandler(int userId, String username, Socket socket, DataInputStream dis, DataOutputStream dos) {
            this.userId = userId;
            this.username = username;
            this.socket = socket;
            this.dis = dis;
            this.dos = dos;
        }
    }


    private static List<ClientHandler> clients = Collections.synchronizedList(new ArrayList<>());  // Danh sách clients

    public static void startServer(ServerView view) {
        int port = 2209;
        try (ServerSocket serverSocket = new ServerSocket(port)) {
          
            while (true) {
                // Tạo kết nối socket riêng biệt cho mỗi client
                Socket socket = serverSocket.accept();
                DataOutputStream dos = new DataOutputStream(socket.getOutputStream());

                // Xử lý kết nối của client trong một thread mới
                new Thread(() -> handleClient(socket,view)).start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void handleClient(Socket socket,ServerView view) {
        try {
            DataInputStream dis = new DataInputStream(socket.getInputStream());
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());

            String username = dis.readUTF();
            String password = dis.readUTF();

            // Kiểm tra login
            if (!ConnectDatabase.checkLogin(username, password)) {
                dos.writeUTF("LOGIN_FAILED");
                dos.flush();
                socket.close();
                return;
            }

            int userId = ConnectDatabase.idUser(username, password);
            dos.writeUTF("LOGIN_SUCCESS");
            dos.flush();
            view.addMessage(username + " đã đăng nhập thành công.");

            // Tạo ClientHandler và thêm vào danh sách
            ClientHandler client = new ClientHandler(userId, username, socket, dis, dos);
            clients.add(client);

            // Gửi friend list
            sendFriendList(client);

            // Nhận tin nhắn hoặc file
            while (true) {
                String type = dis.readUTF();

                if (type.equals("FILE")) {
                    receiveAndBroadcastFile(client);
                } else {
                    broadcastChat(client.username + ": " + type, client);
                    view.addMessage(client.username + ": " + type);
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
private static void broadcastChat(String message, ClientHandler sender) {
        synchronized (clients) {
            for (ClientHandler client : clients) {
                if (client != sender) {
                    try {
                        client.dos.writeUTF(message);
                        client.dos.flush();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    // Gửi file đến tất cả client khác
    private static void receiveAndBroadcastFile(ClientHandler sender) {
        try {
            String fileName = sender.dis.readUTF();
            long fileSize = sender.dis.readLong();

            File tempFile = new File(fileName);
            try (FileOutputStream fos = new FileOutputStream(tempFile)) {
                byte[] buffer = new byte[4096];
                int bytesRead;
                long remaining = fileSize;
                while (remaining > 0 && (bytesRead = sender.dis.read(buffer, 0, (int) Math.min(buffer.length, remaining))) != -1) {
                    fos.write(buffer, 0, bytesRead);
                    remaining -= bytesRead;
                }
            }

            byte[] allBytes = Files.readAllBytes(tempFile.toPath());

            synchronized (clients) {
                for (ClientHandler client : clients) {
                    if (client != sender) {
                        client.dos.writeUTF("FILE");
                        client.dos.writeUTF(fileName);
                        client.dos.writeLong(allBytes.length);
                        client.dos.write(allBytes);
                        client.dos.flush();
                    }
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Gửi friend list cho 1 client
    private static void sendFriendList(ClientHandler client) throws IOException {
        Map<Integer, String> allUsers = ConnectDatabase.getAllUsers();
        client.dos.writeInt(allUsers.size() - 1);

        for (Map.Entry<Integer, String> entry : allUsers.entrySet()) {
            if (entry.getKey() != client.userId) {
                client.dos.writeInt(entry.getKey());
                client.dos.writeUTF(entry.getValue());
            }
        }
        client.dos.flush();
    }


    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            view.ServerView view = new ServerView();
            view.setVisible(true);
//            new ServerController(view);
            new Thread(() -> startServer(view)).start();
        });
    }
}