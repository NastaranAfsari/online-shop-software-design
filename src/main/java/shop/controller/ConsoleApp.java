package shop.controller;

import shop.model.User;
import shop.service.UserSession;

import java.util.NoSuchElementException;

/** Entry point of the presentation layer: shows the right menu for guest, customer or admin. */
public class ConsoleApp {
    private final ConsoleIO io;
    private final UserSession session;
    private final AuthController authController;
    private final ProfileController profileController;
    private final ProductController productController;
    private final CartController cartController;
    private final OrderController orderController;
    private final AdminController adminController;
    private boolean running = true;

    public ConsoleApp(ConsoleIO io, UserSession session, AuthController authController, ProfileController profileController,
                      ProductController productController, CartController cartController, OrderController orderController, AdminController adminController) {
        this.io = io;
        this.session = session;
        this.authController = authController;
        this.profileController = profileController;
        this.productController = productController;
        this.cartController = cartController;
        this.orderController = orderController;
        this.adminController = adminController;
    }

    public void start() {
        try {
            while (running) {
                if (!session.isLoggedIn()) {
                    showGuestMenu();
                } else if (session.isAdmin()) {
                    showAdminMenu();
                } else {
                    showCustomerMenu();
                }
            }
        } catch (NoSuchElementException endOfInput) {
            io.println("\nInput closed. Goodbye!");
        }
    }

    private void showGuestMenu() {
        io.println("\n=== Welcome to Online Shop ===");
        io.println("1. Login");
        io.println("2. Register");
        io.println("3. Browse products");
        io.println("4. Search products");
        io.println("5. Filter & sort products");
        io.println("6. Product details");
        io.println("7. Forgot password");
        io.println("0. Exit");
        String choice = io.readLine("Select an option: ");
        io.runSafely(() -> {
            switch (choice) {
                case "1": authController.login(); break;
                case "2": authController.register(); break;
                case "3": productController.browse(); break;
                case "4": productController.search(); break;
                case "5": productController.filterAndSort(); break;
                case "6": productController.showDetails(); break;
                case "7": authController.forgotPassword(); break;
                case "0":
                    io.println("Goodbye!");
                    running = false;
                    break;
                default: io.println("Invalid option. Please try again.");
            }
        });
    }

    private void showCustomerMenu() {
        User user = session.getCurrentUser();
        io.println("\n=== Customer Menu (" + user.getFullName() + ") ===");
        io.println("1. Browse products");
        io.println("2. Search products");
        io.println("3. Filter & sort products");
        io.println("4. Product details");
        io.println("5. View cart");
        io.println("6. Add product to cart");
        io.println("7. Change product quantity in cart");
        io.println("8. Remove product from cart");
        io.println("9. Clear cart");
        io.println("10. Checkout / place order");
        io.println("11. Pay pending order");
        io.println("12. My orders");
        io.println("13. Order details");
        io.println("14. Cancel pending order");
        io.println("15. Rate a purchased product");
        io.println("16. Comment on a purchased product");
        io.println("17. My profile");
        io.println("18. Edit profile / manage addresses");
        io.println("19. Logout");
        String choice = io.readLine("Select an option: ");
        io.runSafely(() -> {
            switch (choice) {
                case "1": productController.browse(); break;
                case "2": productController.search(); break;
                case "3": productController.filterAndSort(); break;
                case "4": productController.showDetails(); break;
                case "5": cartController.view(); break;
                case "6": cartController.add(); break;
                case "7": cartController.changeQuantity(); break;
                case "8": cartController.remove(); break;
                case "9": cartController.clear(); break;
                case "10": orderController.checkout(); break;
                case "11": orderController.payPending(); break;
                case "12": orderController.viewOrders(); break;
                case "13": orderController.viewOrderDetails(); break;
                case "14": orderController.cancelPending(); break;
                case "15": productController.rate(); break;
                case "16": productController.comment(); break;
                case "17": profileController.viewProfile(); break;
                case "18": profileController.manage(); break;
                case "19": authController.logout(); break;
                default: io.println("Invalid option.");
            }
        });
    }

    private void showAdminMenu() {
        User user = session.getCurrentUser();
        io.println("\n=== Admin Panel (" + user.getFullName() + ") ===");
        io.println("1. Add category");
        io.println("2. Enable/disable category");
        io.println("3. Add product");
        io.println("4. Edit product");
        io.println("5. Enable/disable product");
        io.println("6. View all products (catalog: price, brand, rating, active/inactive)");
        io.println("7. View inventory (warehouse: stock, sold units, stock state)");
        io.println("8. Change stock / stock history");
        io.println("9. View orders (filter by status)");
        io.println("10. Order details");
        io.println("11. Update order status");
        io.println("12. Logout");
        String choice = io.readLine("Select an option: ");
        io.runSafely(() -> {
            switch (choice) {
                case "1": adminController.addCategory(); break;
                case "2": adminController.toggleCategory(); break;
                case "3": adminController.addProduct(); break;
                case "4": adminController.editProduct(); break;
                case "5": adminController.toggleProduct(); break;
                case "6": adminController.viewAllProducts(); break;
                case "7": adminController.viewInventory(); break;
                case "8": adminController.changeStock(); break;
                case "9": adminController.viewOrders(); break;
                case "10": adminController.viewOrderDetails(); break;
                case "11": adminController.updateOrderStatus(); break;
                case "12": authController.logout(); break;
                default: io.println("Invalid option.");
            }
        });
    }
}
