package com.esun.financial.business.service.impl;

import com.esun.financial.business.service.FavoriteProductService;
import com.esun.financial.data.model.FavoriteProductRecord;
import com.esun.financial.data.repository.FavoriteProductRepository;
import com.esun.financial.presentation.dto.response.FavoriteProductItemResponse;
import com.esun.financial.presentation.dto.response.FavoriteProductsResponse;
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
                        record.productName(),
                        record.plannedDebitAccount(),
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
}
