package service;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import model.Order;

public class OrderRegistry {
    private final List<Order> orders = new CopyOnWriteArrayList<>();

    public void save(Order o)

    {
        orders.add(o);
    }

    public List<Order> all() {
        return orders;
    }
}
