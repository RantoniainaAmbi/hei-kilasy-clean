package hei.school.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import hei.school.domain.Student;
import hei.school.domain.TranscriptLine;
import hei.school.domain.ExportRow;
import hei.school.dto.response.StudentResponse;
import hei.school.dto.response.TranscriptLineResponse;
import hei.school.dto.response.TranscriptResponse;
import hei.school.repository.StudentRepository;
import hei.school.repository.SubmissionRepository;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final SubmissionRepository submissionRepository;

    public StudentService(StudentRepository studentRepository, SubmissionRepository submissionRepository) {
        this.studentRepository = studentRepository;
        this.submissionRepository = submissionRepository;
    }

    public List<StudentResponse> listStudents() {
        return studentRepository.findAll().stream()
                .map(s -> new StudentResponse(s.getId(), s.getReference().value(), s.getFullName(),
                        s.getEmail().value(), s.getPhone() == null ? null : s.getPhone().value(), s.getCohort()))
                .collect(Collectors.toList());
    }

    public String exportGradesCsv() {
        List<ExportRow> rows = submissionRepository.findExportRows();
        StringBuilder csv = new StringBuilder();
        csv.append("reference;etudiant;email;promotion;exercice;echeance;soumis_le;en_retard;note_sur_20\n");
        for (ExportRow row : rows) {
            String note = "";
            if (row.rawPoints() != null) {
                double n = row.rawPoints() / row.maxPoints() * 20;
                java.time.LocalDate deadline = row.deadline();
                java.time.LocalDateTime submittedAt = row.submittedAt();
                long minutesLate = deadline == null ? 0
                        : Duration.between(deadline.plusDays(1).atStartOfDay(), submittedAt).toMinutes();
                long daysLate = minutesLate <= 0 ? 0 : (minutesLate + 1439) / 1440;
                n = n * (1 - Math.min(daysLate * 0.10, 0.50));
                n = Math.floor(n * 10) / 10;
                note = String.valueOf(n).replace('.', ',');
            }
            csv.append(row.reference()).append(';')
                    .append(row.fullName()).append(';')
                    .append(row.email()).append(';')
                    .append(row.cohort()).append(';')
                    .append(row.title()).append(';')
                    .append(row.deadline() == null ? "" : row.deadline()).append(';')
                    .append(row.submittedAt()).append(';')
                    .append(row.late() ? "oui" : "non").append(';')
                    .append(note).append('\n');
        }
        return csv.toString();
    }

    public TranscriptResponse transcript(Long studentId) {
        var student = studentRepository.findById(studentId);
        if (student.isEmpty()) {
            return null;
        }
        List<TranscriptLine> lines = studentRepository.findTranscript(studentId);
        List<TranscriptLineResponse> responses = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        int graded = 0;
        for (TranscriptLine line : lines) {
            TranscriptLineResponse response = new TranscriptLineResponse();
            response.setExercise(line.exercise());
            response.setDeadline(line.deadline());
            response.setDurationMinutes(line.durationMinutes());
            LocalDate deadline = line.deadline();
            if (line.submissionId() == null) {
                if (deadline != null && deadline.isBefore(LocalDate.now())) {
                    response.setStatus("NON RENDU");
                } else {
                    response.setStatus("A RENDRE");
                }
                response.setGrade(null);
            } else {
                LocalDateTime submittedAt = line.submittedAt();
                response.setSubmittedAt(submittedAt);
                response.setLate(deadline != null && submittedAt.toLocalDate().isAfter(deadline));
                if (line.durationMinutes() != null && line.startedAt() != null) {
                    response.setTimeUsedMinutes(Duration.between(line.startedAt(), submittedAt).toMinutes());
                }
                if (line.rawPoints() == null) {
                    response.setStatus("EN ATTENTE DE CORRECTION");
                    response.setGrade(null);
                } else {
                    long minutesLate = deadline == null ? 0
                            : Duration.between(deadline.plusDays(1).atStartOfDay(), submittedAt).toMinutes();
                    long daysLate = minutesLate <= 0 ? 0 : (minutesLate + 1439) / 1440;
                    BigDecimal raw = BigDecimal.valueOf(line.rawPoints());
                    BigDecimal max = BigDecimal.valueOf(line.maxPoints());
                    BigDecimal penalty = BigDecimal.valueOf(Math.min(daysLate, 5)).multiply(new BigDecimal("0.1"));
                    BigDecimal grade = raw.multiply(new BigDecimal("20")).divide(max, 1, RoundingMode.HALF_UP)
                            .multiply(BigDecimal.ONE.subtract(penalty)).setScale(1, RoundingMode.HALF_UP);
                    response.setStatus("CORRIGE");
                    response.setGrade(grade.doubleValue());
                    response.setFeedback(line.feedback());
                    total = total.add(grade);
                    graded++;
                }
            }
            responses.add(response);
        }
        TranscriptResponse report = new TranscriptResponse();
        report.setReference(student.get().getReference().value());
        report.setStudent(student.get().getFullName());
        report.setEmail(student.get().getEmail().value());
        report.setCohort(student.get().getCohort());
        report.setExercises(responses);
        report.setAverage(graded == 0 ? null : total.divide(new BigDecimal(graded), 2, RoundingMode.HALF_UP).doubleValue());
        return report;
    }
}
