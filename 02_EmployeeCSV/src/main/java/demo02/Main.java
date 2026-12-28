package demo02;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws IOException {
        List<Employee> employees = new ArrayList<>();
        System.out.println("=== DEMO 02: SCANNER VA PRINTWRITER ===");

        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            int count = readEmployeeCount(scanner);
            for (int i = 0; i < count; i++) {
                System.out.println("--- Nhan vien " + (i + 1) + " ---");
                String id = readRequiredText(scanner, "Ma nhan vien: ");
                String fullName = readRequiredText(scanner, "Ho ten: ");
                String department = readRequiredText(scanner, "Phong ban: ");
                BigDecimal salary = readSalary(scanner);
                employees.add(new Employee(id, fullName, department, salary));
            }
        }

        Path csvFile = Path.of("output", "employee.csv");
        Files.createDirectories(csvFile.getParent());
        try (PrintWriter writer = new PrintWriter(csvFile.toFile(), StandardCharsets.UTF_8)) {
            // BOM giup Excel nhan dien dung tieng Viet trong file UTF-8.
            writer.write('\uFEFF');
            writer.println("Ma nhan vien,Ho ten,Phong ban,Luong");
            for (Employee employee : employees) {
                writer.println(employee.toCsvRow());
            }
            if (writer.checkError()) {
                throw new IOException("Khong the ghi file CSV: " + csvFile.toAbsolutePath());
            }
        }

        System.out.println("=== NOI DUNG CSV ===");
        String csvContent = Files.readString(csvFile, StandardCharsets.UTF_8);
        // Chi bo BOM khi hien thi, file CSV van giu BOM cho Excel.
        System.out.print(csvContent.substring(1));
        System.out.println("So nhan vien da luu: " + employees.size());
        System.out.println("Duong dan file: " + csvFile.toAbsolutePath());
    }

    private static int readEmployeeCount(Scanner scanner) {
        while (true) {
            String value = readRequiredText(scanner, "Nhap so luong nhan vien (> 0): ");
            try {
                int count = Integer.parseInt(value);
                if (count > 0) {
                    return count;
                }
            } catch (NumberFormatException e) {
                // Thong bao va cho nguoi dung nhap lai o ben duoi.
            }
            System.out.println("So luong phai la so nguyen duong.");
        }
    }

    private static String readRequiredText(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            System.out.flush();
            if (!scanner.hasNextLine()) {
                throw new IllegalArgumentException("Du lieu nhap ket thuc som; chua ghi file CSV.");
            }
            String value = scanner.nextLine().trim();
            if (!value.isBlank()) {
                return value;
            }
            System.out.println("Du lieu khong duoc de trong.");
        }
    }

    private static BigDecimal readSalary(Scanner scanner) {
        while (true) {
            String value = readRequiredText(scanner, "Luong (>= 0, dung dau cham cho phan thap phan): ");
            try {
                BigDecimal salary = new BigDecimal(value);
                if (salary.signum() >= 0) {
                    return salary;
                }
            } catch (NumberFormatException e) {
                // Thong bao va cho nguoi dung nhap lai o ben duoi.
            }
            System.out.println("Luong phai la so khong am.");
        }
    }
}
