package com.esun.financial.presentation.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record AddFavoriteProductRequest(
        @NotBlank(message = "userId must not be blank")
        @Size(max = 20, message = "userId must not exceed 20 characters")
        String userId,

        @NotBlank(message = "productName must not be blank")
        @Size(max = 150, message = "productName must not exceed 150 characters")
        String productName,

        @NotNull(message = "price is required")
        @PositiveOrZero(message = "price must not be negative")
        @Digits(integer = 18, fraction = 0, message = "price must be a whole number with up to 18 digits")
        BigDecimal price,

        @NotNull(message = "feeRate is required")
        @PositiveOrZero(message = "feeRate must not be negative")
        @Digits(integer = 2, fraction = 6, message = "feeRate must have up to 2 integer digits and 6 decimal places")
        BigDecimal feeRate,

        @NotNull(message = "purchaseQuantity is required")
        @Positive(message = "purchaseQuantity must be greater than zero")
        Integer purchaseQuantity,

        @NotBlank(message = "account must not be blank")
        @Size(max = 50, message = "account must not exceed 50 characters")
        String account
) {
}
