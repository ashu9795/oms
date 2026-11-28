import model.Order;
import model.OrderStatus;
import model.Product;
import payment.Payment;
import payment.UpiPayment;
import service.EmailNotifier;
import service.Notifier;

public class Main {
    public static void main(String[] args) {

        Product laptop = new Product("p1", "HP", 200, 1);
        Product mouse = new Product("p2", "Logitech", 20, 1);

        Order order = new Order("Ashutosh");

        order.addItem(laptop);
        order.addItem(mouse, 2);

        System.out.println("Order ID: " + order.getId() + " is total amount: " + order.getTotal());
        Payment payment = new UpiPayment(order.getTotal(), "ashu@upi");
        if (payment.process()) {
            payment.printReceipt();
            order.setStatus(OrderStatus.PAID);
        }

        Notifier notifier = new EmailNotifier();
        notifier.send("ashu@mail.com", "Order " + order.getId() + " is " + order.getStatus());
    }

}
