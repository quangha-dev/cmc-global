package main.java.com.shop.model;

import java.io.Serializable;
import java.time.LocalDate;

public class Payment implements Serializable {
    private static final long serialVersionUID = 1L;

    private String paymentId;       // Mã thanh toán (VD: TT001)
    private String orderId;         // Mã đơn hàng liên kết (VD: D001)
    private String method;          // Phương thức thanh toán (VD: Chuyển khoản, Tiền mặt, Thẻ, Ví điện tử)
    private double amount;          // Số tiền thanh toán (VD: 31500000)
    private LocalDate paymentDate;  // Ngày thanh toán (VD: 2024-09-01)
    private String transactionCode; // Mã giao dịch (VD: TXN821A4B)
    private String status;          // Trạng thái thanh toán (VD: Hoàn tất, Chờ xử lý, Hoàn tiền, Hủy)
    private String notes;           // Ghi chú (VD: COD, Khách VIP, Lỗi giao dịch...)
    public Payment() {
    }

    public Payment(String paymentId, String orderId, String method, double amount,
                   LocalDate paymentDate, String transactionCode, String status, String notes) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.method = method;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.transactionCode = transactionCode;
        this.status = status;
        this.notes = notes;
    }
    public String getPaymentId() {
        return paymentId;
    }
    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }
    public String getOrderId() {
        return orderId;
    }
    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }
    public String getMethod() {
        return method;
    }
    public void setMethod(String method) {
        this.method = method;
    }
    public double getAmount() {
        return amount;
    }
    public void setAmount(double amount) {
        this.amount = amount;
    }
    public LocalDate getPaymentDate() {
        return paymentDate;
    }
    public void setPaymentDate(LocalDate paymentDate) {
        this.paymentDate = paymentDate;
    }
    public String getTransactionCode() {
        return transactionCode;
    }
    public void setTransactionCode(String transactionCode) {
        this.transactionCode = transactionCode;
    }
    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }
    public String getNotes() {
        return notes;
    }
    public void setNotes(String notes) {
        this.notes = notes;
    }
    @Override
    public String toString() {
        return paymentId + "," +
                orderId + "," +
                method + "," +
                amount + "," +
                paymentDate + "," +
                transactionCode + "," +
                status + "," +
                notes;
    }
}