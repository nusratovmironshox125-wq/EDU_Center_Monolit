package uz.educenter.insight.cache;

import java.util.UUID;

/**
 * Aggregates changed: cached dashboards must be rebuilt after the transaction commits.
 *
 * @param kind      what changed: attendance, grade, assignment, payment, video, risk, group
 * @param studentId null when many students changed at once
 * @param groupId   null when many groups changed at once
 */
public record InsightDataChanged(String kind, UUID studentId, UUID groupId) {

    public static InsightDataChanged everything(String kind) {
        return new InsightDataChanged(kind, null, null);
    }
}
