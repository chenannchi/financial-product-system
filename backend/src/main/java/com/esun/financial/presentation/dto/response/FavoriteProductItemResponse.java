package com.esun.financial.presentation.dto.response;

import java.math.BigDecimal;

public record FavoriteProductItemResponse(
        Long sn,
        String productName,
        BigDecimal price,
        BigDecimal feeRate,
        String plannedDebitAccount,
        Integer purchaseQuantity,
        BigDecimal totalFee,
        BigDecimal totalAmount
) {
}
