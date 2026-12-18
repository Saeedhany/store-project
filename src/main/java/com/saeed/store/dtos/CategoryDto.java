package com.saeed.store.dtos;

import java.math.BigDecimal;

public record CategoryDto(
        Long id,
        String name,
        long productCount
       // BigDecimal inventoryValue
) {
}
