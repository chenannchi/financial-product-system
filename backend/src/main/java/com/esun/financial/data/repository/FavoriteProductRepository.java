package com.esun.financial.data.repository;

import com.esun.financial.data.model.FavoriteProductRecord;
import com.esun.financial.data.model.AddedFavoriteProductRecord;
import com.esun.financial.data.model.UpdatedFavoriteProductRecord;

import java.math.BigDecimal;
import java.util.List;

public interface FavoriteProductRepository {

    List<FavoriteProductRecord> findByUserId(String userId);

    AddedFavoriteProductRecord addFavoriteProduct(
            String userId,
            String productName,
            BigDecimal price,
            BigDecimal feeRate,
            Integer purchaseQuantity,
            String account
    );

    UpdatedFavoriteProductRecord updateFavoriteProduct(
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
