package com.pcaaop.model;

import java.time.LocalDateTime;

public class PerformanceMetric {
    private final String methodName;
    private final double executionTimeMs;
    private final long memoryDeltaKb;
    private final boolean success;
    private final LocalDateTime timestamp;

    public PerformanceMetric(String methodName, double executionTimeMs, long memoryDeltaKb, boolean success) {
        this.methodName = methodName;
        this.executionTimeMs = executionTimeMs;
        this.memoryDeltaKb = memoryDeltaKb;
        this.success = success;
        this.timestamp = LocalDateTime.now();
    }

    public String getMethodName() {
        return methodName;
    }

    public double getExecutionTimeMs() {
        return executionTimeMs;
    }

    public long getMemoryDeltaKb() {
        return memoryDeltaKb;
    }

    public boolean isSuccess() {
        return success;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}