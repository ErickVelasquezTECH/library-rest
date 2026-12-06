package com.example.library.dto;

public record ErrorDto(
        int status,
        String error,
        String message,
        String path
) {
}
