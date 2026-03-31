package com.example.aimcp.controller;

import com.example.aimcp.service.LogAnalysisService;
import com.example.aimcp.model.LogAnalysisResult;
import com.example.aimcp.model.GcAnalysisResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@RestController
@RequestMapping("/api/logs")
public class LogAnalysisController {


    private final LogAnalysisService logAnalysisService;

    @Autowired
    public LogAnalysisController(LogAnalysisService logAnalysisService) {
        this.logAnalysisService = logAnalysisService;
    }


    @PostMapping("/analyze/application")
    public ResponseEntity<LogAnalysisResult> analyzeApplicationLog(@RequestBody String logContent) {
        LogAnalysisResult result = logAnalysisService.analyzeApplicationLog(logContent);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/analyze/gc")
    public ResponseEntity<GcAnalysisResult> analyzeGcLog(@RequestBody String gcLogContent) {
        GcAnalysisResult result = logAnalysisService.analyzeGcLog(gcLogContent);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/upload/application")
    public ResponseEntity<LogAnalysisResult> uploadApplicationLog(@RequestParam("file") MultipartFile file) {
        try {
            Path tempFile = Files.createTempFile("app-log-", ".log");
            Files.copy(file.getInputStream(), tempFile, StandardCopyOption.REPLACE_EXISTING);
            LogAnalysisResult result = logAnalysisService.analyzeLogFile(tempFile);
            Files.deleteIfExists(tempFile);
            return ResponseEntity.ok(result);
        } catch (IOException e) {
            return ResponseEntity.status(500).body(null);
        }
    }

    @PostMapping("/upload/gc")
    public ResponseEntity<GcAnalysisResult> uploadGcLog(@RequestParam("file") MultipartFile file) {
        try {
            Path tempFile = Files.createTempFile("gc-log-", ".log");
            Files.copy(file.getInputStream(), tempFile, StandardCopyOption.REPLACE_EXISTING);
            GcAnalysisResult result = logAnalysisService.analyzeGcLogFile(tempFile);
            Files.deleteIfExists(tempFile);
            return ResponseEntity.ok(result);
        } catch (IOException e) {
            return ResponseEntity.status(500).body(null);
        }
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Log Analysis Service is running");
    }
}