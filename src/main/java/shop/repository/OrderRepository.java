package shop.repository;

import shop.model.Order;
import shop.model.OrderStatus;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Access to orders. An order is stored together with its items and payment attempts.
 *
 * <p>Rules for every method: a search that finds nothing returns an empty result, never null.
 * If the data cannot be read or written, a {@link DataAccessException} is thrown.
 */
public interface OrderRepository {
    /**
     * Stores a new order or the changes of an existing one.
     * Used by: place order, pay order, cancel order, update order status.
     *
     * @param order the order to store (not null)
     * @return the stored order; after this call every search sees the new state
     * @throws DataAccessException if the order could not be stored
     */
    Order save(Order order);

    /**
     * Finds the order with this id. Who may see the order is decided by the service.
     * Used by: order details, pay order, cancel order, update order status.
     *
     * @param id the order id
     * @return the order, or an empty Optional if the search completed and no order has this id
     * @throws DataAccessException if the search could not be completed
     */
    Optional<Order> findById(String id);

    /**
     * Returns all orders of all users, oldest first.
     * Used by: view orders (admin).
     *
     * @return a new list; empty if there are no orders
     * @throws DataAccessException if the orders could not be read
     */
    List<Order> findAll();

    /**
     * Returns the orders of one user, oldest first.
     * Used by: my orders.
     *
     * @param userId the id of the user
     * @return a new list; empty if the search completed and the user has no orders
     * @throws DataAccessException if the search could not be completed
     */
    List<Order> findByUserId(String userId);

    /**
     * Returns the orders with this status, oldest first.
     * Used by: view orders filtered by status (admin).
     *
     * @param status the status to search for
     * @return a new list; empty if the search completed and no order has this status
     * @throws DataAccessException if the search could not be completed
     */
    List<Order> findByStatus(OrderStatus status);

    /**
     * Tells whether the user has an order that contains the product and has one of the statuses.
     * Which statuses count as "bought" is decided by the service.
     * Used by: rate product, comment on product.
     *
     * @param userId    the id of the user
     * @param productId the id of the product
     * @param statuses  the accepted order statuses (not null)
     * @return true if such an order exists, false if the search completed and there is none
     * @throws DataAccessException if the search could not be completed
     */
    boolean existsByUserAndProduct(String userId, String productId, Set<OrderStatus> statuses);
}
