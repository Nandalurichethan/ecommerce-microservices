package com.ecommerce.product.dto;

import com.ecommerce.cart.exception.CartItemNotFoundException;
import com.ecommerce.cart.exception.InvalidCartQuantityException;
import com.ecommerce.order.exception.EmptyCartException;
import com.ecommerce.order.exception.InvalidOrderStateException;
import com.ecommerce.order.exception.OrderNotFoundException;
import com.ecommerce.product.exception.InvalidProductException;
import com.ecommerce.product.exception.ProductAlreadyExistsException;
import com.ecommerce.product.exception.ProductNotFoundException;
import com.ecommerce.user.exception.UserAlreadyExistsException;
import com.ecommerce.user.exception.UserNotFoundException;
import jakarta.validation.ConstraintViolationException;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<APIErrorResponse> handleValidationException(
            MethodArgumentNotValidException exception
    ) {
        Map<String, String> details = exception.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        error -> error.getField(),
                        error -> error.getDefaultMessage() == null
                                ? "Invalid value"
                                : error.getDefaultMessage(),
                        (firstMessage, ignored) -> firstMessage
                ));

        return errorResponse(
                HttpStatus.BAD_REQUEST,
                "Validation failed",
                "One or more request fields are invalid",
                details
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<APIErrorResponse> handleConstraintViolation(
            ConstraintViolationException exception
    ) {
        Map<String, String> details = exception.getConstraintViolations().stream()
                .collect(Collectors.toMap(
                        violation -> violation.getPropertyPath().toString(),
                        violation -> violation.getMessage(),
                        (firstMessage, ignored) -> firstMessage
                ));
        return errorResponse(
                HttpStatus.BAD_REQUEST,
                "Validation failed",
                "One or more request values are invalid",
                details
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<APIErrorResponse> handleUnreadableMessage(
            HttpMessageNotReadableException exception
    ) {
        return errorResponse(
                HttpStatus.BAD_REQUEST,
                "Malformed request",
                "The request body is missing or contains invalid JSON or values",
                Map.of()
        );
    }

    @ExceptionHandler(ProductAlreadyExistsException.class)
    public ResponseEntity<APIErrorResponse> handleProductAlreadyExists(
            ProductAlreadyExistsException exception
    ) {
        return errorResponse(
                HttpStatus.CONFLICT,
                "Product already exists",
                exception.getMessage(),
                Map.of()
        );
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<APIErrorResponse> handleProductNotFound(
            ProductNotFoundException exception
    ) {
        return errorResponse(
                HttpStatus.NOT_FOUND,
                "Product not found",
                exception.getMessage(),
                Map.of()
        );
    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<APIErrorResponse> handleUserAlreadyExists(
            UserAlreadyExistsException exception
    ) {
        return errorResponse(
                HttpStatus.CONFLICT,
                "User already exists",
                exception.getMessage(),
                Map.of()
        );
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<APIErrorResponse> handleUserNotFound(
            UserNotFoundException exception
    ) {
        return errorResponse(
                HttpStatus.NOT_FOUND,
                "User not found",
                exception.getMessage(),
                Map.of()
        );
    }

    @ExceptionHandler(CartItemNotFoundException.class)
    public ResponseEntity<APIErrorResponse> handleCartItemNotFound(
            CartItemNotFoundException exception
    ) {
        return errorResponse(
                HttpStatus.NOT_FOUND,
                "Cart item not found",
                exception.getMessage(),
                Map.of()
        );
    }

    @ExceptionHandler(InvalidCartQuantityException.class)
    public ResponseEntity<APIErrorResponse> handleInvalidCartQuantity(
            InvalidCartQuantityException exception
    ) {
        return errorResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid cart quantity",
                exception.getMessage(),
                Map.of()
        );
    }

    @ExceptionHandler(EmptyCartException.class)
    public ResponseEntity<APIErrorResponse> handleEmptyCart(EmptyCartException exception) {
        return errorResponse(
                HttpStatus.CONFLICT,
                "Cart is empty",
                exception.getMessage(),
                Map.of()
        );
    }

    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<APIErrorResponse> handleOrderNotFound(
            OrderNotFoundException exception
    ) {
        return errorResponse(
                HttpStatus.NOT_FOUND,
                "Order not found",
                exception.getMessage(),
                Map.of()
        );
    }

    @ExceptionHandler(InvalidOrderStateException.class)
    public ResponseEntity<APIErrorResponse> handleInvalidOrderState(
            InvalidOrderStateException exception
    ) {
        return errorResponse(
                HttpStatus.CONFLICT,
                "Order cannot be cancelled",
                exception.getMessage(),
                Map.of()
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<APIErrorResponse> handleDataIntegrityViolation(
            DataIntegrityViolationException exception
    ) {
        return errorResponse(
                HttpStatus.CONFLICT,
                "Data conflict",
                "The request conflicts with an existing or required database value",
                Map.of()
        );
    }

    @ExceptionHandler(InvalidProductException.class)
    public ResponseEntity<APIErrorResponse> handleInvalidProduct(
            InvalidProductException exception
    ) {
        return errorResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid product",
                exception.getMessage(),
                Map.of()
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<APIErrorResponse> handleUnexpectedException(Exception exception) {
        logger.error("Unexpected error while handling request", exception);
        return errorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal server error",
                "An unexpected error occurred",
                Map.of()
        );
    }

    private ResponseEntity<APIErrorResponse> errorResponse(
            HttpStatus status,
            String error,
            String message,
            Map<String, String> details
    ) {
        APIErrorResponse response = new APIErrorResponse(
                error,
                message,
                status.value(),
                details
        );
        return ResponseEntity.status(status).body(response);
    }
}
