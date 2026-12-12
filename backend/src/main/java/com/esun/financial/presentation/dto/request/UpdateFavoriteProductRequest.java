package com.esun.financial.presentation.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UpdateFavoriteProductRequest(
        @NotNull(message = "purchaseQuantity is required")
        @Positive(message = "purchaseQuantity must be greater than zero")
        Integer purchaseQuantity,

        @NotBlank(message = "account must not be blank")
        @Size(max = 50, message = "account must not exceed 50 characters")
        String account
) {
}
