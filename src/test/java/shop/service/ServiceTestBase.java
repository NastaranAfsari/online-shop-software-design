package shop.service;

import org.junit.jupiter.api.BeforeEach;
import shop.model.Address;
import shop.model.Order;
import shop.model.Product;
import shop.model.User;
import shop.repository.InMemoryCategoryRepository;
import shop.repository.InMemoryOrderRepository;
import shop.repository.InMemoryProductRepository;
import shop.repository.InMemoryUserRepository;

import java.math.BigDecimal;
import java.util.List;

/** Connects the services to in-memory repositories, like Main does, and creates sample data for each test. */
abstract class ServiceTestBase {
    protected final InMemoryUserRepository users = new InMemoryUserRepository();
    protected final InMemoryProductRepository products = new InMemoryProductRepository();
    protected final InMemoryOrderRepository orders = new InMemoryOrderRepository();
    protected final InMemoryCategoryRepository categories = new InMemoryCategoryRepository();
    protected final SimulatedPaymentGateway gateway = new SimulatedPaymentGateway();

    protected final AuthService authService =
            new AuthService(users, new Pbkdf2PasswordHasher(), new UserSession());
    protected final ProductService productService = new ProductService(products, categories);
    protected final InventoryService inventoryService = new InventoryService(products, productService);
    protected final CartService cartService = new CartService(productService, users);
    protected final OrderService orderService = new OrderService(orders, cartService, inventoryService);
    protected final PaymentService paymentService = new PaymentService(orders, orderService, gateway,
            List.of(new GatewayApprovalRule(), new PaidAmountRule(), new TransactionReferenceRule(),
                    new StockAvailabilityRule(productService)), inventoryService);

    protected User admin;
    protected User sara;
    protected User ali;
    protected Product mouse;

    @BeforeEach
    void createSampleData() {
        admin = authService.registerFirstAdmin("Admin", "admin@shop.com", null, "admin123");
        sara = authService.register("Sara", "sara@shop.com", null, "123456");
        ali = authService.register("Ali", "ali@shop.com", null, "123456");
        String categoryId = productService.createCategory(admin, "Electronics", "").getId();
        mouse = productService.createProduct(admin, "Mouse", "Silent", new BigDecimal("25"), 5, "Logitech", categoryId);
        sara.addAddress(new Address("Home", "Sara", "09121234567",
                "Iran", "Tehran", "Valiasr", "1234567890", true));
        users.save(sara);
    }

    /** Sara orders two units of the mouse; the order is not paid yet. */
    protected Order placeOrderOfSara() {
        cartService.addToCart(sara, mouse.getId(), 2);
        return orderService.placeOrder(sara, "Home");
    }
}
