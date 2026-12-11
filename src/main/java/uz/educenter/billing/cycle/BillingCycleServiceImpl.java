package uz.educenter.billing.cycle;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import uz.educenter.billing.charge.service.ChargeService;
import uz.educenter.billing.config.BusinessCalendar;
import uz.educenter.billing.payment.service.PaymentService;
import uz.educenter.common.groupdirectory.GroupDirectory;
import uz.educenter.common.groupdirectory.GroupStudent;
import uz.educenter.common.exception.BusinessException;

import java.time.LocalDate;
import java.time.YearMonth;

@Slf4j
@Service
public class BillingCycleServiceImpl implements BillingCycleService {

    private static final String ACTIVE = "ACTIVE";
    private static final String FROZEN = "FROZEN";

    private final ChargeService charges;
    private final PaymentService payments;
    private final GroupDirectory groups;
    private final BusinessCalendar calendar;
    private final TransactionTemplate perEnrollment;
    private final TransactionTemplate transaction;

    public BillingCycleServiceImpl(ChargeService charges, PaymentService payments, GroupDirectory groups,
                                   BusinessCalendar calendar, PlatformTransactionManager transactionManager) {
        this.charges = charges;
        this.payments = payments;
        this.groups = groups;
        this.calendar = calendar;
        this.perEnrollment = new TransactionTemplate(transactionManager);
        this.perEnrollment.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        this.transaction = new TransactionTemplate(transactionManager);
    }

    @Override
    public int createMonthlyCharges(YearMonth period) {
        if (period.isAfter(calendar.currentPeriod())) {
            throw new BusinessException("Charges cannot be created for a future period " + period);
        }
        int created = 0;
        for (GroupStudent enrollment : groups.enrollmentsWithStatus(ACTIVE)) {
            if (YearMonth.from(enrollment.getJoinedAt()).isAfter(period)) {
                continue;
            }
            try {
                Boolean isNew = perEnrollment.execute(status ->
                        charges.ensureCharge(enrollment, period, enrollment.getJoinedAt()).isPresent());
                if (Boolean.TRUE.equals(isNew)) {
                    created++;
                }
            } catch (DataIntegrityViolationException ex) {
                // another node created the same charge at the same moment (unique enrollment + period)
                log.debug("Charge for enrollment {} in {} already exists", enrollment.getEnrollmentId(), period);
            }
        }
        transaction.executeWithoutResult(status -> payments.applyAllCredits());
        log.info("Monthly charges for {}: {} created", period, created);
        return created;
    }

    @Override
    public int updateStatuses() {
        Integer changed = transaction.execute(status -> charges.recalculateStatuses());
        return changed == null ? 0 : changed;
    }

    /**
     * Runs in the transaction of the enrollment event subscriber, after the academic change has committed.
     */
    @Override
    public void onEnrollmentChanged(GroupStudent enrollment, boolean isNew, String previousStatus) {
        YearMonth period = calendar.currentPeriod();
        LocalDate today = calendar.today();
        boolean nowActive = ACTIVE.equals(enrollment.getStatus());
        if (nowActive && (isNew || !ACTIVE.equals(previousStatus))) {
            LocalDate from = isNew ? enrollment.getJoinedAt() : today;
            if (!YearMonth.from(from).isAfter(period)) {
                charges.ensureCharge(enrollment, period, from);
                payments.applyCredit(enrollment.getId().studentId());
            }
        } else if (FROZEN.equals(enrollment.getStatus()) && !FROZEN.equals(previousStatus)) {
            charges.freeze(enrollment.getEnrollmentId(), period);
        }
    }
}
