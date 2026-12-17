package hei.school.repository;

import hei.school.domain.ExportRow;
import hei.school.domain.Submission;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SubmissionRepository {

    Optional<Submission> findById(Long id);

    Submission save(Submission submission);

    void saveStart(Long exerciseId, Long studentId, LocalDateTime startedAt);

    boolean existsByExerciseAndStudent(Long exerciseId, Long studentId);

    Optional<LocalDateTime> findStartedAt(Long exerciseId, Long studentId);

    void recordGrade(Long id, Double rawPoints, String feedback);

    List<ExportRow> findExportRows();
}
