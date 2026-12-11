package uz.educenter.billing.cycle;

import uz.educenter.common.groupdirectory.GroupStudent;

import java.time.YearMonth;

/**
 * Orchestrates charges and payments: the monthly run, the daily status run and reactions to enrollments.
 */
public interface BillingCycleService {

    /** BR-02: charges of every active enrollment for the period; safe to run twice. Returns new charges. */
    int createMonthlyCharges(YearMonth period);

    /** BR-05: daily status update; returns how many charges changed status. */
    int updateStatuses();

    /**
     * BR-02/BR-03: a student joined (or came back to) a group: the current month is charged from that day.
     * A frozen enrollment freezes the current month's charge.
     */
    void onEnrollmentChanged(GroupStudent enrollment, boolean isNew, String previousStatus);
}
