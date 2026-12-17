package hei.school.repository;

import hei.school.domain.Student;
import hei.school.domain.TranscriptLine;
import java.util.List;
import java.util.Optional;

public interface StudentRepository {

    List<Student> findAll();

    Optional<Student> findById(Long id);

    List<TranscriptLine> findTranscript(Long studentId);
}
