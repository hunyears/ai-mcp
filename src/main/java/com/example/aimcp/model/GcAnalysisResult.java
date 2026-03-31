package com.example.aimcp.model;

import java.util.List;

public class GcAnalysisResult {
    private int totalGcEvents;
    private int fullGcEvents;
    private List<Double> pauseTimes;
    private List<Long> memoryBefore;
    private List<Long> memoryAfter;
    private double averagePauseTime;
    private double maxPauseTime;
    private double minPauseTime;
    private long totalMemoryFreedKb;

    // Constructors
    public GcAnalysisResult() {}

    public GcAnalysisResult(int totalGcEvents, int fullGcEvents,
                           List<Double> pauseTimes, List<Long> memoryBefore,
                           List<Long> memoryAfter, double averagePauseTime,
                           double maxPauseTime, double minPauseTime,
                           long totalMemoryFreedKb) {
        this.totalGcEvents = totalGcEvents;
        this.fullGcEvents = fullGcEvents;
        this.pauseTimes = pauseTimes;
        this.memoryBefore = memoryBefore;
        this.memoryAfter = memoryAfter;
        this.averagePauseTime = averagePauseTime;
        this.maxPauseTime = maxPauseTime;
        this.minPauseTime = minPauseTime;
        this.totalMemoryFreedKb = totalMemoryFreedKb;
    }

    // Getters and setters
    public int getTotalGcEvents() {
        return totalGcEvents;
    }

    public void setTotalGcEvents(int totalGcEvents) {
        this.totalGcEvents = totalGcEvents;
    }

    public int getFullGcEvents() {
        return fullGcEvents;
    }

    public void setFullGcEvents(int fullGcEvents) {
        this.fullGcEvents = fullGcEvents;
    }

    public List<Double> getPauseTimes() {
        return pauseTimes;
    }

    public void setPauseTimes(List<Double> pauseTimes) {
        this.pauseTimes = pauseTimes;
    }

    public List<Long> getMemoryBefore() {
        return memoryBefore;
    }

    public void setMemoryBefore(List<Long> memoryBefore) {
        this.memoryBefore = memoryBefore;
    }

    public List<Long> getMemoryAfter() {
        return memoryAfter;
    }

    public void setMemoryAfter(List<Long> memoryAfter) {
        this.memoryAfter = memoryAfter;
    }

    public double getAveragePauseTime() {
        return averagePauseTime;
    }

    public void setAveragePauseTime(double averagePauseTime) {
        this.averagePauseTime = averagePauseTime;
    }

    public double getMaxPauseTime() {
        return maxPauseTime;
    }

    public void setMaxPauseTime(double maxPauseTime) {
        this.maxPauseTime = maxPauseTime;
    }

    public double getMinPauseTime() {
        return minPauseTime;
    }

    public void setMinPauseTime(double minPauseTime) {
        this.minPauseTime = minPauseTime;
    }

    public long getTotalMemoryFreedKb() {
        return totalMemoryFreedKb;
    }

    public void setTotalMemoryFreedKb(long totalMemoryFreedKb) {
        this.totalMemoryFreedKb = totalMemoryFreedKb;
    }

    @Override
    public String toString() {
        return "GcAnalysisResult{" +
                "totalGcEvents=" + totalGcEvents +
                ", fullGcEvents=" + fullGcEvents +
                ", pauseTimes=" + pauseTimes +
                ", memoryBefore=" + memoryBefore +
                ", memoryAfter=" + memoryAfter +
                ", averagePauseTime=" + averagePauseTime +
                ", maxPauseTime=" + maxPauseTime +
                ", minPauseTime=" + minPauseTime +
                ", totalMemoryFreedKb=" + totalMemoryFreedKb +
                '}';
    }
}