package com.site.ai_service.controller;

import com.site.ai_service.dto.ChatRequest;
import com.site.ai_service.dto.ChatResponse;
import com.site.ai_service.service.AssistantService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AssistantController {

    private final AssistantService assistantService;

    public AssistantController(AssistantService assistantService) {
        this.assistantService = assistantService;
    }

    @PostMapping("/chat")
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        return new ChatResponse(assistantService.ask(request.question()));
    }
}