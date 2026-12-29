package com.svi.aspect;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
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

    private final MeterRegistry registry;

    public LoggingAspect(MeterRegistry registry) {
        this.registry = registry;
    }

    @Around("execution(public * com.svi.service.impl..*.*(..))")
    public Object logServiceCall(ProceedingJoinPoint joinPoint) throws Throwable {
        String call = joinPoint.getSignature().toShortString();
        LOG.debug("{} started", call);
        Timer.Sample sample = Timer.start(registry);
        long start = System.nanoTime();
        try {
            Object result = joinPoint.proceed();
            sample.stop(registry.timer("service.calls", "method", call, "outcome", "success"));
            LOG.debug("{} finished in {} ms", call, millisSince(start));
            return result;
        } catch (Throwable failure) {
            sample.stop(registry.timer("service.calls", "method", call, "outcome", "failure"));
            LOG.warn("{} failed after {} ms: {}", call, millisSince(start), failure.toString());
            throw failure;
        }
    }

    private static String millisSince(long startNanos) {
        return String.format(Locale.ROOT, "%.1f", (System.nanoTime() - startNanos) / 1_000_000.0);
    }
}
