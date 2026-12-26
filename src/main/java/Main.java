import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Collectors;

import exception.OutOfStockException;
import exception.PaymentFailedException;
import model.Order;
import model.OrderStatus;
import model.Product;
import payment.CardPayment;
import payment.CashOnDelivery;
import payment.Payment;
import payment.PaymentType;
import payment.UpiPayment;
import repository.OrderRepository;
import service.EmailNotifier;
import service.Notifier;
import service.OrderRegistry;
import repository.InMemoryOrderRepository;

public class Main {
    public static void main(String[] args) {

        Product laptop = new Product("p1", "HP", 200, 1);
        Product mouse = new Product("p2", "Logit3ech", 20, 1);
        OrderRegistry registry = new OrderRegistry();
        // OrderRepository repo = new InMemoryOrderRepository();

        Order order = new Order("Ashutosh");
        registry.save(order);

        try {
            order.addItem(laptop);
        } catch (OutOfStockException e) {
            System.out.println("Stock Problem : " + e.getMessage());
            order.setStatus(OrderStatus.CANCELLED);
        }
        try {
            order.addItem(mouse, 2);
        } catch (OutOfStockException e) {
            System.out.println("Stock Problem : " + e.getMessage());
            order.setStatus(OrderStatus.CANCELLED);
        } finally {
            System.out.println("Order attempt finished. Status: " + order.getStatus());
        }

        System.out.println("Order ID: " + order.getId() + " is total amount: " +
                order.getTotal());
        Scanner scanner = new Scanner(System.in);

        System.out.println("\nSelect Payment Method:");
        System.out.println("1. UPI");
        System.out.println("2. Credit Card");
        System.out.println("3. Cash on Delivery");

        System.out.print("Enter your choice: ");
        int choice = scanner.nextInt();
        PaymentType paymentType = switch (choice) {
            case 1 -> PaymentType.UPI;
            case 2 -> PaymentType.CREDIT_CARD;
            case 3 -> PaymentType.CASH_ON_DELIVERY;
            default -> throw new IllegalArgumentException("Invalid choice: " + choice);
        };

        Payment payment = switch (paymentType) {
            case UPI -> new UpiPayment(order.getTotal(), "ashu@upi");
            case CREDIT_CARD -> new CardPayment(order.getTotal(), "122937989494579");
            case CASH_ON_DELIVERY -> new CashOnDelivery(order.getTotal());
        };

        try {
            if (payment.process()) {
                payment.printReceipt();
                order.setStatus(OrderStatus.PAID);
            } else {
                order.setStatus(OrderStatus.CANCELLED);
            }
        } catch (PaymentFailedException e) {
            System.out.println("Payment failed: " + e.getMessage());
            order.setStatus(OrderStatus.CANCELLED);
        } finally {
            System.out.println("Payment attempt finished. Status: " + order.getStatus());
        }

        Notifier notifier = new EmailNotifier();
        notifier.send("ashu@mail.com", "Order " + order.getId() + " is " +
                order.getStatus());

        double totalSales = registry.all().stream()
                .filter(o -> o.getStatus() == OrderStatus.PAID)
                .mapToDouble(Order::getTotal)
                .sum();

        Map<OrderStatus, List<Order>> byStatus = registry.all().stream()
                .collect(Collectors.groupingBy(Order::getStatus));

        Map<OrderStatus, Long> countingByStatus = registry.all().stream()
                .collect(Collectors.groupingBy(o -> o.getStatus(), Collectors.counting()));

        registry.all().stream()
                .collect(Collectors.groupingBy(Order::getCustomerName, Collectors.summingDouble(Order::getTotal)))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .ifPresent(e -> System.out.println("Top customer: " + e.getKey() + " Rs." + e.getValue()));

    }

}
