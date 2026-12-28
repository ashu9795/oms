package api.handler;

import java.util.Map;
import com.sun.net.httpserver.HttpExchange;

import api.ApiHandler;
import api.ApiResponse;
import service.ProductCatalog;

public class ListProductsHandler implements ApiHandler {
    private final ProductCatalog catalog;

    public ListProductsHandler(ProductCatalog catalog) {
        this.catalog = catalog;
    }

    @Override
    public ApiResponse handle(HttpExchange ex, Map<String, String> pathParams) {
        return ApiResponse.ok(catalog.all());
    }
}