/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package demo03;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class demo1 {

    // Class quản lý kho vé (shared counter)
    static class TicketCounter {
        private int tickets;
        private final AtomicInteger soldCount = new AtomicInteger(0);

        public TicketCounter(int initialTickets) {
            this.tickets = initialTickets;
        }

        // 1. KHÔNG đồng bộ -> dễ bị Race Condition (bán lố / trùng vé)
        public boolean buyTicketUnsafe(String buyer) {
            if (tickets > 0) {
                try {
                    // Ngủ 1ms để cố tình tạo độ trễ, giúp dễ thấy lỗi Race Condition
                    Thread.sleep(1);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                tickets--;
                soldCount.incrementAndGet();
                return true;
            }
            return false;
        }

        // 2. CÓ đồng bộ bằng synchronized -> đảm bảo tại 1 thời điểm chỉ 1 thread vào
        public synchronized boolean buyTicketSafe(String buyer) {
            if (tickets > 0) {
                try {
                    Thread.sleep(1);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                tickets--;
                soldCount.incrementAndGet();
                return true;
            }
            return false;
        }

        public int getRemainingTickets() {
            return tickets;
        }

        public int getSoldCount() {
            return soldCount.get();
        }
    }

    // Hàm chạy mô phỏng nhiều thread cùng mua vé
    private static void runSimulation(String title, int totalTickets, int numThreads, boolean useSync)
            throws InterruptedException {
        TicketCounter counter = new TicketCounter(totalTickets);
        List<Thread> threads = new ArrayList<>();

        long start = System.currentTimeMillis();

        for (int i = 1; i <= numThreads; i++) {
            final int id = i;
            Thread t = new Thread(() -> {
                if (useSync) {
                    counter.buyTicketSafe("Khach-" + id);
                } else {
                    counter.buyTicketUnsafe("Khach-" + id);
                }
            });
            threads.add(t);
        }

        // Khởi chạy đồng loạt
        for (Thread t : threads) {
            t.start();
        }

        // Chờ tất cả thread chạy xong
        for (Thread t : threads) {
            t.join();
        }

        long elapsed = System.currentTimeMillis() - start;

        System.out.println("=== " + title + " ===");
        System.out.println("So ve ban dau   : " + totalTickets);
        System.out.println("So nguoi mua    : " + numThreads);
        System.out.println("So ve da ban    : " + counter.getSoldCount());
        System.out.println("So ve con lai   : " + counter.getRemainingTickets());
        System.out.println("Kiem tra (Da ban + Con lai = Ban dau): "
                + (counter.getSoldCount() + counter.getRemainingTickets() == totalTickets));
        System.out.println("Thoi gian chay  : " + elapsed + " ms\n");
    }

    public static void main(String[] args) throws InterruptedException {
        int totalTickets = 100;   // Tổng số vé trong kho
        int numBuyers = 200;      // 200 thread cùng tranh nhau mua 100 vé

        runSimulation("KHONG DUNG SYNCHRONIZED (Race Condition)", totalTickets, numBuyers, false);
        runSimulation("CO DUNG SYNCHRONIZED (An toan luong)", totalTickets, numBuyers, true);
    }
}

