package com.example.store.dto;

public record ProductResponse(Long id, String name, int price, int stock,
                              Long categoryId, String categoryName,
                              Long supplierId, String supplierName) {
}