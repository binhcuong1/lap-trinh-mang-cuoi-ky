package bai1_multicast;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.net.NetworkInterface;
import java.net.SocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Enumeration;
import java.util.UUID;

/**
 * Bài 1: Client lắng nghe thông điệp Multicast bằng MulticastSocket.
 * Có thể chạy nhiều instance MulticastClient cùng lúc để kiểm chứng nhiều client cùng nhận 1 thông điệp.
 */
public class MulticastClient {

    public static void main(String[] args) {
        System.setProperty("java.net.preferIPv4Stack", "true");

        String clientName = args.length > 0
                ? args[0]
                : "Client-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();

        try (MulticastSocket socket = new MulticastSocket(MulticastServer.PORT)) {
            InetAddress group = InetAddress.getByName(MulticastServer.MULTICAST_GROUP);
            SocketAddress groupAddress = new InetSocketAddress(group, MulticastServer.PORT);

            int joinedCount = joinAllMulticastInterfaces(socket, groupAddress);
            if (joinedCount == 0) {
                // Fallback nếu không tìm thấy interface cụ thể
                NetworkInterface defaultIf = NetworkInterface.getByInetAddress(InetAddress.getLocalHost());
                socket.joinGroup(groupAddress, defaultIf);
            }

            System.out.println("=== " + clientName + " ĐÃ THAM GIA NHÓM MULTICAST ===");
            System.out.println("Đang lắng nghe tại " + MulticastServer.MULTICAST_GROUP + ":" + MulticastServer.PORT + " ...");

            byte[] buffer = new byte[4096];
            while (true) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                String received = new String(
                        packet.getData(),
                        packet.getOffset(),
                        packet.getLength(),
                        StandardCharsets.UTF_8
                );
                System.out.println("[" + clientName + " nhận từ " + packet.getAddress().getHostAddress() + "] " + received);
            }
        } catch (IOException e) {
            System.err.println("Lỗi " + clientName + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Tham gia nhóm multicast trên tất cả NetworkInterface đang hoạt động và hỗ trợ multicast
     * (bao gồm cả loopback lẫn LAN/Wi-Fi) để đảm bảo nhận được gói tin dù chạy local hay qua mạng.
     */
    private static int joinAllMulticastInterfaces(MulticastSocket socket, SocketAddress groupAddress) throws IOException {
        int joined = 0;
        Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
        while (interfaces.hasMoreElements()) {
            NetworkInterface netIf = interfaces.nextElement();
            try {
                if (netIf.isUp() && netIf.supportsMulticast()) {
                    socket.joinGroup(groupAddress, netIf);
                    joined++;
                }
            } catch (IOException ignored) {
                // Bỏ qua các virtual interface không hỗ trợ IPv4 multicast (ví dụ tunnel/awdl)
            }
        }
        return joined;
    }
}
