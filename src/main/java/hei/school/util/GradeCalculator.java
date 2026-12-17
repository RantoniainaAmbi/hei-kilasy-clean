package hei.school.util;

import hei.school.domain.Grade;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class GradeCalculator {

    private GradeCalculator() {
    }

    public static Grade compute(double rawPoints, double maxPoints, LocalDate deadline, LocalDateTime submittedAt) {
        long minutesLate = deadline == null ? 0
                : Duration.between(deadline.plusDays(1).atStartOfDay(), submittedAt).toMinutes();
        long daysLate = minutesLate <= 0 ? 0 : (minutesLate + 1439) / 1440;
        double penalty = Math.min(daysLate * 0.10, 0.50);
        double value = Math.round(rawPoints / maxPoints * 20 * (1 - penalty) * 10) / 10.0;
        return new Grade(rawPoints, maxPoints, value, penalty, daysLate);
    }
}
