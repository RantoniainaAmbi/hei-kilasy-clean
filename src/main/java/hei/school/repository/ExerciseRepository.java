package hei.school.repository;

import hei.school.domain.Exercise;
import java.util.List;
import java.util.Optional;

public interface ExerciseRepository {

    List<Exercise> findAll();

    Exercise findById(Long id);

    Exercise save(Exercise exercise);
}
