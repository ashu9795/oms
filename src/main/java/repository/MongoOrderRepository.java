package repository;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Updates.set;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.bson.Document;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.ReplaceOptions;

import model.Order;
import model.OrderItem;
import model.OrderStatus;
import model.Product;

public class MongoOrderRepository implements OrderRepository {

    private final MongoCollection<Document> orders = MongoConnection.database().getCollection("orders");

    @Override
    public void save(Order order) {
        List<Document> items = new ArrayList<>();
        for (OrderItem item : order.getItems()) {
            items.add(new Document("sku", item.getProduct().getSku())
                    .append("name", item.getProduct().getName())
                    .append("price", item.getProduct().getPrice())
                    .append("quantity", item.getQuantity()));
        }

        Document doc = new Document("_id", order.getId())
                .append("customer", order.getCustomerName())
                .append("status", order.getStatus().name())
                .append("total", order.getTotal())
                .append("time", new Date())
                .append("items", items);

        orders.replaceOne(eq("_id", order.getId()), doc, new ReplaceOptions().upsert(true));
    }

    @Override
    public Optional<Order> findById(String id) {
        Document doc = orders.find(eq("_id", id)).first();
        return Optional.ofNullable(doc).map(this::toOrder);
    }

    @Override
    public List<Order> findAll() {
        List<Order> result = new ArrayList<>();
        for (Document doc : orders.find()) {
            result.add(toOrder(doc));
        }
        return result;
    }

    @Override
    public List<Order> findByStatus(OrderStatus status) {
        List<Order> result = new ArrayList<>();
        for (Document doc : orders.find(eq("status", status.name()))) {
            result.add(toOrder(doc));
        }
        return result;
    }

    @Override
    public void updateStatus(String id, OrderStatus status) {
        orders.updateOne(eq("_id", id), set("status", status.name()));
    }

    private Order toOrder(Document doc) {
        Order order = new Order(
                doc.getString("_id"),
                doc.getString("customer"),
                OrderStatus.valueOf(doc.getString("status")));

        List<Document> items = doc.getList("items", Document.class);
        for (Document i : items) {
            Product p = new Product(i.getString("sku"), i.getString("name"), i.getDouble("price"), 0);
            order.restoreItem(new OrderItem(p, i.getInteger("quantity")));
        }
        return order;
    }
}