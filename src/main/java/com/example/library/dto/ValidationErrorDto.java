package com.example.library.dto;

import java.util.Map;

public record ValidationErrorDto(
        int status,
        String error,
        String path,
        Map<String, String> fields
) {}