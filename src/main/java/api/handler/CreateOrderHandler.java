package api.handler;

import java.io.InputStream;
import java.util.Map;
import java.util.Optional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.sun.net.httpserver.HttpExchange;

import api.ApiHandler;
import api.ApiResponse;
import api.Json;
import api.request.CreateOrderRequest;
import model.Order;
import model.OrderStatus;
import model.Product;
import service.OrderService;
import service.ProductCatalog;

public class CreateOrderHandler implements ApiHandler {
    private final OrderService service;
    private final ProductCatalog catalog;

    public CreateOrderHandler(OrderService service, ProductCatalog catalog) {
        this.service = service;
        this.catalog = catalog;
    }

    @Override
    public ApiResponse handle(HttpExchange ex, Map<String, String> pathParams) throws Exception {
        CreateOrderRequest req;
        try (InputStream in = ex.getRequestBody()) {
            req = Json.MAPPER.readValue(in, CreateOrderRequest.class);
        } catch (JsonProcessingException e) {
            return ApiResponse.error(400, "Invalid JSON: " + e.getOriginalMessage());
        }

        String problem = req.validate();
        if (problem != null)
            return ApiResponse.error(400, problem);

        Optional<Product> product = Optional.ofNullable(catalog.get(req.sku()));
        if (product.isEmpty())
            return ApiResponse.error(404, "Product not found: " + req.sku());

        Order order = service.placeOrder(req.customer(), product.get(), req.quantity(),
                req.paymentType(), req.paymentDetail());

        return order.getStatus() == OrderStatus.PAID
                ? ApiResponse.created(order)
                : new ApiResponse(422, order);
    }
}