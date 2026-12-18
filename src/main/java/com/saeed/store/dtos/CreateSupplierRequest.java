package com.saeed.store.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateSupplierRequest(
        @NotBlank(message = "name is required")
        @Size(max = 255)
        String name,

        @Size(max = 20)
        String phone,

        @NotBlank(message = "city is required")
        @Size(max = 60)
        String city
) {
}
