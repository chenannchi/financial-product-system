package com.esun.financial.presentation.dto.response;

import java.math.BigDecimal;

public record UpdateFavoriteProductResponse(
        Long sn,
        String userId,
        Long productNo,
        String productName,
        BigDecimal price,
        BigDecimal feeRate,
        Integer purchaseQuantity,
        String account,
        BigDecimal totalFee,
        BigDecimal totalAmount
) {
}
