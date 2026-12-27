package api;

import java.util.Map;
import com.sun.net.httpserver.HttpExchange;

@FunctionalInterface
public interface ApiHandler {
    ApiResponse handle(HttpExchange ex, Map<String, String> pathParams) throws Exception;
}