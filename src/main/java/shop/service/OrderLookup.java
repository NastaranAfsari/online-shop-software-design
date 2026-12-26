package shop.service;

import shop.model.Order;
import shop.model.User;

/**
 * Narrow read-only view of orders for services that only need to find one order (ISP).
 * Implemented by OrderService, so the access rule exists in one place.
 */
public interface OrderLookup {
    /** Returns the order if the actor may see it: a customer only sees own orders, an admin sees any order. */
    Order getOrderDetails(User actor, String orderId);
}
