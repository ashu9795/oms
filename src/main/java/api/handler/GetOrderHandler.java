package api.handler;

import java.util.Map;
import com.sun.net.httpserver.HttpExchange;

import api.ApiHandler;
import api.ApiResponse;
import repository.OrderRepository;

public class GetOrderHandler implements ApiHandler {
    private final OrderRepository repo;

    public GetOrderHandler(OrderRepository repo) {
        this.repo = repo;
    }

    @Override
    public ApiResponse handle(HttpExchange ex, Map<String, String> pathParams) {
        String id = pathParams.get("id");
        return repo.findById(id)
                .map(ApiResponse::ok)
                .orElse(ApiResponse.error(404, "Order not found: " + id));
    }
}