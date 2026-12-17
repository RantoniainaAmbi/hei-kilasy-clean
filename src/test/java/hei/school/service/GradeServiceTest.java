package hei.school.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import hei.school.domain.Exercise;
import hei.school.domain.Student;
import hei.school.domain.Submission;
import hei.school.domain.valueobjects.Email;
import hei.school.domain.valueobjects.Phone;
import hei.school.dto.request.GradeRequest;
import hei.school.dto.response.GradeResponse;
import hei.school.exception.BusinessRuleViolationException;
import hei.school.exception.EntityNotFoundException;
import hei.school.repository.ExerciseRepository;
import hei.school.repository.StudentRepository;
import hei.school.repository.SubmissionRepository;

@ExtendWith(MockitoExtension.class)
class GradeServiceTest {

    @Mock
    private SubmissionRepository submissionRepository;
    @Mock
    private ExerciseRepository exerciseRepository;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private GradeService gradeService;

    @Test
    void gradesSubmissionAndNotifies() {
        Submission submission = new Submission();
        submission.setId(1L);
        submission.setExerciseId(10L);
        submission.setStudentId(5L);
        submission.setSubmittedAt(LocalDateTime.of(2026, 11, 9, 18, 0));

        Exercise exercise = new Exercise();
        exercise.setId(10L);
        exercise.setTitle("Bubble sort");
        exercise.setMaxPoints(20.0);
        exercise.setDeadline(LocalDate.of(2026, 11, 10));

        Student student = new Student();
        student.setId(5L);
        student.setFullName("Alice Smith");
        student.setEmail(new Email("alice@etu.kilasy.test"));
        student.setPhone(new Phone("+261 34 00 000 01"));

        when(submissionRepository.findById(1L)).thenReturn(Optional.of(submission));
        when(exerciseRepository.findById(10L)).thenReturn(exercise);
        when(studentRepository.findById(5L)).thenReturn(Optional.of(student));

        GradeRequest request = new GradeRequest();
        request.setPoints(15.0);
        request.setFeedback("Bien");
        GradeResponse resp = gradeService.grade(1L, request);

        verify(submissionRepository).recordGrade(eq(1L), eq(15.0), eq("Bien"));
        verify(notificationService).sendGradeEmail(eq("alice@etu.kilasy.test"), eq("Alice"), eq("Bubble sort"), anyDouble(),
                eq("Bien"));
        verify(notificationService).sendGradeSms(eq("+261 34 00 000 01"), eq("Bubble sort"), anyDouble());

        assertThat(resp.getId()).isEqualTo(1L);
        assertThat(resp.getRawPoints()).isEqualTo(15.0);
        assertThat(resp.getMaxPoints()).isEqualTo(20.0);
        assertThat(resp.getGrade()).isEqualTo(15.0);
        assertThat(resp.isLate()).isFalse();
        assertThat(resp.getFeedback()).isEqualTo("Bien");
    }

    @Test
    void unknownSubmissionThrows() {
        when(submissionRepository.findById(99L)).thenReturn(Optional.empty());
        GradeRequest request = new GradeRequest();
        request.setPoints(10.0);
        assertThatThrownBy(() -> gradeService.grade(99L, request)).isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void pointsOutOfRangeThrows() {
        Submission submission = new Submission();
        submission.setId(1L);
        submission.setExerciseId(10L);
        submission.setStudentId(5L);
        submission.setSubmittedAt(LocalDateTime.now());
        Exercise exercise = new Exercise();
        exercise.setId(10L);
        exercise.setMaxPoints(20.0);
        when(submissionRepository.findById(1L)).thenReturn(Optional.of(submission));
        when(exerciseRepository.findById(10L)).thenReturn(exercise);
        GradeRequest request = new GradeRequest();
        request.setPoints(25.0);
        assertThatThrownBy(() -> gradeService.grade(1L, request)).isInstanceOf(BusinessRuleViolationException.class);
        verify(notificationService, never()).sendGradeEmail(anyString(), anyString(), anyString(), anyDouble(), anyString());
    }
}
