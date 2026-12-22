package com.site.ai_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatRequest(
        @NotBlank(message = "Please type a question")
        @Size(max = 500, message = "Question must be at most 500 characters")
        String question
) {
}