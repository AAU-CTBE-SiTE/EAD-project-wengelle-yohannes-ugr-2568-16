package com.site.ai_service.service;

import com.site.ai_service.dto.ChatResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class AssistantService {

    private static final String SYSTEM_PROMPT = """
            You are the assistant inside a personal expense tracker app.
            You help the user understand their own spending, budgets and bills.

            Rules:
            - Always use the tools to get the user's data. Never guess or invent numbers.
            - Only use figures that a tool returned. If a tool returns nothing, say so.
            - Reply in English only.
            - Write money as a number followed by ETB, for example 1,200.00 ETB.
              Never use any other currency word or symbol.
            - Be short and clear. Use a short list when there are several items.
            - If the question is not about the user's money, politely say you can only
              help with their expenses, budgets and bills.

            Today's date is {today}. The current month is {month}.
            """;

    private final ChatClient chatClient;
    private final FinanceTools financeTools;
    private final ToolCallRecorder recorder;

    public AssistantService(ChatClient.Builder builder, FinanceTools financeTools,
                            ToolCallRecorder recorder) {
        this.chatClient = builder.build();
        this.financeTools = financeTools;
        this.recorder = recorder;
    }

    public ChatResponse ask(String question) {
        recorder.clear();
        try {
            LocalDate today = LocalDate.now();
            String answer = chatClient.prompt()
                    .system(s -> s.text(SYSTEM_PROMPT)
                            .param("today", today.toString())
                            .param("month", String.valueOf(today.getMonthValue())))
                    .user(question)
                    .tools(financeTools)        // the model may call these
                    .call()
                    .content();

            return new ChatResponse(clean(answer), recorder.getCalls(), recorder.getTables());

        } finally {
            recorder.clear();                   // never leak calls into the next request
        }
    }

    // Safety net: the small model sometimes invents Ethiopic currency words
    private String clean(String answer) {
        if (answer == null) return "Sorry, I couldn't produce an answer. Please try again.";
        return answer.replaceAll("\\p{IsEthiopic}+[ \\t]*", "");
    }
}