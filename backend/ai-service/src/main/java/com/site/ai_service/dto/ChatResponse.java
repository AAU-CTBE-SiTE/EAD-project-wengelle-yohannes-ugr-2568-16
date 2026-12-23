package com.site.ai_service.dto;

import java.util.List;

public record ChatResponse(String answer, List<String> toolsUsed, List<ResultTable> tables) {
}