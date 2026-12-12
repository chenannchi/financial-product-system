package com.esun.financial.data.model;

import java.math.BigDecimal;

public record UpdatedFavoriteProductRecord(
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
