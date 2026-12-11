package uz.educenter.common.aop;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Logs a warning for every service method that runs longer than {@code educenter.logging.slow-call-threshold}
 * (300 ms by default, NFR-12). A cross-cutting concern kept out of the services themselves (SRP).
 */
@Slf4j
@Aspect
@Component
public class SlowServiceCallAspect {

    private final long thresholdNanos;

    public SlowServiceCallAspect(@Value("${educenter.logging.slow-call-threshold:300ms}") Duration threshold) {
        this.thresholdNanos = threshold.toNanos();
    }

    @Around("within(uz.educenter..service.impl..*)")
    public Object timeServiceCall(ProceedingJoinPoint call) throws Throwable {
        long start = System.nanoTime();
        try {
            return call.proceed();
        } finally {
            long elapsed = System.nanoTime() - start;
            if (elapsed > thresholdNanos) {
                log.warn("Slow service call {} took {} ms", call.getSignature().toShortString(),
                        elapsed / 1_000_000);
            }
        }
    }
}
