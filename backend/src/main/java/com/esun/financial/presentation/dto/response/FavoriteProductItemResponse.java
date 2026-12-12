package com.esun.financial.presentation.dto.response;

import java.math.BigDecimal;

public record FavoriteProductItemResponse(
        String productName,
        String plannedDebitAccount,
        BigDecimal totalFee,
        BigDecimal totalAmount
) {
}
