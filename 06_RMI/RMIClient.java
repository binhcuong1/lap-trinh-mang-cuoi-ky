package bai2_rmi;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Bài 2: RMI Client kết nối tới RMI Registry, tìm đối tượng HelloService và gọi hàm sayHello().
 */
public class RMIClient {

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "127.0.0.1";

        try {
            System.out.println("=== RMI CLIENT ===");
            System.out.println("Đang kết nối tới RMI Registry tại " + host + ":" + RMIServer.PORT + "...");

            Registry registry = LocateRegistry.getRegistry(host, RMIServer.PORT);
            HelloService service = (HelloService) registry.lookup(RMIServer.SERVICE_NAME);

            System.out.println("Đang gọi hàm sayHello() từ xa...");
            String response = service.sayHello();

            System.out.println("Kết quả nhận được từ Server: " + response);
        } catch (RemoteException | NotBoundException e) {
            System.err.println("Lỗi RMI Client: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
