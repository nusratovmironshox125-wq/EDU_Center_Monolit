package uz.educenter.insight.cache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import uz.educenter.common.messaging.EventEnvelope;
import uz.educenter.common.messaging.EventSubscriber;
import uz.educenter.common.messaging.Topics;
import uz.educenter.insight.dashboard.service.impl.DashboardCache;

import java.util.Objects;
import java.util.Set;

/**
 * Clears the cached dashboards (Redis) when an aggregate, a user, a group or an enrollment changes.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DashboardCacheEvictor implements EventSubscriber {

    private final CacheManager cacheManager;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onChanged(InsightDataChanged change) {
        clearAll();
    }

    @Override
    public Set<String> topics() {
        return Set.of(Topics.USER, Topics.GROUP, Topics.ENROLLMENT);
    }

    @Override
    public void handle(EventEnvelope envelope) {
        clearAll();
    }

    private void clearAll() {
        DashboardCache.ALL.stream().map(cacheManager::getCache).filter(Objects::nonNull).forEach(this::clear);
    }

    /** A cache server that is down must not break the change that triggered the eviction. */
    private void clear(Cache cache) {
        try {
            cache.clear();
        } catch (RuntimeException ex) {
            log.warn("Could not clear cache {}: {}", cache.getName(), ex.getMessage());
        }
    }
}
