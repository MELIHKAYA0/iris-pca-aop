package com.pcaaop.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Order(2)
public class LoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    @Before("execution(* com.pcaaop.service.*.*(..))")
    public void logMethodStart(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().toShortString();
        logger.info("[AOP-LOG] Islem baslatildi -> {}", methodName);
    }

    @AfterReturning(pointcut = "execution(* com.pcaaop.service.*.*(..))", returning = "result")
    public void logMethodSuccess(JoinPoint joinPoint, Object result) {
        String methodName = joinPoint.getSignature().toShortString();
        String returnInfo = (result == null) ? "void" : result.getClass().getSimpleName();
        logger.info("[AOP-LOG] Islem basariyla tamamlandi -> {} | Donus tipi: {}", methodName, returnInfo);
    }
}