package uz.educenter.insight.domain.risk;

import java.util.List;

public record RiskAssessment(int score, RiskLevel level, List<RiskReason> reasons) {
}
