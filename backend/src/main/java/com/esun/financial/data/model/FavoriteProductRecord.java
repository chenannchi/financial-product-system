package com.esun.financial.data.model;

import java.math.BigDecimal;

public record FavoriteProductRecord(
        String productName,
        String plannedDebitAccount,
        BigDecimal totalFee,
        BigDecimal totalAmount,
        String debitAccount,
        String email
) {
}
