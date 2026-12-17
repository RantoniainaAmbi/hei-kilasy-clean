package hei.school.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import hei.school.domain.Exercise;
import hei.school.domain.Student;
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

@Service
public class ExerciseService {

    private final ExerciseRepository exerciseRepository;
    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;
    private final SubmissionRepository submissionRepository;

    public ExerciseService(ExerciseRepository exerciseRepository, TeacherRepository teacherRepository,
            StudentRepository studentRepository, SubmissionRepository submissionRepository) {
        this.exerciseRepository = exerciseRepository;
        this.teacherRepository = teacherRepository;
        this.studentRepository = studentRepository;
        this.submissionRepository = submissionRepository;
    }

    public List<ExerciseResponse> list() {
        return exerciseRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public ExerciseResponse get(Long id) {
        Exercise exercise = exerciseRepository.findById(id);
        if (exercise == null) {
            throw new EntityNotFoundException("Exercice introuvable");
        }
        return toResponse(exercise);
    }

    public ExerciseResponse create(CreateExerciseRequest request) {
        String title = request.getTitle();
        if (title == null || title.trim().isEmpty()) {
            throw new BusinessRuleViolationException("Le titre est obligatoire", 400);
        }
        if (request.getDeadline() == null && request.getDurationMinutes() == null) {
            throw new BusinessRuleViolationException(
                    "Il faut une echeance (format AAAA-MM-JJ), une duree en minutes, ou les deux", 400);
        }
        LocalDate deadline = request.getDeadline();
        if (deadline != null && deadline.isBefore(LocalDate.now())) {
            throw new BusinessRuleViolationException("L'echeance doit etre dans le futur", 400);
        }
        Integer durationMinutes = request.getDurationMinutes();
        if (durationMinutes != null && durationMinutes <= 0) {
            throw new BusinessRuleViolationException("La duree doit etre positive", 400);
        }
        double maxPoints = request.getMaxPoints() == null ? 20 : request.getMaxPoints();
        if (maxPoints <= 0) {
            throw new BusinessRuleViolationException("Le barème doit etre positif", 400);
        }
        long teacherId = request.getTeacherId() == null ? 1 : request.getTeacherId();
        if (teacherRepository.findById(teacherId).isEmpty()) {
            throw new EntityNotFoundException("Enseignant introuvable");
        }
        Exercise exercise = new Exercise();
        exercise.setTeacherId(teacherId);
        exercise.setTitle(title);
        exercise.setDescription(request.getDescription());
        exercise.setMaxPoints(maxPoints);
        exercise.setDeadline(deadline);
        exercise.setDurationMinutes(durationMinutes);
        Exercise saved = exerciseRepository.save(exercise);
        return toResponse(saved);
    }

    public StartExerciseResponse start(Long id, StartExerciseRequest request) {
        if (request.getStudentId() == null) {
            throw new BusinessRuleViolationException("studentId est obligatoire", 400);
        }
        Exercise exercise = exerciseRepository.findById(id);
        if (exercise == null) {
            throw new EntityNotFoundException("Exercice introuvable");
        }
        if (!exercise.isTimed()) {
            throw new BusinessRuleViolationException("Cet exercice n'est pas minuté", 400);
        }
        Long studentId = request.getStudentId();
        if (studentRepository.findById(studentId).isEmpty()) {
            throw new EntityNotFoundException("Etudiant introuvable");
        }
        LocalDateTime startedAt;
        boolean created;
        var startOpt = submissionRepository.findStartedAt(id, studentId);
        if (startOpt.isEmpty()) {
            startedAt = LocalDateTime.now();
            submissionRepository.saveStart(id, studentId, startedAt);
            created = true;
        } else {
            startedAt = startOpt.get();
            created = false;
        }
        return new StartExerciseResponse(id, studentId, startedAt, exercise.getDurationMinutes(),
                startedAt.plusMinutes(exercise.getDurationMinutes()), created);
    }

    private ExerciseResponse toResponse(Exercise exercise) {
        return new ExerciseResponse(exercise.getId(), exercise.getTeacherId(), exercise.getTitle(),
                exercise.getDescription(), exercise.getMaxPoints(), exercise.getDeadline(), exercise.getDurationMinutes());
    }
}
