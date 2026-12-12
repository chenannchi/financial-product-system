package com.esun.financial.business.service;

import com.esun.financial.presentation.dto.response.FavoriteProductsResponse;

public interface FavoriteProductService {

    FavoriteProductsResponse findByUserId(String userId);
}
