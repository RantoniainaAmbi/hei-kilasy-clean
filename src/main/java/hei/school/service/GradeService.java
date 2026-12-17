package hei.school.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import hei.school.domain.Grade;
import hei.school.domain.Student;
import hei.school.domain.Submission;
import hei.school.dto.request.GradeRequest;
import hei.school.dto.response.GradeResponse;
import hei.school.exception.BusinessRuleViolationException;
import hei.school.exception.EntityNotFoundException;
import hei.school.repository.ExerciseRepository;
import hei.school.repository.StudentRepository;
import hei.school.repository.SubmissionRepository;
import hei.school.util.GradeCalculator;

@Service
public class GradeService {

    private final SubmissionRepository submissionRepository;
    private final ExerciseRepository exerciseRepository;
    private final StudentRepository studentRepository;
    private final NotificationService notificationService;

    public GradeService(SubmissionRepository submissionRepository, ExerciseRepository exerciseRepository,
            StudentRepository studentRepository, NotificationService notificationService) {
        this.submissionRepository = submissionRepository;
        this.exerciseRepository = exerciseRepository;
        this.studentRepository = studentRepository;
        this.notificationService = notificationService;
    }

    public GradeResponse grade(Long id, GradeRequest request) {
        if (request.getPoints() == null) {
            throw new BusinessRuleViolationException("points est obligatoire", 400);
        }
        double points = request.getPoints();
        String feedback = request.getFeedback();
        Submission submission = submissionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Soumission introuvable"));
        var exercise = exerciseRepository.findById(submission.getExerciseId());
        if (exercise == null) {
            throw new EntityNotFoundException("Exercice introuvable");
        }
        double max = exercise.getMaxPoints();
        if (points < 0 || points > max) {
            throw new BusinessRuleViolationException("Les points doivent etre entre 0 et " + max, 400);
        }
        submissionRepository.recordGrade(id, points, feedback);
        boolean late = exercise.isLate(submission.getSubmittedAt());
        Grade grade = GradeCalculator.compute(points, max, exercise.getDeadline(),
                submission.getSubmittedAt());
        Student student = studentRepository.findById(submission.getStudentId()).orElse(null);
        String firstName = student == null ? "etudiant" : student.getFullName().split(" ")[0];
        String title = exercise.getTitle();
        String email = student == null ? "email@kilasy.test" : student.getEmail().value();
        String phone = student == null ? "+0000000000" : (student.getPhone() == null ? "+0000000000" : student.getPhone().value());
        notificationService.sendGradeEmail(email, firstName, title, grade.value(), feedback);
        notificationService.sendGradeSms(phone, title, grade.value());
        return new GradeResponse(id, grade.rawPoints(), max, grade.value(), late, feedback);
    }
}
