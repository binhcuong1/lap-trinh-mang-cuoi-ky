package bai2_rmi;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Bài 2: RMI Server khởi tạo RMI Registry và đăng ký đối tượng HelloService.
 */
public class RMIServer {

    public static final int PORT = 1099;
    public static final String SERVICE_NAME = "HelloService";

    public static void main(String[] args) {
        try {
            // Đảm bảo RMI sử dụng localhost ổn định khi chạy demo trên cùng máy
            System.setProperty("java.rmi.server.hostname", "127.0.0.1");

            Registry registry = LocateRegistry.createRegistry(PORT);
            HelloService service = new HelloServiceImpl();
            registry.rebind(SERVICE_NAME, service);

            System.out.println("=== RMI SERVER ĐANG HOẠT ĐỘNG ===");
            System.out.println("RMI Registry Port : " + PORT);
            System.out.println("Service Name      : " + SERVICE_NAME);
            System.out.println("Đang chờ Client gọi hàm sayHello() từ xa...");
        } catch (RemoteException e) {
            System.err.println("Lỗi khởi động RMI Server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
