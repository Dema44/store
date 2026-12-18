package com.example.store.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank(message = "name is required")
        @Size(max = 60, message = "name must be at most 60 characters")
        String name) {

        public CategoryRequest {
                if (name != null) {
                        name = name.trim();
                }
        }
}