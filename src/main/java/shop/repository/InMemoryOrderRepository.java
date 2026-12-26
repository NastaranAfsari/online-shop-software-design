package shop.repository;

import shop.model.Order;
import shop.model.OrderStatus;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/** Keeps the data in a map in memory. Reads and writes always complete, so DataAccessException never occurs here. */
public class InMemoryOrderRepository implements OrderRepository {
    private final Map<String, Order> orders = new LinkedHashMap<>();

    @Override
    public Order save(Order order) {
        orders.put(order.getId(), order);
        return order;
    }

    @Override
    public Optional<Order> findById(String id) {
        return Optional.ofNullable(orders.get(id));
    }

    @Override
    public List<Order> findAll() {
        return new ArrayList<>(orders.values());
    }

    @Override
    public List<Order> findByUserId(String userId) {
        return orders.values().stream().filter(o -> o.getUserId().equals(userId)).collect(Collectors.toList());
    }

    @Override
    public List<Order> findByStatus(OrderStatus status) {
        return orders.values().stream().filter(o -> o.getStatus() == status).collect(Collectors.toList());
    }

    @Override
    public boolean existsByUserAndProduct(String userId, String productId, Set<OrderStatus> statuses) {
        return orders.values().stream()
                .anyMatch(o -> o.getUserId().equals(userId)
                        && statuses.contains(o.getStatus())
                        && o.containsProduct(productId));
    }
}
