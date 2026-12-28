package bai1_multicast;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.net.StandardSocketOptions;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Bài 1: Server phát thông điệp Multicast sử dụng MulticastSocket.
 * Tất cả Client tham gia cùng nhóm IP Multicast (230.0.0.1:4446) sẽ đồng thời nhận được thông điệp.
 */
public class MulticastServer {

    public static final String MULTICAST_GROUP = "230.0.0.1";
    public static final int PORT = 4446;
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    public static void main(String[] args) {
        // Ưu tiên IPv4 để tránh lỗi gán địa chỉ Multicast IPv4 trên một số hệ điều hành (macOS/Linux)
        System.setProperty("java.net.preferIPv4Stack", "true");

        boolean autoMode = args.length > 0 && "--auto".equalsIgnoreCase(args[0]);

        try (MulticastSocket socket = new MulticastSocket()) {
            InetAddress group = InetAddress.getByName(MULTICAST_GROUP);

            // Cho phép các client chạy trên cùng máy (loopback) cũng nhận được gói tin multicast
            socket.setOption(StandardSocketOptions.IP_MULTICAST_LOOP, true);
            // TTL = 1: gói tin chỉ lan truyền trong mạng nội bộ (LAN)
            socket.setTimeToLive(1);

            System.out.println("=== MULTICAST SERVER ĐANG HOẠT ĐỘNG ===");
            System.out.println("Group IP : " + MULTICAST_GROUP);
            System.out.println("Port     : " + PORT);

            // Gửi thông điệp chào mừng ban đầu ngay khi Server khởi chạy
            sendMessage(socket, group, "Xin chào tất cả Client trong nhóm Multicast!");

            if (autoMode) {
                for (int i = 1; i <= 3; i++) {
                    Thread.sleep(500);
                    sendMessage(socket, group, "Thông điệp tự động số " + i + " từ Server");
                }
                System.out.println("Hoàn tất chế độ gửi tự động.");
                return;
            }

            System.out.println("Nhập thông điệp muốn phát tới tất cả Client (gõ 'exit' để thoát):");
            BufferedReader reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if ("exit".equalsIgnoreCase(trimmed) || "quit".equalsIgnoreCase(trimmed)) {
                    sendMessage(socket, group, "[Server] Đã đóng kết nối phát Multicast.");
                    break;
                }
                if (!trimmed.isEmpty()) {
                    sendMessage(socket, group, trimmed);
                }
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("Lỗi Multicast Server: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void sendMessage(MulticastSocket socket, InetAddress group, String message) throws IOException {
        String timestamped = "[" + LocalTime.now().format(TIME_FMT) + "] " + message;
        byte[] buffer = timestamped.getBytes(StandardCharsets.UTF_8);
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length, group, PORT);
        socket.send(packet);
        System.out.println("[Server đã phát] -> " + timestamped);
    }
}
