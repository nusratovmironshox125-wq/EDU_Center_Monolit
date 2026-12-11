package uz.educenter.billing.cycle;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import uz.educenter.billing.config.BusinessCalendar;

/**
 * BR-02: on the 1st of every month at 00:05 the month's charges are created.
 * BR-05: every day at 00:30 statuses are recalculated and changes are published.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "educenter.billing", name = "schedulers-enabled", havingValue = "true",
        matchIfMissing = true)
public class BillingSchedulers {

    private final BillingCycleService cycle;
    private final BusinessCalendar calendar;

    @Scheduled(cron = "${educenter.billing.monthly-charge-cron}", zone = "${educenter.billing.zone}")
    public void monthlyCharges() {
        cycle.createMonthlyCharges(calendar.currentPeriod());
    }

    @Scheduled(cron = "${educenter.billing.status-cron}", zone = "${educenter.billing.zone}")
    public void dailyStatuses() {
        int changed = cycle.updateStatuses();
        log.info("Daily payment status update: {} charges changed", changed);
    }
}
