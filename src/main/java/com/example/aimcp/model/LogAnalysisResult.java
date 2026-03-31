package com.example.aimcp.model;

import java.util.List;
import java.util.Map;

public class LogAnalysisResult {
    private int totalLines;
    private int errorCount;
    private int warningCount;
    private List<String> errorLines;
    private List<String> warningLines;
    private Map<String, Integer> errorPatterns;

    // Constructors
    public LogAnalysisResult() {}

    public LogAnalysisResult(int totalLines, int errorCount, int warningCount,
                            List<String> errorLines, List<String> warningLines,
                            Map<String, Integer> errorPatterns) {
        this.totalLines = totalLines;
        this.errorCount = errorCount;
        this.warningCount = warningCount;
        this.errorLines = errorLines;
        this.warningLines = warningLines;
        this.errorPatterns = errorPatterns;
    }

    // Getters and setters
    public int getTotalLines() {
        return totalLines;
    }

    public void setTotalLines(int totalLines) {
        this.totalLines = totalLines;
    }

    public int getErrorCount() {
        return errorCount;
    }

    public void setErrorCount(int errorCount) {
        this.errorCount = errorCount;
    }

    public int getWarningCount() {
        return warningCount;
    }

    public void setWarningCount(int warningCount) {
        this.warningCount = warningCount;
    }

    public List<String> getErrorLines() {
        return errorLines;
    }

    public void setErrorLines(List<String> errorLines) {
        this.errorLines = errorLines;
    }

    public List<String> getWarningLines() {
        return warningLines;
    }

    public void setWarningLines(List<String> warningLines) {
        this.warningLines = warningLines;
    }

    public Map<String, Integer> getErrorPatterns() {
        return errorPatterns;
    }

    public void setErrorPatterns(Map<String, Integer> errorPatterns) {
        this.errorPatterns = errorPatterns;
    }

    @Override
    public String toString() {
        return "LogAnalysisResult{" +
                "totalLines=" + totalLines +
                ", errorCount=" + errorCount +
                ", warningCount=" + warningCount +
                ", errorLines=" + errorLines +
                ", warningLines=" + warningLines +
                ", errorPatterns=" + errorPatterns +
                '}';
    }
}