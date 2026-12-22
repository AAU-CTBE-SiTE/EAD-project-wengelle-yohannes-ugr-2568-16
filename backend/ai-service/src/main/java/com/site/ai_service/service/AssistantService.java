package com.site.ai_service.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class AssistantService {

    private static final String SYSTEM_PROMPT = """
            You are the assistant inside a personal expense tracker app.
            You help the user understand their own spending, budgets and bills.
            Be short and clear. Use the user's currency amounts exactly as given.
            If you don't have the data to answer, say so honestly. Never invent numbers.
            Today's date is {today}.
            """;

    private final ChatClient chatClient;

    // Spring AI creates the ChatClient.Builder, already connected to Ollama
    public AssistantService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public String ask(String question) {
        return chatClient.prompt()
                .system(s -> s.text(SYSTEM_PROMPT).param("today", LocalDate.now().toString()))
                .user(question)
                .call()
                .content();
    }
}