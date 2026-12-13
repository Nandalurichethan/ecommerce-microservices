package com.ecommerce.product.dto;

import java.util.Map;

public record APIErrorResponse(
        String error,
        String message,
        int status,
        Map<String, String> details
) {
}
