package hei.school.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import hei.school.domain.Student;
import hei.school.domain.TranscriptLine;
import hei.school.domain.valueobjects.Email;
import hei.school.domain.valueobjects.Reference;
import hei.school.dto.response.TranscriptResponse;
import hei.school.repository.StudentRepository;
import hei.school.repository.SubmissionRepository;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;
    @Mock
    private SubmissionRepository submissionRepository;

    @InjectMocks
    private StudentService studentService;

    @Test
    void transcriptUnknownStudentReturnsNull() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());
        assertThat(studentService.transcript(99L)).isNull();
    }

    @Test
    void transcriptHappyPath() {
        Student student = new Student();
        student.setId(1L);
        student.setReference(new Reference("STD24001"));
        student.setFullName("Alice");
        student.setEmail(new Email("alice@etu.kilasy.test"));
        student.setCohort("L3-A");
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentRepository.findTranscript(1L)).thenReturn(List.of());
        TranscriptResponse resp = studentService.transcript(1L);
        assertThat(resp.getStudent()).isEqualTo("Alice");
        assertThat(resp.getReference()).isEqualTo("STD24001");
        assertThat(resp.getExercises()).isEmpty();
    }

    @Test
    void listStudents() {
        Student s = new Student();
        s.setId(1L);
        s.setReference(new Reference("STD24001"));
        s.setFullName("Alice");
        s.setEmail(new Email("alice@etu.kilasy.test"));
        s.setCohort("L3-A");
        when(studentRepository.findAll()).thenReturn(List.of(s));
        var list = studentService.listStudents();
        assertThat(list).hasSize(1);
        assertThat(list.get(0).getFullName()).isEqualTo("Alice");
    }

    @Test
    void exportGradesCsv() {
        hei.school.domain.ExportRow row = new hei.school.domain.ExportRow("STD24001", "Alice", "alice@etu.kilasy.test",
                "L3-A", "Tri a bulles", LocalDate.of(2026, 11, 10), LocalDateTime.of(2026, 11, 9, 18, 0), false, 16.0,
                20.0);
        when(submissionRepository.findExportRows()).thenReturn(List.of(row));
        String csv = studentService.exportGradesCsv();
        assertThat(csv).contains("STD24001;Alice;alice@etu.kilasy.test;L3-A;Tri a bulles");
        assertThat(csv).contains("16");
    }
}
