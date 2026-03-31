package com.example.aimcp.service;

import com.example.aimcp.model.LogAnalysisResult;
import com.example.aimcp.model.GcAnalysisResult;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.Matcher;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@Service
public class LogAnalysisService {

    private static final Pattern ERROR_PATTERN = Pattern.compile("(?i)(error|exception|fatal|critical)");
    private static final Pattern WARN_PATTERN = Pattern.compile("(?i)(warn|warning)");
    private static final Pattern GC_PAUSE_PATTERN = Pattern.compile("\\[GC.*?\\]\\s*\\[.*?\\]\\s*\\[.*?\\]\\s*(\\d+\\.\\d+)\\s*secs");
    private static final Pattern MEMORY_USAGE_PATTERN = Pattern.compile("(\\d+)K->(\\d+)K\\((\\d+)K\\)");

    public LogAnalysisResult analyzeApplicationLog(String logContent) {
        LogAnalysisResult result = new LogAnalysisResult();
        List<String> lines = Arrays.asList(logContent.split("\\r?\\n"));

        int errorCount = 0;
        int warningCount = 0;
        List<String> errorLines = new ArrayList<>();
        List<String> warningLines = new ArrayList<>();

        for (String line : lines) {
            if (ERROR_PATTERN.matcher(line).find()) {
                errorCount++;
                errorLines.add(line);
            } else if (WARN_PATTERN.matcher(line).find()) {
                warningCount++;
                warningLines.add(line);
            }
        }

        result.setErrorCount(errorCount);
        result.setWarningCount(warningCount);
        result.setErrorLines(errorLines);
        result.setWarningLines(warningLines);
        result.setTotalLines(lines.size());

        // Simple pattern analysis
        Map<String, Integer> errorPatterns = new HashMap<>();
        for (String errorLine : errorLines) {
            // Extract simple error type (first word after "error" or "exception")
            String simplified = errorLine.toLowerCase();
            if (simplified.contains("exception")) {
                String key = "exception";
                errorPatterns.put(key, errorPatterns.getOrDefault(key, 0) + 1);
            } else if (simplified.contains("error")) {
                String key = "error";
                errorPatterns.put(key, errorPatterns.getOrDefault(key, 0) + 1);
            }
        }
        result.setErrorPatterns(errorPatterns);

        return result;
    }

    public GcAnalysisResult analyzeGcLog(String gcLogContent) {
        GcAnalysisResult result = new GcAnalysisResult();
        List<String> lines = Arrays.asList(gcLogContent.split("\\r?\\n"));

        int totalGcEvents = 0;
        int fullGcEvents = 0;
        List<Double> pauseTimes = new ArrayList<>();
        List<Long> memoryBefore = new ArrayList<>();
        List<Long> memoryAfter = new ArrayList<>();

        for (String line : lines) {
            if (line.contains("[GC") || line.contains("[Full GC")) {
                totalGcEvents++;
                if (line.contains("[Full GC")) {
                    fullGcEvents++;
                }

                // Extract pause time
                Matcher pauseMatcher = GC_PAUSE_PATTERN.matcher(line);
                if (pauseMatcher.find()) {
                    try {
                        double pause = Double.parseDouble(pauseMatcher.group(1));
                        pauseTimes.add(pause);
                    } catch (NumberFormatException e) {
                        // ignore
                    }
                }

                // Extract memory usage
                Matcher memMatcher = MEMORY_USAGE_PATTERN.matcher(line);
                if (memMatcher.find()) {
                    try {
                        long before = Long.parseLong(memMatcher.group(1));
                        long after = Long.parseLong(memMatcher.group(2));
                        memoryBefore.add(before);
                        memoryAfter.add(after);
                    } catch (NumberFormatException e) {
                        // ignore
                    }
                }
            }
        }

        result.setTotalGcEvents(totalGcEvents);
        result.setFullGcEvents(fullGcEvents);
        result.setPauseTimes(pauseTimes);
        result.setMemoryBefore(memoryBefore);
        result.setMemoryAfter(memoryAfter);

        // Calculate statistics
        if (!pauseTimes.isEmpty()) {
            double avgPause = pauseTimes.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
            double maxPause = pauseTimes.stream().mapToDouble(Double::doubleValue).max().orElse(0.0);
            double minPause = pauseTimes.stream().mapToDouble(Double::doubleValue).min().orElse(0.0);
            result.setAveragePauseTime(avgPause);
            result.setMaxPauseTime(maxPause);
            result.setMinPauseTime(minPause);
        }

        if (!memoryBefore.isEmpty() && !memoryAfter.isEmpty()) {
            long totalFreed = 0;
            for (int i = 0; i < Math.min(memoryBefore.size(), memoryAfter.size()); i++) {
                totalFreed += (memoryBefore.get(i) - memoryAfter.get(i));
            }
            result.setTotalMemoryFreedKb(totalFreed);
        }

        return result;
    }

    public LogAnalysisResult analyzeLogFile(Path filePath) throws IOException {
        String content = new String(Files.readAllBytes(filePath), java.nio.charset.StandardCharsets.UTF_8);
        return analyzeApplicationLog(content);
    }

    public GcAnalysisResult analyzeGcLogFile(Path filePath) throws IOException {
        String content = new String(Files.readAllBytes(filePath), java.nio.charset.StandardCharsets.UTF_8);
        return analyzeGcLog(content);
    }
}