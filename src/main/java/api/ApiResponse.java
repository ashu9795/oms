package api;

import java.util.Map;

public record ApiResponse(int status, Object body) {
    public static ApiResponse ok(Object body) {
        return new ApiResponse(200, body);
    }

    public static ApiResponse created(Object body) {
        return new ApiResponse(201, body);
    }

    public static ApiResponse error(int status, String message) {
        return new ApiResponse(status, Map.of("error", message));
    }
}