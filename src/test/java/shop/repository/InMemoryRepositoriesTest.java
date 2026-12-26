package shop.repository;

import org.junit.jupiter.api.Test;
import shop.model.Address;
import shop.model.Category;
import shop.model.Order;
import shop.model.OrderStatus;
import shop.model.Product;
import shop.model.ProductFilter;
import shop.model.ProductSortOption;
import shop.model.Role;
import shop.model.User;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks that the in-memory repositories follow the contracts written in the interfaces. */
class InMemoryRepositoriesTest {
    private final Category category = new Category("Electronics", "");

    @Test
    void searchWithoutMatchGivesAnEmptyResult() {
        assertTrue(new InMemoryProductRepository().findById("unknown").isEmpty());
        assertTrue(new InMemoryUserRepository().findByEmail("nobody@shop.com").isEmpty());
        assertTrue(new InMemoryCategoryRepository().findByName("Unknown").isEmpty());
        assertTrue(new InMemoryOrderRepository().findByUserId("unknown").isEmpty());
        assertTrue(new InMemoryPasswordResetTokenRepository().findByUserId("unknown").isEmpty());
    }

    @Test
    void savedUserIsFoundByEmailAndPhone() {
        InMemoryUserRepository users = new InMemoryUserRepository();
        User user = users.save(new User("Sara", "sara@shop.com", "09121234567", "hash", Role.CUSTOMER));

        assertSame(user, users.findByEmail("SARA@shop.com").orElseThrow());
        assertSame(user, users.findByIdentifier("09121234567").orElseThrow());
        assertTrue(users.existsByRole(Role.CUSTOMER));
        assertFalse(users.existsByRole(Role.ADMIN));
    }

    @Test
    void customerSearchesReturnOnlyActiveProducts() {
        InMemoryProductRepository products = new InMemoryProductRepository();
        Product mouse = products.save(product("Mouse", "25", 5));
        Product laptop = products.save(product("Laptop", "900", 2));
        Product hidden = product("Old laptop", "100", 1);
        hidden.setActive(false);
        products.save(hidden);

        assertEquals(List.of(mouse, laptop), products.findActive());
        assertEquals(List.of(laptop), products.findActiveByKeyword("LAPTOP"));
        assertEquals(List.of(laptop, mouse),
                products.findActiveByFilter(ProductFilter.none(), ProductSortOption.MOST_EXPENSIVE));
        assertEquals(List.of(hidden, laptop, mouse), products.findAllOrderedByStock());
    }

    @Test
    void purchaseSearchUsesTheGivenStatuses() {
        InMemoryOrderRepository orders = new InMemoryOrderRepository();
        Product mouse = product("Mouse", "25", 5);
        Order order = new Order("user-1", new Address("Home", "Sara", "09121234567",
                "Iran", "Tehran", "Valiasr", "1234567890", true));
        order.addItem(mouse, 1);
        orders.save(order);

        assertFalse(orders.existsByUserAndProduct("user-1", mouse.getId(), OrderStatus.getPaidStates()));
        assertEquals(List.of(order), orders.findByStatus(OrderStatus.PENDING));
    }

    private Product product(String title, String price, int stock) {
        return new Product(title, "", new BigDecimal(price), stock, "Brand", category);
    }
}
