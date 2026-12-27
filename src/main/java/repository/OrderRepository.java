package repository;

import java.util.List;
import java.util.Optional;
import model.Order;
import model.OrderStatus;

public interface OrderRepository {
    void save(Order order);

    Optional<Order> findById(String id);

    List<Order> findAll();

    List<Order> findByStatus(OrderStatus status);

    void updateStatus(String id, OrderStatus status);
}