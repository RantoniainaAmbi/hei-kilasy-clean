package hei.school.repository.jdbc;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import hei.school.domain.Teacher;
import hei.school.domain.valueobjects.Email;
import hei.school.domain.valueobjects.Reference;
import hei.school.repository.TeacherRepository;

@Repository
public class JdbcTeacherRepository implements TeacherRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcTeacherRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Teacher> findById(Long id) {
        List<Teacher> found = jdbcTemplate.query("SELECT * FROM teacher WHERE id = ?",
                (rs, i) -> new Teacher(
                        rs.getLong("id"),
                        new Reference(rs.getString("reference")),
                        rs.getString("full_name"),
                        new Email(rs.getString("email"))),
                id);
        return found.isEmpty() ? Optional.empty() : Optional.of(found.get(0));
    }
}
