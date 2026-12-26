package shop.service;

import org.junit.jupiter.api.Test;
import shop.model.Order;
import shop.model.OrderStatus;
import shop.repository.DataAccessException;
import shop.repository.InMemoryOrderRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderServiceTest extends ServiceTestBase {
    @Test
    void placingAnOrderEmptiesTheCartButKeepsTheStock() {
        Order order = placeOrderOfSara();

        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertTrue(cartService.getCart(sara).isEmpty());
        assertEquals(5, mouse.getStock());
        assertEquals(List.of(order), orderService.getUserOrders(sara));
    }

    @Test
    void anEmptyCartCannotBeOrdered() {
        assertThrows(IllegalStateException.class, () -> orderService.placeOrder(sara, "Home"));
    }

    @Test
    void aCustomerSeesOnlyOwnOrders() {
        Order order = placeOrderOfSara();

        assertSame(order, orderService.getOrderDetails(sara, order.getId()));
        assertSame(order, orderService.getOrderDetails(admin, order.getId()));
        assertThrows(SecurityException.class, () -> orderService.getOrderDetails(ali, order.getId()));
        assertThrows(SecurityException.class, () -> orderService.cancelOrder(ali, order.getId()));
    }

    @Test
    void adminIsNotOfferedThePaidStatus() {
        Order order = placeOrderOfSara();

        assertEquals(List.of(OrderStatus.CANCELED), orderService.getAllowedStatusChanges(admin, order.getId()));
        assertThrows(IllegalStateException.class,
                () -> orderService.updateOrderStatus(admin, order.getId(), OrderStatus.PAID));
    }

    /** The service must not say "no order was found" when the search itself has failed. */
    @Test
    void missingOrderAndAccessErrorAreDifferent() {
        OrderService failing = new OrderService(new InMemoryOrderRepository() {
            @Override
            public Optional<Order> findById(String id) {
                throw new DataAccessException("The orders could not be read.", null);
            }
        }, cartService, inventoryService);

        assertThrows(IllegalArgumentException.class, () -> orderService.getOrderDetails(sara, "unknown"));
        assertThrows(DataAccessException.class, () -> failing.getOrderDetails(sara, "unknown"));
    }
}
