package api;

import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

public class Router implements HttpHandler {

    private record Route(String method, String[] pattern, ApiHandler handler) {
    }

    private final List<Route> routes = new ArrayList<>();

    public Router add(String method, String pattern, ApiHandler handler) {
        routes.add(new Route(method, split(pattern), handler));
        return this;
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        String[] parts = split(ex.getRequestURI().getPath());
        boolean pathExists = false;

        for (Route route : routes) {
            Map<String, String> params = match(route.pattern(), parts);
            if (params == null)
                continue;
            pathExists = true;
            if (!route.method().equals(method))
                continue;
            try {
                send(ex, route.handler().handle(ex, params));
            } catch (Exception e) {
                e.printStackTrace();
                send(ex, ApiResponse.error(500, " Internal Server error: " + e.getMessage()));
            }
            return;
        }

        send(ex, pathExists
                ? ApiResponse.error(405, "Method not allowed: " + method)
                : ApiResponse.error(404, "No such endpoint: " + ex.getRequestURI().getPath()));
    }

    private static String[] split(String path) {
        return path.replaceAll("^/+|/+$", "").split("/");
    }

    private static Map<String, String> match(String[] pattern, String[] actual) {
        if (pattern.length != actual.length)
            return null;
        Map<String, String> params = new HashMap<>();
        for (int i = 0; i < pattern.length; i++) {
            String p = pattern[i];
            if (p.startsWith("{") && p.endsWith("}")) {
                params.put(p.substring(1, p.length() - 1), actual[i]);
            } else if (!p.equals(actual[i])) {
                return null;
            }
        }
        return params;
    }

    private void send(HttpExchange ex, ApiResponse response) throws IOException {
        byte[] bytes = Json.MAPPER.writeValueAsBytes(response.body());
        ex.getResponseHeaders().set("Content-Type", "application/json");
        ex.sendResponseHeaders(response.status(), bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }
}