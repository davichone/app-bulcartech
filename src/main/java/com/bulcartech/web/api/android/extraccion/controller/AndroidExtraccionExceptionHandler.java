package com.bulcartech.web.api.android.extraccion.controller;

import com.bulcartech.web.api.android.auth.dto.ApiErrorResponse;
import com.bulcartech.web.services.inventario.InventoryBusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackageClasses = AndroidExtraccionController.class)
public class AndroidExtraccionExceptionHandler {
    @ExceptionHandler(InventoryBusinessException.class)
    public ResponseEntity<ApiErrorResponse> handleBusinessError(InventoryBusinessException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiErrorResponse("BUSINESS_RULE_VIOLATION", exception.getMessage()));
    }
}
