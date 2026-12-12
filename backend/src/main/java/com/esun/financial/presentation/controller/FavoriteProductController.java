package com.esun.financial.presentation.controller;

import com.esun.financial.business.service.FavoriteProductService;
import com.esun.financial.presentation.dto.request.AddFavoriteProductRequest;
import com.esun.financial.presentation.dto.request.UpdateFavoriteProductRequest;
import com.esun.financial.presentation.dto.response.AddFavoriteProductResponse;
import com.esun.financial.presentation.dto.response.FavoriteProductsResponse;
import com.esun.financial.presentation.dto.response.UpdateFavoriteProductResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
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

    @PostMapping
    public ResponseEntity<AddFavoriteProductResponse> addFavoriteProduct(
            @Valid @RequestBody AddFavoriteProductRequest request
    ) {
        AddFavoriteProductResponse response = favoriteProductService.addFavoriteProduct(
                request.userId(),
                request.productName(),
                request.price(),
                request.feeRate(),
                request.purchaseQuantity(),
                request.account()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{sn}")
    public ResponseEntity<UpdateFavoriteProductResponse> updateFavoriteProduct(
            @PathVariable @jakarta.validation.constraints.Positive(message = "sn must be greater than zero") Long sn,
            @RequestParam("userId")
            @NotBlank(message = "userId must not be blank")
            @Size(max = 20, message = "userId must not exceed 20 characters") String userId,
            @Valid @RequestBody UpdateFavoriteProductRequest request
    ) {
        return ResponseEntity.ok(favoriteProductService.updateFavoriteProduct(
                sn,
                userId,
                request.productName(),
                request.price(),
                request.feeRate(),
                request.purchaseQuantity(),
                request.account()
        ));
    }

    @DeleteMapping("/{sn}")
    public ResponseEntity<Void> deleteFavoriteProduct(
            @PathVariable @jakarta.validation.constraints.Positive(message = "sn must be greater than zero") Long sn,
            @RequestParam("userId")
            @NotBlank(message = "userId must not be blank")
            @Size(max = 20, message = "userId must not exceed 20 characters") String userId
    ) {
        favoriteProductService.deleteFavoriteProduct(sn, userId);
        return ResponseEntity.noContent().build();
    }
}
