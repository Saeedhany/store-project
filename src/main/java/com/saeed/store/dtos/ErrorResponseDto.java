package com.saeed.store.dtos;

public record ErrorResponseDto(
        String message,
        int status
) {
}
