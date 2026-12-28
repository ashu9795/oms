package api.handler;

import java.util.Map;
import com.sun.net.httpserver.HttpExchange;

import api.ApiHandler;
import api.ApiResponse;
import repository.OrderRepository;

public class ListOrdersHandler implements ApiHandler {
    private final OrderRepository repo;

    public ListOrdersHandler(OrderRepository repo) {
        this.repo = repo;
    }

    @Override
    public ApiResponse handle(HttpExchange ex, Map<String, String> pathParams) {
        return ApiResponse.ok(repo.findAll());
    }
}