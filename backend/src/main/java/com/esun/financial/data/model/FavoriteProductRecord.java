package com.esun.financial.data.model;

import java.math.BigDecimal;

public record FavoriteProductRecord(
        Long sn,
        String productName,
        BigDecimal price,
        BigDecimal feeRate,
        String plannedDebitAccount,
        Integer purchaseQuantity,
        BigDecimal totalFee,
        BigDecimal totalAmount,
        String debitAccount,
        String email
) {
}
