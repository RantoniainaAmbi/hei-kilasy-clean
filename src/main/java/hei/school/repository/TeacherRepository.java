package hei.school.repository;

import hei.school.domain.Teacher;
import java.util.Optional;

public interface TeacherRepository {

    Optional<Teacher> findById(Long id);
}
