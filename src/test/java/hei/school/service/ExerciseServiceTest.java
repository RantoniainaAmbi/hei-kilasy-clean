package hei.school.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import hei.school.domain.Exercise;
import hei.school.domain.Teacher;
import hei.school.domain.valueobjects.Email;
import hei.school.domain.valueobjects.Reference;
import hei.school.dto.request.CreateExerciseRequest;
import hei.school.dto.request.StartExerciseRequest;
import hei.school.dto.response.ExerciseResponse;
import hei.school.dto.response.StartExerciseResponse;
import hei.school.exception.BusinessRuleViolationException;
import hei.school.exception.EntityNotFoundException;
import hei.school.repository.ExerciseRepository;
import hei.school.repository.StudentRepository;
import hei.school.repository.SubmissionRepository;
import hei.school.repository.TeacherRepository;

@ExtendWith(MockitoExtension.class)
class ExerciseServiceTest {

    @Mock
    private ExerciseRepository exerciseRepository;
    @Mock
    private TeacherRepository teacherRepository;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private SubmissionRepository submissionRepository;

    @InjectMocks
    private ExerciseService exerciseService;

    @Test
    void list() {
        Exercise e = new Exercise();
        e.setId(1L);
        e.setTitle("Tri a bulles");
        when(exerciseRepository.findAll()).thenReturn(List.of(e));
        List<ExerciseResponse> responses = exerciseService.list();
        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getTitle()).isEqualTo("Tri a bulles");
    }

    @Test
    void getNotFound() {
        when(exerciseRepository.findById(99L)).thenReturn(null);
        assertThatThrownBy(() -> exerciseService.get(99L)).isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void createMissingTitleThrows() {
        CreateExerciseRequest request = new CreateExerciseRequest();
        request.setMaxPoints(20.0);
        assertThatThrownBy(() -> exerciseService.create(request)).isInstanceOf(BusinessRuleViolationException.class);
    }

    @Test
    void createHappyPath() {
        CreateExerciseRequest request = new CreateExerciseRequest();
        request.setTitle("Tri a bulles");
        request.setMaxPoints(20.0);
        request.setDeadline(LocalDate.of(2027, 1, 15));
        Teacher teacher = new Teacher();
        teacher.setId(1L);
        teacher.setReference(new Reference("TCR001"));
        teacher.setFullName("Marie");
        teacher.setEmail(new Email("marie@kilasy.test"));
        when(teacherRepository.findById(1L)).thenReturn(Optional.of(teacher));
        var saved = new Exercise();
        saved.setId(9L);
        saved.setTitle("Tri a bulles");
        saved.setMaxPoints(20.0);
        saved.setDeadline(LocalDate.of(2027, 1, 15));
        when(exerciseRepository.save(any())).thenReturn(saved);
        ExerciseResponse resp = exerciseService.create(request);
        assertThat(resp.getId()).isEqualTo(9L);
        assertThat(resp.getTitle()).isEqualTo("Tri a bulles");
    }

    @Test
    void startNotTimedThrows() {
        StartExerciseRequest request = new StartExerciseRequest();
        request.setStudentId(2L);
        Exercise exercise = new Exercise();
        exercise.setId(1L);
        exercise.setDurationMinutes(null);
        when(exerciseRepository.findById(1L)).thenReturn(exercise);
        assertThatThrownBy(() -> exerciseService.start(1L, request)).isInstanceOf(BusinessRuleViolationException.class);
    }

    @Test
    void startHappyPathCreates() {
        StartExerciseRequest request = new StartExerciseRequest();
        request.setStudentId(2L);
        Exercise exercise = new Exercise();
        exercise.setId(1L);
        exercise.setDurationMinutes(60);
        when(exerciseRepository.findById(1L)).thenReturn(exercise);
        when(studentRepository.findById(2L)).thenReturn(Optional.of(new hei.school.domain.Student()));
        when(submissionRepository.findStartedAt(1L, 2L)).thenReturn(Optional.empty());
        StartExerciseResponse resp = exerciseService.start(1L, request);
        assertThat(resp.isCreated()).isTrue();
        assertThat(resp.getDurationMinutes()).isEqualTo(60);
        verify(submissionRepository).saveStart(1L, 2L, resp.getStartedAt());
    }
}
