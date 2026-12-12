package com.esun.financial.business.service;

import com.esun.financial.presentation.dto.response.FavoriteProductsResponse;
import com.esun.financial.presentation.dto.response.AddFavoriteProductResponse;
import com.esun.financial.presentation.dto.response.UpdateFavoriteProductResponse;

import java.math.BigDecimal;

public interface FavoriteProductService {

    FavoriteProductsResponse findByUserId(String userId);

    AddFavoriteProductResponse addFavoriteProduct(
            String userId,
            String productName,
            BigDecimal price,
            BigDecimal feeRate,
            Integer purchaseQuantity,
            String account
    );

    UpdateFavoriteProductResponse updateFavoriteProduct(
            Long sn,
            String userId,
            String productName,
            BigDecimal price,
            BigDecimal feeRate,
            Integer purchaseQuantity,
            String account
    );

    void deleteFavoriteProduct(Long sn, String userId);
}
