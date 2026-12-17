package hei.school.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record TranscriptLine(String exercise, LocalDate deadline, Integer durationMinutes, Long submissionId, LocalDateTime submittedAt, Double rawPoints, Double maxPoints, String feedback, LocalDateTime startedAt) {
}
