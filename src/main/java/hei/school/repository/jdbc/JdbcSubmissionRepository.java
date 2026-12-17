package hei.school.repository.jdbc;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import hei.school.domain.ExportRow;
import hei.school.domain.Submission;
import hei.school.repository.SubmissionRepository;

@Repository
public class JdbcSubmissionRepository implements SubmissionRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcSubmissionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Submission> findById(Long id) {
        List<Submission> found = jdbcTemplate.query(
                "SELECT * FROM submission WHERE id = ?",
                (rs, i) -> {
                    Submission s = new Submission();
                    s.setId(rs.getLong("id"));
                    s.setExerciseId(rs.getLong("exercise_id"));
                    s.setStudentId(rs.getLong("student_id"));
                    s.setContent(rs.getString("content"));
                    s.setRepoUrl(rs.getString("repo_url"));
                    s.setSubmittedAt(rs.getTimestamp("submitted_at").toLocalDateTime());
                    s.setRawPoints(rs.getObject("raw_points", Double.class));
                    s.setFeedback(rs.getString("feedback"));
                    s.setGradedAt(rs.getObject("graded_at", Timestamp.class) == null ? null : rs.getTimestamp("graded_at").toLocalDateTime());
                    return s;
                },
                id);
        return found.isEmpty() ? Optional.empty() : Optional.of(found.get(0));
    }

    @Override
    public Submission save(Submission submission) {
        jdbcTemplate.update(
                "INSERT INTO submission (exercise_id, student_id, content, repo_url, submitted_at) VALUES (?, ?, ?, ?, ?)",
                submission.getExerciseId(), submission.getStudentId(), submission.getContent(), submission.getRepoUrl(),
                Timestamp.valueOf(submission.getSubmittedAt()));
        Long id = jdbcTemplate.queryForObject("SELECT max(id) FROM submission", Long.class);
        submission.setId(id);
        return submission;
    }

    @Override
    public boolean existsByExerciseAndStudent(Long exerciseId, Long studentId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM submission WHERE exercise_id = ? AND student_id = ?", Integer.class, exerciseId, studentId);
        return count != null && count > 0;
    }

    @Override
    public void saveStart(Long exerciseId, Long studentId, LocalDateTime startedAt) {
        jdbcTemplate.update("INSERT INTO exercise_start (exercise_id, student_id, started_at) VALUES (?, ?, ?)",
                exerciseId, studentId, Timestamp.valueOf(startedAt));
    }

    @Override
    public Optional<LocalDateTime> findStartedAt(Long exerciseId, Long studentId) {
        List<LocalDateTime> started = jdbcTemplate.query(
                "SELECT started_at FROM exercise_start WHERE exercise_id = ? AND student_id = ?",
                (rs, i) -> rs.getTimestamp("started_at").toLocalDateTime(), exerciseId, studentId);
        return started.isEmpty() ? Optional.empty() : Optional.of(started.get(0));
    }

    @Override
    public void recordGrade(Long id, Double rawPoints, String feedback) {
        jdbcTemplate.update("UPDATE submission SET raw_points = ?, feedback = ?, graded_at = now() WHERE id = ?",
                rawPoints, feedback, id);
    }

    @Override
    public List<ExportRow> findExportRows() {
        return jdbcTemplate.query(
                "SELECT st.reference, st.full_name, st.email, st.cohort, e.title, e.deadline, s.submitted_at, s.raw_points, e.max_points, "
                        + "(s.submitted_at::date > e.deadline) AS late "
                        + "FROM submission s JOIN student st ON st.id = s.student_id JOIN exercise e ON e.id = s.exercise_id "
                        + "ORDER BY st.full_name, e.deadline",
                (rs, i) -> new ExportRow(
                        rs.getString("reference"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("cohort"),
                        rs.getString("title"),
                        rs.getDate("deadline") == null ? null : ((Date) rs.getDate("deadline")).toLocalDate(),
                        rs.getTimestamp("submitted_at").toLocalDateTime(),
                        Boolean.TRUE.equals(rs.getBoolean("late")),
                        rs.getObject("raw_points", Double.class),
                        rs.getObject("max_points", Double.class)));
    }
}
