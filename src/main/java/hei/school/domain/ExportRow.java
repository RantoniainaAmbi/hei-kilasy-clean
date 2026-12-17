package hei.school.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ExportRow(String reference, String fullName, String email, String cohort, String title, LocalDate deadline, LocalDateTime submittedAt, boolean late, Double rawPoints, Double maxPoints) {
}
