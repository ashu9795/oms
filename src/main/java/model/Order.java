package model;

import java.util.ArrayList;
import java.util.List;

import exception.OutOfStockException;

public class Order {
    private final int id;
    private static int counter = 1000;
    private final String customerName;
    private final List<OrderItem> items = new ArrayList<>();
    private OrderStatus status;

    public Order(String customerName) {
        this.customerName = customerName;
        this.id = ++counter;
        this.status = OrderStatus.CREATE;

    }

    public Order(int id, String customerName, OrderStatus status) {
        this.id = id;
        this.customerName = customerName;
        this.status = status;
    }

    public void addItem(Product product) throws OutOfStockException {

        addItem(product, 1);

    }

    public void addItem(Product product, int quantity) throws OutOfStockException {
        product.reduceStock(quantity);
        items.add(new OrderItem(product, quantity));
    }

    public double getTotal() {
        double total = 0;
        for (OrderItem item : items) {
            total += item.getTotalPrice();
        }
        return total;
    }

    public int getId() {
        return id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public void restoreItem(OrderItem item) {
        items.add(item);
    }

}
