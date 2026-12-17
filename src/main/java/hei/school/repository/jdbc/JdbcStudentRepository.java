package hei.school.repository.jdbc;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import hei.school.domain.Student;
import hei.school.domain.TranscriptLine;
import hei.school.repository.StudentRepository;

@Repository
public class JdbcStudentRepository implements StudentRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcStudentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Student> findAll() {
        return jdbcTemplate.query("SELECT id, reference, full_name, email, phone, cohort FROM student ORDER BY full_name",
                (rs, i) -> new Student(
                        rs.getLong("id"),
                        new hei.school.domain.valueobjects.Reference(rs.getString("reference")),
                        rs.getString("full_name"),
                        new hei.school.domain.valueobjects.Email(rs.getString("email")),
                        rs.getString("phone") == null ? null : new hei.school.domain.valueobjects.Phone(rs.getString("phone")),
                        rs.getString("cohort")));
    }

    @Override
    public Optional<Student> findById(Long id) {
        List<Student> found = jdbcTemplate.query("SELECT * FROM student WHERE id = ?",
                (rs, i) -> new Student(
                        rs.getLong("id"),
                        new hei.school.domain.valueobjects.Reference(rs.getString("reference")),
                        rs.getString("full_name"),
                        new hei.school.domain.valueobjects.Email(rs.getString("email")),
                        rs.getString("phone") == null ? null : new hei.school.domain.valueobjects.Phone(rs.getString("phone")),
                        rs.getString("cohort")),
                id);
        return found.isEmpty() ? Optional.empty() : Optional.of(found.get(0));
    }

    @Override
    public List<TranscriptLine> findTranscript(Long studentId) {
        return jdbcTemplate.query(
                "SELECT e.title, e.deadline, e.duration_minutes, e.max_points, s.id AS submission_id, s.submitted_at, s.raw_points, s.feedback, es.started_at "
                        + "FROM exercise e LEFT JOIN submission s ON s.exercise_id = e.id AND s.student_id = ? "
                        + "LEFT JOIN exercise_start es ON es.exercise_id = e.id AND es.student_id = ? "
                        + "ORDER BY e.deadline",
                (rs, i) -> new TranscriptLine(
                        rs.getString("title"),
                        rs.getDate("deadline") == null ? null : ((Date) rs.getDate("deadline")).toLocalDate(),
                        rs.getObject("duration_minutes", Integer.class),
                        rs.getObject("submission_id", Long.class),
                        rs.getObject("submitted_at", Timestamp.class) == null ? null : rs.getTimestamp("submitted_at").toLocalDateTime(),
                        rs.getObject("raw_points", Double.class),
                        rs.getObject("max_points", Double.class),
                        rs.getString("feedback"),
                        rs.getObject("started_at", Timestamp.class) == null ? null : rs.getTimestamp("started_at").toLocalDateTime()),
                studentId, studentId);
    }
}
