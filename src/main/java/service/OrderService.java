package service;

import exception.OutOfStockException;
import exception.PaymentFailedException;
import model.Order;
import model.OrderStatus;
import model.Product;
import payment.Payment;
import payment.PaymentType;
import repository.OrderRepository;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import payment.CardPayment;
import payment.CashOnDelivery;

import payment.UpiPayment;

public class OrderService {
    private final OrderRepository repo;
    private final Notifier notifier;

    public OrderService(OrderRepository repo, Notifier notifier) {
        this.repo = repo;
        this.notifier = notifier;
    }

    public Order placeOrder(String customer, Product product, int qty,
            PaymentType type, String detail) {

        Order order = new Order(customer);

        try {
            order.addItem(product, qty);
            Payment payment = createPayment(type, order.getTotal(), detail);
            if (payment.process()) {
                payment.printReceipt();
                order.setStatus(OrderStatus.PAID);
            } else {
                order.setStatus(OrderStatus.CANCELLED);
            }
        } catch (OutOfStockException e) {
            System.out.println("Stock problem: " + e.getMessage());
            order.setStatus(OrderStatus.CANCELLED);
        } catch (PaymentFailedException e) {
            System.out.println("Payment failed: " + e.getMessage());
            order.setStatus(OrderStatus.CANCELLED);
        } finally {
            System.out.println("Order " + order.getId() + " finished. Status: " + order.getStatus() + "\n");
        }

        repo.save(order);
        notifier.send(customer + "@mail.com", "Order " + order.getId() + " is " +
                order.getStatus());
        return order;
    }

    static Payment createPayment(PaymentType type, double amount, String detail) {
        return switch (type) {
            case UPI -> new UpiPayment(amount, detail);
            case CREDIT_CARD -> new CardPayment(amount, detail);
            case CASH_ON_DELIVERY -> new CashOnDelivery(amount);
        };
    }

    static void printReports(OrderRepository repo) {
        System.out.println("===== REPORTS =====");

        double totalSales = repo.findAll().stream()
                .filter(o -> o.getStatus() == OrderStatus.PAID)
                .mapToDouble(Order::getTotal)
                .sum();
        System.out.println("Total sales: Rs." + totalSales);

        Map<OrderStatus, Long> countByStatus = repo.findAll().stream()
                .collect(Collectors.groupingBy(Order::getStatus, Collectors.counting()));
        System.out.println("Orders by status: " + countByStatus);

        Map<OrderStatus, List<Order>> byStatus = repo.findAll().stream()
                .collect(Collectors.groupingBy(Order::getStatus));
        byStatus.forEach((status, orders) -> {
            System.out.println(status + ":");
            orders.forEach(
                    o -> System.out.println("   #" + o.getId() + " " + o.getCustomerName() + " Rs." + o.getTotal()));
        });

        repo.findAll().stream()
                .filter(o -> o.getStatus() == OrderStatus.PAID)
                .collect(Collectors.groupingBy(Order::getCustomerName, Collectors.summingDouble(Order::getTotal)))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .ifPresent(e -> System.out.println("Top customer: " + e.getKey() + " Rs." + e.getValue()));
    }

}
