package uz.educenter.insight.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.ZoneId;
import java.util.List;

/**
 * @param zone                    time zone of the center (weeks, "today", 30-day windows)
 * @param lateWeight              BR-07 share of a lesson a LATE mark counts as
 * @param riskCron                BR-10 schedule of the risk radar (Monday 06:00)
 * @param dashboardCacheTtl       how long a dashboard stays in the Redis cache when nothing changes
 * @param risk                    TZ 2.2.1 thresholds and points
 */
@Validated
@ConfigurationProperties(prefix = "educenter.insight")
public record InsightProperties(
        @NotNull ZoneId zone,
        @NotNull BigDecimal lateWeight,
        @NotNull String riskCron,
        @NotNull Duration dashboardCacheTtl,
        @Valid @NotNull Risk risk
) {

    public record Risk(
            @NotNull Steps consecutiveAbsences,
            @NotNull Rate attendanceRate,
            @NotNull Trend gradeTrend,
            @NotNull DebtSteps debt,
            @NotNull Video video,
            @NotNull Missed missedAssignments,
            int yellowFrom,
            int redFrom
    ) {
    }

    public record Steps(int warnCount, int warnPoints, int highCount, int highPoints) {
    }

    public record Rate(int windowDays, int warnBelow, int warnPoints, int highBelow, int highPoints) {
    }

    public record Trend(int window, int warnDrop, int warnPoints, int highDrop, int highPoints) {
    }

    public record DebtSteps(int warnDays, int warnPoints, int highDays, int highPoints) {
    }

    public record Video(int inactiveDays, int points) {
    }

    public record Missed(int minCount, int points) {
    }
}
