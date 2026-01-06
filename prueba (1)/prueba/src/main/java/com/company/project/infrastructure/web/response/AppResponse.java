package com.company.project.infrastructure.web.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Generic response wrapper for API responses
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppResponse<T> {

    private String status;
    private String message;
    private T data;

    public static <T> AppResponse<T> success(String message, T data) {
        return new AppResponse<>("success", message, data);
    }

    public static <T> AppResponse<T> error(String message) {
        return new AppResponse<>("error", message, null);
    }
}
