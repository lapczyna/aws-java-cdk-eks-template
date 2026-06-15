package com.example.template.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record CreateItemRequest(

        @NotBlank(message = "Name is required")
        String name,

        String description,

        @Positive(message = "Price must be positive")
        double price
) {}
