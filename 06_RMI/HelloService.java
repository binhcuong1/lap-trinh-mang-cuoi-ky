package bai2_rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Bài 2: Remote Interface định nghĩa các phương thức có thể gọi từ xa qua RMI.
 */
public interface HelloService extends Remote {

    /**
     * Phương thức được Client gọi từ xa trên Server.
     *
     * @return Thông điệp phản hồi từ Server
     * @throws RemoteException khi xảy ra lỗi giao tiếp mạng/RMI
     */
    String sayHello() throws RemoteException;
}
