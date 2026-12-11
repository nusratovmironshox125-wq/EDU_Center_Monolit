package uz.educenter.insight.risk.service;

import uz.educenter.insight.domain.risk.RiskLevel;
import uz.educenter.insight.risk.dto.RiskRow;
import uz.educenter.insight.risk.dto.RiskRunResult;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface RiskService {

    /**
     * Scores every active student of every active group for the current week (BR-10) and publishes
     * {@code risk.level-changed} for changed levels.
     *
     * @param weeklyReport also publish {@code weekly-report.ready} (the Monday run)
     */
    RiskRunResult calculate(boolean weeklyReport);

    /** ADMIN: every group; TEACHER: own groups. Latest week, filtered by level and group. */
    List<RiskRow> students(RiskLevel level, UUID groupId);

    /** Weekly history of one student (TEACHER: only own groups). */
    List<RiskRow> history(UUID studentId);

    /** Latest score per student and group, keyed by student id then group id. No access check. */
    Map<UUID, Map<UUID, RiskRow>> latestOf(Collection<UUID> groupIds);
}
