package com.esun.financial.presentation.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record FavoriteProductsResponse(
        String debitAccount,
        String email,
        List<FavoriteProductItemResponse> products,
        BigDecimal totalFee,
        BigDecimal totalAmount
) {
    public FavoriteProductsResponse {
        products = List.copyOf(products);
    }
}
