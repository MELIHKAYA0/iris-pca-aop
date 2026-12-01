package com.pcaaop.aspect;

import com.pcaaop.model.PerformanceMetric;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Aspect
@Component
@Order(3)
public class PerformanceAspect {

    private static final Logger logger = LoggerFactory.getLogger(PerformanceAspect.class);
    private final List<PerformanceMetric> metrics = new ArrayList<>();

    @Around("execution(* com.pcaaop.service.*.*(..))")
    public Object measurePerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();
        Runtime runtime = Runtime.getRuntime();

        long memBefore = runtime.totalMemory() - runtime.freeMemory();
        long startNano = System.nanoTime();
        boolean success = false;

        try {
            Object result = joinPoint.proceed();
            success = true;
            return result;
        } finally {
            long endNano = System.nanoTime();
            long memAfter = runtime.totalMemory() - runtime.freeMemory();

            double durationMs = (endNano - startNano) / 1_000_000.0;
            long memDeltaKb = (memAfter - memBefore) / 1024;

            PerformanceMetric metric = new PerformanceMetric(methodName, durationMs, memDeltaKb, success);
            metrics.add(metric);

            logger.info("[AOP-PERFORMANS] {} -> Sure: {} ms | Bellek Degisimi: {} KB | Durum: {}",
                    methodName, String.format("%.3f", durationMs), memDeltaKb, success ? "BASARILI" : "HATA");
        }
    }

    public List<PerformanceMetric> getMetrics() {
        return Collections.unmodifiableList(metrics);
    }

    public void printPerformanceReport() {
        System.out.println("\n==================== AOP PERFORMANS METRIKLERI RAPORU ====================");
        System.out.printf("%-42s | %-12s | %-12s | %-8s%n", "Metot Adi", "Sure (ms)", "Bellek (KB)", "Durum");
        System.out.println("--------------------------------------------------------------------------");

        double totalTimeMs = 0.0;
        for (PerformanceMetric m : metrics) {
            totalTimeMs += m.getExecutionTimeMs();
            System.out.printf("%-42s | %-12.3f | %-12d | %-8s%n",
                    m.getMethodName(),
                    m.getExecutionTimeMs(),
                    m.getMemoryDeltaKb(),
                    m.isSuccess() ? "BASARILI" : "HATA");
        }

        System.out.println("--------------------------------------------------------------------------");
        System.out.printf("Toplam Islem Sayisi: %d | Toplam Sure: %.3f ms%n", metrics.size(), totalTimeMs);
        System.out.println("==========================================================================\n");
    }
}