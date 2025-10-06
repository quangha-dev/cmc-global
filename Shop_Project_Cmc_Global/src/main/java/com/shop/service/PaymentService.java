package main.java.com.shop.service;

import main.java.com.shop.model.Payment;
import main.java.com.shop.util.InputUtil;

import java.io.*;
import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class PaymentService {
    private static final String FILE_PATH = "data/payments.txt";
    private List<Payment> paymentList;

    public PaymentService() {
        this.paymentList = new ArrayList<>();
        loadFromFile();
    }

    // ===================== 1. XỬ LÝ THANH TOÁN (THÊM GIAO DỊCH MỚI) =====================
    public void addPayment() {
        System.out.println("\n=== THÊM GIAO DỊCH THANH TOÁN ===");

        String paymentId = InputUtil.getNonEmptyString("Nhập mã thanh toán: ");
        if (findPaymentById(paymentId) != null) {
            System.out.println("Mã thanh toán đã tồn tại!");
            return;
        }

        String orderId = InputUtil.getNonEmptyString("Nhập mã đơn hàng: ");
        String method = InputUtil.getNonEmptyString("Nhập phương thức thanh toán (Tiền mặt / Thẻ / Chuyển khoản / Ví điện tử): ");
        double amount = InputUtil.getDouble("Nhập số tiền thanh toán: ");
        LocalDate date = InputUtil.getDate("Nhập ngày thanh toán");
        String transactionCode = InputUtil.getString("Nhập mã giao dịch (nếu có): ");

        System.out.println("Chọn trạng thái:");
        System.out.println("1. Hoàn tất");
        System.out.println("2. Chờ xử lý");
        System.out.println("3. Hoàn tiền / Hủy");
        int choice = InputUtil.getInt("Lựa chọn: ");
        String status = switch (choice) {
            case 1 -> "Hoàn tất";
            case 2 -> "Chờ xử lý";
            case 3 -> "Hoàn tiền";
            default -> "Chờ xử lý";
        };

        String notes = InputUtil.getString("Nhập ghi chú (tùy chọn): ");
        Payment payment = new Payment(paymentId, orderId, method, amount, date, transactionCode, status, notes);
        paymentList.add(payment);
        saveToFile();

        System.out.println("Đã thêm giao dịch thanh toán thành công!");
    }

    // ===================== 2. HOÀN TIỀN / HỦY THANH TOÁN =====================
    public void updatePayment() {
        System.out.println("\n=== CẬP NHẬT THANH TOÁN ===");
        String id = InputUtil.getNonEmptyString("Nhập mã thanh toán cần cập nhật: ");

        Payment payment = findPaymentById(id);
        if (payment == null) {
            System.out.println("Không tìm thấy giao dịch thanh toán!");
            return;
        }

        System.out.println("Thông tin hiện tại:");
        System.out.println(payment);

        String amountStr = InputUtil.getString("Số tiền (" + payment.getAmount() + "): ");
        if (!amountStr.isEmpty()) {
            try {
                payment.setAmount(Double.parseDouble(amountStr));
            } catch (NumberFormatException e) {
                System.out.println("Giá trị không hợp lệ, giữ nguyên.");
            }
        }

        String status = InputUtil.getString("Trạng thái (" + payment.getStatus() + "): ");
        if (!status.isEmpty()) payment.setStatus(status);

        String notes = InputUtil.getString("Ghi chú (" + payment.getNotes() + "): ");
        if (!notes.isEmpty()) payment.setNotes(notes);

        saveToFile();
        System.out.println("Đã cập nhật thông tin thanh toán thành công!");
    }

    public void deletePayment() {
        System.out.println("\n=== XÓA THANH TOÁN ===");
        String id = InputUtil.getNonEmptyString("Nhập mã thanh toán cần xóa: ");

        Payment payment = findPaymentById(id);
        if (payment == null) {
            System.out.println("Không tìm thấy giao dịch thanh toán!");
            return;
        }

        if (InputUtil.getBoolean("Bạn có chắc chắn muốn xóa giao dịch này?")) {
            paymentList.remove(payment);
            saveToFile();
            System.out.println("Đã xóa giao dịch thanh toán thành công!");
        } else System.out.println("Hủy thao tác xóa.");
    }

    // ===================== 3. TÌM KIẾM THANH TOÁN =====================
    public void searchPayment() {
        loadFromFile();
        System.out.println("\n=== TÌM KIẾM THANH TOÁN ===");
        System.out.println("1. Tìm theo mã thanh toán");
        System.out.println("2. Tìm theo mã đơn hàng");
        System.out.println("3. Tìm theo phương thức");

        int choice = InputUtil.getInt("Lựa chọn: ");
        List<Payment> results = new ArrayList<>();

        switch (choice) {
            case 1 -> {
                String paymentId = normalize(InputUtil.getNonEmptyString("Nhập mã thanh toán: "));
                results = paymentList.stream()
                        .filter(p -> normalize(p.getPaymentId()).equals(paymentId))
                        .collect(Collectors.toList());
            }
            case 2 -> {
                String orderId = normalize(InputUtil.getNonEmptyString("Nhập mã đơn hàng: "));
                results = paymentList.stream()
                        .filter(p -> normalize(p.getOrderId()).equals(orderId))
                        .collect(Collectors.toList());
            }
            case 3 -> {
                String methodInput = normalize(InputUtil.getNonEmptyString("Nhập phương thức thanh toán: "));
                results = paymentList.stream()
                        .filter(p -> normalize(p.getMethod()).contains(methodInput))
                        .collect(Collectors.toList());
            }
            default -> {
                System.out.println("Lựa chọn không hợp lệ!");
                return;
            }
        }

        if (results.isEmpty()) System.out.println("Không tìm thấy bản ghi thanh toán nào!");
        else {
            System.out.println("\nKết quả tìm kiếm:");
            displayPaymentList(results);
        }
    }

    // ===================== 4. BÁO CÁO DOANH THU THEO NGÀY =====================
    public void generateDailyReport() {
        System.out.println("\n=== BÁO CÁO DOANH THU THEO NGÀY ===");
        LocalDate date = InputUtil.getDate("Nhập ngày cần thống kê (yyyy-MM-dd): ");

        List<Payment> results = paymentList.stream()
                .filter(p -> normalize(p.getStatus()).contains("hoan tat")
                        && p.getPaymentDate().equals(date))
                .collect(Collectors.toList());

        if (results.isEmpty()) {
            System.out.println("Không có giao dịch nào trong ngày " + date);
            return;
        }

        double total = results.stream().mapToDouble(Payment::getAmount).sum();
        System.out.println("Tổng doanh thu ngày " + date + ": " + String.format("%.0f", total) + " VND");
        displayPaymentList(results);
    }

    // ===================== 5. BÁO CÁO DOANH THU THEO PHƯƠNG THỨC =====================
    public void generateMethodReport() {
        System.out.println("\n=== BÁO CÁO DOANH THU THEO PHƯƠNG THỨC ===");
        String methodInput = normalize(InputUtil.getNonEmptyString("Nhập phương thức thanh toán: "));

        List<Payment> results = paymentList.stream()
                .filter(p -> normalize(p.getMethod()).contains(methodInput)
                        && normalize(p.getStatus()).contains("hoan tat"))
                .collect(Collectors.toList());

        if (results.isEmpty()) {
            System.out.println("Không có giao dịch nào bằng phương thức: " + methodInput);
            return;
        }

        double total = results.stream().mapToDouble(Payment::getAmount).sum();
        System.out.println("Tổng doanh thu bằng phương thức '" + methodInput + "': "
                + String.format("%.0f", total) + " VND");
        displayPaymentList(results);
    }

    // ===================== 7. XUẤT DANH SÁCH / LƯU FILE =====================
    public void displayAllPayments() {
        System.out.println("\n=== DANH SÁCH THANH TOÁN ===");
        if (paymentList.isEmpty()) {
            System.out.println("Chưa có giao dịch thanh toán nào!");
            return;
        }

        System.out.printf("%-10s %-10s %-15s %-15s %-12s %-15s %-15s %-15s%n",
                "Mã TT", "Mã Đơn", "Phương thức", "Số tiền", "Ngày TT", "Mã GD", "Trạng thái", "Ghi chú");
        System.out.println("=".repeat(110));

        for (Payment p : paymentList) {
            System.out.printf("%-10s %-10s %-15s %-15.0f %-12s %-15s %-15s %-15s%n",
                    p.getPaymentId(), p.getOrderId(), p.getMethod(),
                    p.getAmount(), p.getPaymentDate(),
                    p.getTransactionCode(), p.getStatus(), p.getNotes());
        }
    }

    public void saveToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH))) {
            for (Payment p : paymentList) {
                writer.write(p.toString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Lỗi khi lưu file: " + e.getMessage());
        }
    }

    public void loadFromFile() {
        paymentList.clear();
        File file = new File(FILE_PATH);
        if (!file.exists()) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 8) {
                    Payment p = new Payment(parts[0], parts[1], parts[2],
                            Double.parseDouble(parts[3]),
                            LocalDate.parse(parts[4]),
                            parts[5], parts[6], parts[7]);
                    paymentList.add(p);
                }
            }
        } catch (IOException e) {
            System.err.println("Lỗi đọc file: " + e.getMessage());
        }
    }

    // ===================== CÁC HÀM TIỆN ÍCH =====================
    private String normalize(String text) {
        if (text == null) return "";
        String t = text.replace("\uFEFF", "")
                .replaceAll("\\p{Zs}+", " ")
                .trim().toLowerCase();
        t = Normalizer.normalize(t, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .replace('đ', 'd')
                .replaceAll("\\s+", " ")
                .replaceAll("[^a-z0-9 ]", "");
        return t;
    }

    public Payment findPaymentById(String id) {
        return paymentList.stream()
                .filter(p -> p.getPaymentId().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    private void displayPaymentList(List<Payment> list) {
        System.out.printf("%-10s %-10s %-15s %-15s %-12s %-15s %-15s %-15s%n",
                "Mã TT", "Mã Đơn", "Phương thức", "Số tiền", "Ngày TT", "Mã GD", "Trạng thái", "Ghi chú");
        System.out.println("=".repeat(110));
        for (Payment p : list) {
            System.out.printf("%-10s %-10s %-15s %-15.0f %-12s %-15s %-15s %-15s%n",
                    p.getPaymentId(), p.getOrderId(), p.getMethod(),
                    p.getAmount(), p.getPaymentDate(),
                    p.getTransactionCode(), p.getStatus(), p.getNotes());
        }
    }

    public List<Payment> getAllPayments() {
        return new ArrayList<>(paymentList);
    }
}
