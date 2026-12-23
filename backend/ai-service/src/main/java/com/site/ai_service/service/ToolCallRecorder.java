package com.site.ai_service.service;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

// Collects the tools used while answering ONE question.
// A ThreadLocal gives each request its own list, because the tools
// run on the same thread as the request that triggered them.
@Component
public class ToolCallRecorder {

    private final ThreadLocal<List<String>> calls = ThreadLocal.withInitial(ArrayList::new);

    public void record(String call) {
        calls.get().add(call);
    }

    public List<String> getCalls() {
        return List.copyOf(calls.get());
    }

    public void clear() {
        calls.remove();
    }
}