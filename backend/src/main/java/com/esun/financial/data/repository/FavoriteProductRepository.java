package com.esun.financial.data.repository;

import com.esun.financial.data.model.FavoriteProductRecord;

import java.util.List;

public interface FavoriteProductRepository {

    List<FavoriteProductRecord> findByUserId(String userId);
}
