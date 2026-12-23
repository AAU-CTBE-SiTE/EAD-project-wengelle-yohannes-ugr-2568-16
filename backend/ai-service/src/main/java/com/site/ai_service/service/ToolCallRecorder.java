package com.site.ai_service.service;

import com.site.ai_service.dto.ResultTable;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

// Collects the tools and tables for ONE question (one list per request thread)
@Component
public class ToolCallRecorder {

    private final ThreadLocal<List<String>> calls = ThreadLocal.withInitial(ArrayList::new);
    private final ThreadLocal<List<ResultTable>> tables = ThreadLocal.withInitial(ArrayList::new);

    public void record(String call) {
        calls.get().add(call);
    }

    public void addTable(ResultTable table) {
        if (table.rows().isEmpty()) return;
        // if the model calls a tool twice, show its table only once
        tables.get().removeIf(t -> t.title().equals(table.title()));
        tables.get().add(table);
    }

    public List<String> getCalls() {
        return List.copyOf(calls.get());
    }

    public List<ResultTable> getTables() {
        return List.copyOf(tables.get());
    }

    public void clear() {
        calls.remove();
        tables.remove();
    }
}