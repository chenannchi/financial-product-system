package com.esun.financial.data.model;

import java.math.BigDecimal;

public record AddedFavoriteProductRecord(
        Long sn,
        Long productNo,
        String userId,
        String productName,
        BigDecimal totalFee,
        BigDecimal totalAmount
) {
}
