package com.example.store.dto;

import jakarta.validation.constraints.*;

public record ProductRequest(
        @NotBlank(message = "name is required")
        @Size(max = 255, message = "name must be at most 255 characters")
        String name,

        @Positive(message = "price must be greater than 0")
        int price,

        @NotNull(message = "stock is required")
        @Min(value = 0, message = "stock must be 0 or more")
        Integer stock,

        @NotNull(message = "categoryId is required")
        Long categoryId,

        @NotNull(message = "supplierId is required")
        Long supplierId) {

        public ProductRequest {
                if (name != null) {
                        name = name.trim();
                }
        }
}