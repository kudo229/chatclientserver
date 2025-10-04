package client;

import java.io.*;
import java.net.Socket;

import view.ChatWindow;

public class Client implements Runnable {
    private Socket client;
    private DataInputStream dis;
    private DataOutputStream dos;
    private ChatWindow ui;

    public Client(ChatWindow ui) {
        this.ui = ui;
    }

    // Hàm này để LoginView gán socket đã login thành công
    public void setSocket(Socket socket, DataInputStream dis, DataOutputStream dos) {
        this.client = socket;
        this.dis = dis;
        this.dos = dos;
    }

    @Override
    public void run() {
        try {
            // Thread lắng nghe tin nhắn từ server
            new Thread(() -> {
                try {
                    while (true) {
                        String message = dis.readUTF();
                        if (message.equals("FILE")) {
                            receiveFile();
                        } else {
                            ui.addMessage(message);
                            System.out.println(message);
                        }
                    }
                } catch (IOException e) {
                    System.out.println("⚠ Mất kết nối server.");
                }
            }).start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void receiveFile() {
        try {
            String fileName = dis.readUTF();
            long fileSize = dis.readLong();

            File file = new File("D:/downloads/" + fileName);
            file.getParentFile().mkdirs();
            FileOutputStream fos = new FileOutputStream(file);

            byte[] buffer = new byte[4096];
            int bytesRead;
            long remaining = fileSize;

            while (remaining > 0 &&
                    (bytesRead = dis.read(buffer, 0, (int) Math.min(buffer.length, remaining))) != -1) {
                fos.write(buffer, 0, bytesRead);
                remaining -= bytesRead;
            }
            fos.close();

            ui.addFileMessage(file);
            System.out.println("Đã nhận file: " + file.getAbsolutePath());

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void sendMessage(String msg) throws IOException {
        if (msg != null && !msg.isEmpty()) {
            dos.writeUTF(msg);
            dos.flush();
        }
    }

    public void sendFile(File file) throws IOException {
        if (file != null && file.exists()) {
            FileInputStream fis = new FileInputStream(file);

            dos.writeUTF("FILE");
            dos.writeUTF(file.getName());
            dos.writeLong(file.length());

            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                dos.write(buffer, 0, bytesRead);
            }
            dos.flush();
            fis.close();

            System.out.println("File đã được gửi thành công!");
        }
    }
}
