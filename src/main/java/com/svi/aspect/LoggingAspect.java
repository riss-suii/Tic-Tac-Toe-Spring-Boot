package com.svi.aspect;

import java.util.Arrays;
import java.util.Locale;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {
    private static final Logger LOG = LoggerFactory.getLogger(LoggingAspect.class);

    @Around("execution(public * com.svi.service.impl..*.*(..))")
    public Object logServiceCall(ProceedingJoinPoint joinPoint) throws Throwable {
        String call = joinPoint.getSignature().toShortString();
        LOG.debug("{} called with {}", call, Arrays.toString(joinPoint.getArgs()));
        long start = System.nanoTime();
        try {
            Object result = joinPoint.proceed();
            LOG.debug("{} finished in {} ms", call, millisSince(start));
            return result;
        } catch (Throwable failure) {
            LOG.warn("{} failed after {} ms: {}", call, millisSince(start), failure.toString());
            throw failure;
        }
    }

    private static String millisSince(long startNanos) {
        return String.format(Locale.ROOT, "%.1f", (System.nanoTime() - startNanos) / 1_000_000.0);
    }
}
