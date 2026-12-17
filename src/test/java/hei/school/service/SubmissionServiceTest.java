package hei.school.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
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
import hei.school.dto.request.SubmitRequest;
import hei.school.dto.response.SubmissionResponse;
import hei.school.exception.BusinessRuleViolationException;
import hei.school.exception.EntityNotFoundException;
import hei.school.repository.ExerciseRepository;
import hei.school.repository.StudentRepository;
import hei.school.repository.SubmissionRepository;

@ExtendWith(MockitoExtension.class)
class SubmissionServiceTest {

    @Mock
    private SubmissionRepository submissionRepository;
    @Mock
    private ExerciseRepository exerciseRepository;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private SubmissionService submissionService;

    @Test
    void happyPath() {
        SubmitRequest request = new SubmitRequest();
        request.setStudentId(2L);
        request.setContent("public class X {}");

        Exercise exercise = new Exercise();
        exercise.setId(1L);
        exercise.setTitle("Tri a bulles");
        exercise.setMaxPoints(20.0);
        exercise.setDeadline(LocalDate.now().plusDays(10));
        exercise.setDurationMinutes(null);

        when(exerciseRepository.findById(1L)).thenReturn(exercise);
        when(studentRepository.findById(2L)).thenReturn(Optional.of(new hei.school.domain.Student()));
        when(submissionRepository.existsByExerciseAndStudent(1L, 2L)).thenReturn(false);
        var saved = new hei.school.domain.Submission();
        saved.setId(7L);
        saved.setExerciseId(1L);
        saved.setStudentId(2L);
        saved.setSubmittedAt(LocalDateTime.of(2026, 11, 9, 18, 0));
        saved.setContent("public class X {}");
        when(submissionRepository.save(any())).thenReturn(saved);

        SubmissionResponse resp = submissionService.submit(1L, request);

        assertThat(resp.getId()).isEqualTo(7L);
        assertThat(resp.getExercise()).isEqualTo("Tri a bulles");
        assertThat(resp.isLate()).isFalse();
        assertThat(resp.getMessage()).isEqualTo("Soumission enregistree");
        verify(submissionRepository).save(any());
    }

    @Test
    void missingStudentIdThrows() {
        SubmitRequest request = new SubmitRequest();
        request.setContent("code");
        assertThatThrownBy(() -> submissionService.submit(1L, request)).isInstanceOf(BusinessRuleViolationException.class);
    }

    @Test
    void noContentAndNoRepoThrows() {
        SubmitRequest request = new SubmitRequest();
        request.setStudentId(2L);
        assertThatThrownBy(() -> submissionService.submit(1L, request)).isInstanceOf(BusinessRuleViolationException.class);
    }

    @Test
    void unknownExerciseThrows() {
        SubmitRequest request = new SubmitRequest();
        request.setStudentId(2L);
        request.setContent("code");
        when(exerciseRepository.findById(1L)).thenReturn(null);
        assertThatThrownBy(() -> submissionService.submit(1L, request)).isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void alreadySubmittedThrows() {
        SubmitRequest request = new SubmitRequest();
        request.setStudentId(2L);
        request.setContent("code");
        Exercise exercise = new Exercise();
        exercise.setId(1L);
        exercise.setDurationMinutes(null);
        when(exerciseRepository.findById(1L)).thenReturn(exercise);
        when(studentRepository.findById(2L)).thenReturn(Optional.of(new hei.school.domain.Student()));
        when(submissionRepository.existsByExerciseAndStudent(1L, 2L)).thenReturn(true);
        assertThatThrownBy(() -> submissionService.submit(1L, request)).isInstanceOf(BusinessRuleViolationException.class);
        verify(submissionRepository, never()).save(any());
    }
}
