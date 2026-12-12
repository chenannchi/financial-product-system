package com.esun.financial.presentation.dto.response;

import java.math.BigDecimal;

public record AddFavoriteProductResponse(
        Long sn,
        Long productNo,
        String userId,
        String productName,
        BigDecimal totalFee,
        BigDecimal totalAmount
) {
}
