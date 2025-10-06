package main.java.com.shop;
import main.java.com.shop.service.PaymentService;
import main.java.com.shop.service.ProductService;
import main.java.com.shop.service.CustomerService;
import main.java.com.shop.util.InputUtil;

public class ShopApplication {
    public static void main(String[] args) {
        ProductService productService = new ProductService();
        CustomerService customerService = new CustomerService();
        PaymentService paymentService = new PaymentService();
        while (true) {
            System.out.println("\n HE THONG QUAN LY CUA HANG ");
            System.out.println("1. Quan ly san pham");
            System.out.println("2. Quan ly khach hang");
            System.out.println("3. Quan ly thanh toan");
            System.out.println("0. Thoat");
            int choice = InputUtil.getInt("Chon chuc nang: ");
            switch (choice) {
                case 1:
                    productMenu(productService);
                    break;
                case 2:
                    customerMenu(customerService);
                    break;
                case 3:
                    paymentMenu(paymentService);
                    break;
                case 0:
                    System.out.println("Thoat chuong trinh.");
                    return;
                default:
                    System.out.println("Lua chon khong hop le!");
            }
        }

    }
    // Menu quan ly thanh toan
    private static void paymentMenu(PaymentService service) {
        while (true) {
            System.out.println("\n--- QUAN LY THANH TOAN ---");
            System.out.println("1. Them giao dich thanh toan");
            System.out.println("2. Hien thi danh sach thanh toan");
            System.out.println("3. Cap nhat thong tin thanh toan");
            System.out.println("4. Xoa giao dich thanh toan");
            System.out.println("5. Tim kiem thanh toan");
            System.out.println("6. Bao cao doanh thu theo ngay");
            System.out.println("7. Bao cao doanh thu theo phuong thuc");
            System.out.println("0. Quay lai");
            int choice = InputUtil.getInt("Chon chuc nang: ");

            switch (choice) {
                case 1 -> service.addPayment();
                case 2 -> service.displayAllPayments();
                case 3 -> service.updatePayment();
                case 4 -> service.deletePayment();
                case 5 -> service.searchPayment();
                case 6 -> service.generateDailyReport();
                case 7 -> service.generateMethodReport();
                case 0 -> {
                    System.out.println("Quay lai menu chinh...");
                    return;
                }
                default -> System.out.println("Lua chon khong hop le!");
            }
        }
    }
    private static void productMenu(ProductService service) {
        while (true) {
            System.out.println("\n--- Quan Ly San Pham ---");
            System.out.println("1. Them san pham moi vao danh sach");
            System.out.println("2. Hien thi danh sach san pham");
            System.out.println("3. Cap nhat san pham");
            System.out.println("4. Xoa san pham");
            System.out.println("0. Quay lai");
            int choice = InputUtil.getInt("Chon chuc nang: ");
            switch (choice) {
                case 1:
                    service.addProduct();
                    break;
                case 2:
                    service.displayAllProducts();
                    break;
                case 3:
                    service.updateProduct();
                    break;
                case 4:
                    service.deleteProduct();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Lua chon khong hop le!");
            }
        }
    }

    // ===================== MENU KHACH HANG =====================
    private static void customerMenu(CustomerService service) {
        while (true) {
            System.out.println("\n--- QUAN LY KHACH HANG ---");
            System.out.println("1. Them khach hang moi");
            System.out.println("2. Sua thong tin khach hang");
            System.out.println("3. Xoa khach hang");
            System.out.println("4. Hien thi danh sach khach hang");
            System.out.println("0. Quay lai");
            int choice = InputUtil.getInt("Chon chuc nang: ");

            switch (choice) {
                case 1 -> service.addCustomer();
                case 2 -> service.editCustomer();
                case 3 -> service.deleteCustomer();
                case 4 -> service.displayAllCustomers();
                case 0 -> {
                    System.out.println("🔙 Quay lai menu chinh...");
                    return;
                }
                default -> System.out.println("⚠️ Lua chon khong hop le!");
            }
        }
    }

}