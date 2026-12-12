package com.esun.financial.presentation.dto.response;

import java.math.BigDecimal;

public record UpdateFavoriteProductResponse(
        Long sn,
        String userId,
        Long productNo,
        Integer purchaseQuantity,
        String account,
        BigDecimal totalFee,
        BigDecimal totalAmount
) {
}
