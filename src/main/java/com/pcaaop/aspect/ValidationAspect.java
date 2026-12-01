package com.pcaaop.aspect;

import com.pcaaop.model.IrisSample;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Aspect
@Component
@Order(1)
public class ValidationAspect {

    private static final Logger logger = LoggerFactory.getLogger(ValidationAspect.class);

    @Before("execution(* com.pcaaop.service.*.*(..))")
    public void validateArguments(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().toShortString();
        Object[] args = joinPoint.getArgs();

        for (Object arg : args) {
            if (arg == null) {
                throw new IllegalArgumentException("[AOP-DOGRULAMA] " + methodName + " icin null parametre gonderilemez.");
            }

            if (arg instanceof List<?> list) {
                if (list.isEmpty()) {
                    throw new IllegalArgumentException("[AOP-DOGRULAMA] " + methodName + " icin bos liste gonderilemez.");
                }
                for (Object item : list) {
                    if (item instanceof IrisSample sample) {
                        for (double val : sample.toFeatureArray()) {
                            if (Double.isNaN(val) || Double.isInfinite(val) || val < 0) {
                                throw new IllegalArgumentException("[AOP-DOGRULAMA] Gecersiz sayisal deger tespit edildi: " + val);
                            }
                        }
                    }
                }
            }

            if (arg instanceof double[][] matrix) {
                if (matrix.length == 0 || matrix[0].length == 0) {
                    throw new IllegalArgumentException("[AOP-DOGRULAMA] Bos matris gonderilemez.");
                }
                for (double[] row : matrix) {
                    for (double val : row) {
                        if (Double.isNaN(val) || Double.isInfinite(val)) {
                            throw new IllegalArgumentException("[AOP-DOGRULAMA] Matriste gecersiz (NaN/Infinite) deger var.");
                        }
                    }
                }
            }
        }

        logger.info("[AOP-DOGRULAMA] Parametre kontrolleri basarili -> {}", methodName);
    }
}