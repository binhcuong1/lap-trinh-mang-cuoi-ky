package demo02;

import java.math.BigDecimal;

public class Employee {
    private final String id;
    private final String fullName;
    private final String department;
    private final BigDecimal salary;

    public Employee(String id, String fullName, String department, BigDecimal salary) {
        if (id == null || id.isBlank() || fullName == null || fullName.isBlank()
                || department == null || department.isBlank()) {
            throw new IllegalArgumentException("Thong tin nhan vien khong duoc de trong.");
        }
        if (salary == null || salary.signum() < 0) {
            throw new IllegalArgumentException("Luong phai la so khong am.");
        }
        this.id = id.trim();
        this.fullName = fullName.trim();
        this.department = department.trim();
        this.salary = salary;
    }

    public String toCsvRow() {
        return escapeCsv(id) + "," + escapeCsv(fullName) + ","
                + escapeCsv(department) + "," + salary.stripTrailingZeros().toPlainString();
    }

    private static String escapeCsv(String value) {
        // Truong co dau phay, ngoac kep hoac xuong dong phai dat trong ngoac kep.
        if (value.contains(",") || value.contains("\"")
                || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
