package service;

import java.util.ArrayList;
import java.util.List;

import model.Order;

public class OrderRegistry {
    public final List<Order> orders = new ArrayList<>();

    public void save(Order o)

    {
        orders.add(o);
    }

    public List<Order> all() {
        return orders;
    }
}
