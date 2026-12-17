package hei.school.repository.jdbc;

import java.sql.Date;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import hei.school.domain.Exercise;
import hei.school.repository.ExerciseRepository;

@Repository
public class JdbcExerciseRepository implements ExerciseRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcExerciseRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Exercise> findAll() {
        return jdbcTemplate.query("SELECT * FROM exercise ORDER BY deadline", (rs, i) -> {
            Exercise e = new Exercise();
            e.setId(rs.getLong("id"));
            e.setTeacherId(rs.getLong("teacher_id"));
            e.setTitle(rs.getString("title"));
            e.setDescription(rs.getString("description"));
            e.setMaxPoints(rs.getDouble("max_points"));
            e.setDeadline(rs.getDate("deadline") == null ? null : rs.getDate("deadline").toLocalDate());
            int duration = rs.getInt("duration_minutes");
            e.setDurationMinutes(rs.wasNull() ? null : duration);
            return e;
        });
    }

    @Override
    public Exercise findById(Long id) {
        List<Exercise> found = jdbcTemplate.query("SELECT * FROM exercise WHERE id = ?", (rs, i) -> {
            Exercise e = new Exercise();
            e.setId(rs.getLong("id"));
            e.setTeacherId(rs.getLong("teacher_id"));
            e.setTitle(rs.getString("title"));
            e.setDescription(rs.getString("description"));
            e.setMaxPoints(rs.getDouble("max_points"));
            e.setDeadline(rs.getDate("deadline") == null ? null : rs.getDate("deadline").toLocalDate());
            int duration = rs.getInt("duration_minutes");
            e.setDurationMinutes(rs.wasNull() ? null : duration);
            return e;
        }, id);
        if (found.isEmpty()) {
            return null;
        }
        return found.get(0);
    }

    @Override
    public Exercise save(Exercise exercise) {
        jdbcTemplate.update(
                "INSERT INTO exercise (teacher_id, title, description, max_points, deadline, duration_minutes) VALUES (?, ?, ?, ?, ?, ?)",
                exercise.getTeacherId(), exercise.getTitle(), exercise.getDescription(), exercise.getMaxPoints(),
                exercise.getDeadline() == null ? null : Date.valueOf(exercise.getDeadline()), exercise.getDurationMinutes());
        Long id = jdbcTemplate.queryForObject("SELECT max(id) FROM exercise", Long.class);
        exercise.setId(id);
        return exercise;
    }
}
