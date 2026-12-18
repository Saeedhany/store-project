package com.saeed.store.dtos;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateProductRequest(
        @NotBlank(message = "name is required")
        @Size(max = 255)
        String name,

        @NotNull(message = "price is required")
        @Min(value = 1, message = "price must be greater than zero")
        Integer price,

        @NotNull(message = "stock is required")
        @Min(value = 0, message = "stock must be zero or greater")
        Integer stock,

        @NotNull(message = "categoryId is required")
        Long categoryId,

        @NotNull(message = "supplierId is required")
        Long supplierId
) {
}
