package com.site.ai_service.dto;

import java.util.List;

public record ResultTable(String title, List<String> columns, List<Row> rows) {
    // link = the page in the React app that shows the real record
    public record Row(List<String> cells, String link) {}
}