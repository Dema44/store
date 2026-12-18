package com.example.store.dto;

public record CategoryResponse(Long id, String name, int productCount, long inventoryValue) {
}
