package api;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

import com.sun.net.httpserver.HttpServer;

import api.handler.CreateOrderHandler;
import api.handler.GetOrderHandler;
import api.handler.ListOrdersHandler;
import api.handler.ListProductsHandler;
import model.Product;
import repository.MongoOrderRepository;
import repository.OrderRepository;
import service.EmailNotifier;
import service.Notifier;
import service.OrderService;
import service.ProductCatalog;

public class Bootstrap {

    public static void start(int port) throws IOException {

        OrderRepository repo = new MongoOrderRepository();
        Notifier notifier = new EmailNotifier();
        OrderService service = new OrderService(repo, notifier);

        ProductCatalog catalog = new ProductCatalog();
        catalog.add(new Product("p1", "Desktop", 200, 3));
        catalog.add(new Product("p2", "PS7", 20, 3));

        // 2. ALL endpoints, in one place
        Router router = new Router()
                .add("GET", "/products", new ListProductsHandler(catalog))
                .add("POST", "/orders", new CreateOrderHandler(service, catalog))
                .add("GET", "/orders", new ListOrdersHandler(repo))
                .add("GET", "/orders/{id}", new GetOrderHandler(repo));

        // 3. Start the server
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", router);
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();

        System.out.println("Server running on http://localhost:" + port);
    }
}