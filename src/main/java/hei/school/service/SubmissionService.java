package hei.school.service;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import hei.school.domain.Exercise;
import hei.school.domain.Grade;
import hei.school.domain.Submission;
import hei.school.dto.request.GradeRequest;
import hei.school.dto.request.SubmitRequest;
import hei.school.dto.response.GradeResponse;
import hei.school.dto.response.SubmissionResponse;
import hei.school.exception.BusinessRuleViolationException;
import hei.school.exception.EntityNotFoundException;
import hei.school.repository.ExerciseRepository;
import hei.school.repository.StudentRepository;
import hei.school.repository.SubmissionRepository;
import hei.school.util.GradeCalculator;

@Service
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final ExerciseRepository exerciseRepository;
    private final StudentRepository studentRepository;
    private final NotificationService notificationService;

    public SubmissionService(SubmissionRepository submissionRepository, ExerciseRepository exerciseRepository,
            StudentRepository studentRepository, NotificationService notificationService) {
        this.submissionRepository = submissionRepository;
        this.exerciseRepository = exerciseRepository;
        this.studentRepository = studentRepository;
        this.notificationService = notificationService;
    }

    public SubmissionResponse submit(Long exerciseId, SubmitRequest request) {
        if (request.getStudentId() == null) {
            throw new BusinessRuleViolationException("studentId est obligatoire", 400);
        }
        String content = request.getContent();
        String repoUrl = request.getRepoUrl();
        if ((content == null || content.isBlank()) && (repoUrl == null || repoUrl.isBlank())) {
            throw new BusinessRuleViolationException("Il faut du code ou un lien vers un depot GitHub", 400);
        }
        if (repoUrl != null && !repoUrl.isBlank() && !repoUrl.startsWith("https://github.com/")) {
            throw new BusinessRuleViolationException("Le lien doit pointer vers GitHub", 400);
        }
        Exercise exercise = exerciseRepository.findById(exerciseId);
        if (exercise == null) {
            throw new EntityNotFoundException("Exercice introuvable");
        }
        if (studentRepository.findById(request.getStudentId()).isEmpty()) {
            throw new EntityNotFoundException("Etudiant introuvable");
        }
        if (submissionRepository.existsByExerciseAndStudent(exerciseId, request.getStudentId())) {
            throw new BusinessRuleViolationException("Cet etudiant a deja soumis cet exercice", 409);
        }
        LocalDateTime now = LocalDateTime.now();
        if (exercise.isTimed()) {
            var started = submissionRepository.findStartedAt(exerciseId, request.getStudentId());
            if (started.isEmpty()) {
                throw new BusinessRuleViolationException(
                        "Cet exercice est minuté : demarrez-le avec POST /exercises/" + exerciseId
                                + "/start avant de soumettre", 422);
            }
            if (now.isAfter(started.get().plusMinutes(exercise.getDurationMinutes()))) {
                throw new BusinessRuleViolationException(
                        "Temps ecoule : l'exercice durait " + exercise.getDurationMinutes()
                                + " minutes et a ete demarre a " + started.get(), 422);
            }
        }
        boolean late = exercise.isLate(now);
        Submission submission = new Submission();
        submission.setExerciseId(exerciseId);
        submission.setStudentId(request.getStudentId());
        submission.setContent(content);
        submission.setRepoUrl(repoUrl);
        submission.setSubmittedAt(now);
        Submission saved = submissionRepository.save(submission);
        SubmissionResponse response = new SubmissionResponse();
        response.setId(saved.getId());
        response.setExerciseId(saved.getExerciseId());
        response.setStudentId(saved.getStudentId());
        response.setExercise(exercise.getTitle());
        response.setContent(saved.getContent());
        response.setRepoUrl(saved.getRepoUrl());
        response.setSubmittedAt(saved.getSubmittedAt());
        response.setLate(late);
        response.setMessage(late ? "Soumission enregistree, mais en retard" : "Soumission enregistree");
        return response;
    }

    public SubmissionResponse getSubmission(Long id) {
        Submission submission = submissionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Soumission introuvable"));
        Exercise exercise = exerciseRepository.findById(submission.getExerciseId());
        if (exercise == null) {
            throw new EntityNotFoundException("Exercice introuvable");
        }
        SubmissionResponse response = new SubmissionResponse();
        response.setId(submission.getId());
        response.setExerciseId(submission.getExerciseId());
        response.setStudentId(submission.getStudentId());
        response.setExercise(exercise.getTitle());
        response.setContent(submission.getContent());
        response.setRepoUrl(submission.getRepoUrl());
        response.setSubmittedAt(submission.getSubmittedAt());
        response.setLate(exercise.isLate(submission.getSubmittedAt()));
        response.setMessage(null);
        if (submission.getRawPoints() != null) {
            double max = exercise.getMaxPoints();
            Grade grade = GradeCalculator.compute(submission.getRawPoints(), max, exercise.getDeadline(),
                    submission.getSubmittedAt());
            response.setRawPoints(submission.getRawPoints());
            response.setGrade(grade.value());
            response.setFeedback(submission.getFeedback());
        }
        return response;
    }
}
