package hei.school.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import hei.school.domain.Grade;

class GradeCalculatorTest {

    @Test
    void notLateNoPenalty() {
        Grade g = GradeCalculator.compute(16, 20, null, LocalDateTime.of(2026, 11, 9, 18, 0));
        assertThat(g.daysLate()).isZero();
        assertThat(g.penalty()).isZero();
        assertThat(g.value()).isEqualTo(16.0);
    }

    @Test
    void oneDayLateAppliesTenPercent() {
        Grade g = GradeCalculator.compute(16, 20, LocalDate.of(2026, 11, 10),
                LocalDateTime.of(2026, 11, 11, 2, 0));
        assertThat(g.daysLate()).isEqualTo(1);
        assertThat(g.penalty()).isEqualTo(0.10);
        assertThat(g.value()).isEqualTo(14.4);
    }

    @Test
    void penaltyCappedAtFiftyPercent() {
        Grade g = GradeCalculator.compute(16, 20, LocalDate.of(2026, 11, 10),
                LocalDateTime.of(2026, 11, 20, 0, 0));
        assertThat(g.penalty()).isEqualTo(0.50);
        assertThat(g.value()).isEqualTo(8.0);
    }
}
