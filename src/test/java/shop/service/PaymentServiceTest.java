package shop.service;

import org.junit.jupiter.api.Test;
import shop.model.Order;
import shop.model.OrderStatus;
import shop.model.PaymentMethod;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaymentServiceTest extends ServiceTestBase {
    @Test
    void successfulPaymentMarksTheOrderAsPaidAndReducesTheStock() {
        Order order = placeOrderOfSara();

        assertTrue(paymentService.pay(sara, order.getId(), PaymentMethod.CREDIT_CARD).isSuccessful());

        assertEquals(OrderStatus.PAID, order.getStatus());
        assertEquals(3, mouse.getStock());
        assertTrue(orderService.hasUserPurchased(sara.getId(), mouse.getId()));
    }

    @Test
    void declinedPaymentKeepsTheOrderPending() {
        Order order = placeOrderOfSara();
        gateway.setApproveNext(false);

        assertFalse(paymentService.pay(sara, order.getId(), PaymentMethod.CREDIT_CARD).isSuccessful());

        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertEquals(5, mouse.getStock());
    }

    @Test
    void anOrderCanBePaidOnlyOnceAndOnlyByItsOwner() {
        Order order = placeOrderOfSara();
        assertThrows(SecurityException.class, () -> paymentService.getPayableOrder(ali, order.getId()));

        paymentService.pay(sara, order.getId(), PaymentMethod.CREDIT_CARD);
        assertThrows(IllegalStateException.class,
                () -> paymentService.pay(sara, order.getId(), PaymentMethod.CREDIT_CARD));
    }

    @Test
    void cancelingAPaidOrderReturnsTheStock() {
        Order order = placeOrderOfSara();
        paymentService.pay(sara, order.getId(), PaymentMethod.CREDIT_CARD);

        orderService.updateOrderStatus(admin, order.getId(), OrderStatus.CANCELED);

        assertEquals(5, mouse.getStock());
        assertFalse(orderService.hasUserPurchased(sara.getId(), mouse.getId()));
    }
}
