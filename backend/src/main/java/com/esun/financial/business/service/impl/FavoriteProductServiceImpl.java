package com.esun.financial.business.service.impl;

import com.esun.financial.business.service.FavoriteProductService;
import com.esun.financial.data.model.AddedFavoriteProductRecord;
import com.esun.financial.data.model.FavoriteProductRecord;
import com.esun.financial.data.model.UpdatedFavoriteProductRecord;
import com.esun.financial.data.repository.FavoriteProductRepository;
import com.esun.financial.presentation.dto.response.AddFavoriteProductResponse;
import com.esun.financial.presentation.dto.response.FavoriteProductItemResponse;
import com.esun.financial.presentation.dto.response.FavoriteProductsResponse;
import com.esun.financial.presentation.dto.response.UpdateFavoriteProductResponse;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class FavoriteProductServiceImpl implements FavoriteProductService {

    private final FavoriteProductRepository favoriteProductRepository;

    public FavoriteProductServiceImpl(FavoriteProductRepository favoriteProductRepository) {
        this.favoriteProductRepository = favoriteProductRepository;
    }

    @Override
    public FavoriteProductsResponse findByUserId(String userId) {
        List<FavoriteProductRecord> records = favoriteProductRepository.findByUserId(userId);

        List<FavoriteProductItemResponse> products = records.stream()
                .map(record -> new FavoriteProductItemResponse(
                        record.sn(),
                        record.productName(),
                        record.price(),
                        record.feeRate(),
                        record.plannedDebitAccount(),
                        record.purchaseQuantity(),
                        record.totalFee(),
                        record.totalAmount()
                ))
                .toList();

        BigDecimal totalFee = records.stream()
                .map(FavoriteProductRecord::totalFee)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalAmount = records.stream()
                .map(FavoriteProductRecord::totalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        String debitAccount = records.isEmpty() ? null : records.get(0).debitAccount();
        String email = records.isEmpty() ? null : records.get(0).email();

        return new FavoriteProductsResponse(
                debitAccount,
                email,
                products,
                totalFee,
                totalAmount
        );
    }

    @Override
    public AddFavoriteProductResponse addFavoriteProduct(
            String userId,
            String productName,
            BigDecimal price,
            BigDecimal feeRate,
            Integer purchaseQuantity,
            String account
    ) {
        AddedFavoriteProductRecord addedRecord = favoriteProductRepository.addFavoriteProduct(
                userId,
                productName,
                price,
                feeRate,
                purchaseQuantity,
                account
        );

        return new AddFavoriteProductResponse(
                addedRecord.sn(),
                addedRecord.productNo(),
                addedRecord.userId(),
                addedRecord.productName(),
                addedRecord.totalFee(),
                addedRecord.totalAmount()
        );
    }

    @Override
    public UpdateFavoriteProductResponse updateFavoriteProduct(
            Long sn,
            String userId,
            String productName,
            BigDecimal price,
            BigDecimal feeRate,
            Integer purchaseQuantity,
            String account
    ) {
        UpdatedFavoriteProductRecord record = favoriteProductRepository.updateFavoriteProduct(
                sn, userId, productName, price, feeRate, purchaseQuantity, account);
        return new UpdateFavoriteProductResponse(
                record.sn(),
                record.userId(),
                record.productNo(),
                record.productName(),
                record.price(),
                record.feeRate(),
                record.purchaseQuantity(),
                record.account(),
                record.totalFee(),
                record.totalAmount()
        );
    }

    @Override
    public void deleteFavoriteProduct(Long sn, String userId) {
        favoriteProductRepository.deleteFavoriteProduct(sn, userId);
    }
}
