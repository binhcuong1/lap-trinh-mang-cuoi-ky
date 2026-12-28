package bai2_rmi;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

/**
 * Bài 2: Lớp cài đặt đối tượng từ xa (Remote Object).
 */
public class HelloServiceImpl extends UnicastRemoteObject implements HelloService {

    private static final long serialVersionUID = 1L;

    public HelloServiceImpl() throws RemoteException {
        super();
    }

    @Override
    public String sayHello() throws RemoteException {
        System.out.println("Server đã được gọi từ xa");
        return "Xin chào! Đây là phản hồi từ RMI Server.";
    }
}
