package com.trackit.controller.report;

import com.trackit.model.Expense;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.logging.Logger;

/**
 * JsonReportGenerator - Exports financial transactions to structured JSON format.
 * Adheres to Factory Method Pattern (implements ReportGenerator).
 */
public class JsonReportGenerator implements ReportGenerator {
    private static final Logger LOGGER = Logger.getLogger(JsonReportGenerator.class.getName());

    private final String username;
    private final List<Expense> expenses;
    private String reportContent;
    
    public JsonReportGenerator(String username, List<Expense> expenses) {
        this.username = username != null ? username : "anonymous";
        this.expenses = expenses != null ? new ArrayList<>(expenses) : Collections.emptyList();
    }
    
    @Override
    public String generate() {
        double total = expenses.stream().mapToDouble(Expense::getAmount).sum();
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"username\": \"").append(escapeJson(username)).append("\",\n");
        sb.append(String.format(Locale.US, "  \"totalExpenses\": %.2f,\n", total));
        sb.append("  \"count\": ").append(expenses.size()).append(",\n");
        sb.append("  \"items\": [\n");
        
        for (int i = 0; i < expenses.size(); i++) {
            Expense e = expenses.get(i);
            String category = e.getCategory() != null ? e.getCategory() : "UNCATEGORIZED";
            String dateStr = e.getDate() != null ? e.getDate().toString() : "";
            sb.append("    {\n");
            sb.append("      \"category\": \"").append(escapeJson(category)).append("\",\n");
            sb.append(String.format(Locale.US, "      \"amount\": %.2f,\n", e.getAmount()));
            sb.append("      \"description\": \"").append(escapeJson(e.getDescription())).append("\",\n");
            sb.append("      \"date\": \"").append(escapeJson(dateStr)).append("\"\n");
            sb.append("    }").append(i < expenses.size() - 1 ? "," : "").append("\n");
        }
        sb.append("  ]\n");
        sb.append("}");
        this.reportContent = sb.toString();
        return this.reportContent;
    }
    
    @Override
    public boolean saveToFile(String filepath) {
        if (reportContent == null) {
            generate();
        }
        return ReportFileHelper.writeUtf8File(filepath, reportContent, LOGGER, "JSON Report");
    }
    
    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
    
    @Override
    public String getReportType() {
        return "JSON";
    }
}
