package shop.service;

import shop.model.Order;
import shop.model.Payment;
import shop.model.PaymentMethod;
import shop.model.User;
import shop.repository.OrderRepository;

import java.util.List;
import java.util.Optional;

/**
 * Payment and payment verification (stories 23-25).
 * The amount always comes from the order; the gateway result is verified before the order becomes PAID.
 */
public class PaymentService {
    private final OrderRepository orderRepository;
    private final OrderLookup orderLookup;
    private final PaymentGateway gateway;
    private final List<PaymentVerificationRule> verificationRules;
    private final OrderStockHandler stockHandler;

    public PaymentService(OrderRepository orderRepository, OrderLookup orderLookup, PaymentGateway gateway,
                          List<PaymentVerificationRule> verificationRules, OrderStockHandler stockHandler) {
        this.orderRepository = orderRepository;
        this.orderLookup = orderLookup;
        this.gateway = gateway;
        this.verificationRules = List.copyOf(verificationRules);
        this.stockHandler = stockHandler;
    }

    /** Returns the acting customer's own order if it can be paid now; otherwise explains why it cannot. */
    public Order getPayableOrder(User user, String orderId) {
        Authorization.requireCustomer(user);
        Order order = orderLookup.getOrderDetails(user, orderId);
        if (!order.isPayable()) {
            throw new IllegalStateException(order.getStatus().isPaidState()
                    ? "This order has already been paid."
                    : "Only pending orders can be paid (current status: " + order.getStatus() + ").");
        }
        return order;
    }

    /**
     * Pays a PENDING order of the acting customer. Returns the finalized Payment (SUCCESS or FAILED).
     * A failed payment keeps the order PENDING so the customer can try again.
     */
    public Payment pay(User user, String orderId, PaymentMethod method) {
        Order order = getPayableOrder(user, orderId);
        if (method == null) {
            throw new IllegalArgumentException("Payment method is required.");
        }

        Payment payment = new Payment(order.getId(), order.getTotalAmount(), method);
        GatewayResponse response = gateway.charge(order.getId(), payment.getAmount(), method);
        String failure = verify(order, response);
        if (failure == null) {
            payment.markAsSuccess(response.getTransactionRef());
        } else {
            payment.markAsFailed(failure);
        }

        order.registerPayment(payment);
        if (payment.isSuccessful()) {
            stockHandler.deductForPaidOrder(order, user.getId());
        }
        orderRepository.save(order);
        return payment;
    }

    /** Runs the rules in order and returns the first rejection reason, or null if all pass. */
    private String verify(Order order, GatewayResponse response) {
        for (PaymentVerificationRule rule : verificationRules) {
            Optional<String> failure = rule.check(order, response);
            if (failure.isPresent()) {
                return failure.get();
            }
        }
        return null;
    }
}
