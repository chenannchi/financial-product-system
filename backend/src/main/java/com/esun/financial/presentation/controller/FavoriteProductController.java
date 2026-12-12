package com.esun.financial.presentation.controller;

import com.esun.financial.business.service.FavoriteProductService;
import com.esun.financial.presentation.dto.response.FavoriteProductsResponse;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/favorite-products")
public class FavoriteProductController {

    private final FavoriteProductService favoriteProductService;

    public FavoriteProductController(FavoriteProductService favoriteProductService) {
        this.favoriteProductService = favoriteProductService;
    }

    @GetMapping
    public ResponseEntity<FavoriteProductsResponse> getFavoriteProducts(
            @RequestParam("userId")
            @NotBlank(message = "userId must not be blank")
            @Size(max = 20, message = "userId must not exceed 20 characters")
            String userId
    ) {
        return ResponseEntity.ok(favoriteProductService.findByUserId(userId));
    }
}
