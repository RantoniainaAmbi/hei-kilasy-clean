package hei.school.dto.response;

import java.time.LocalDate;
import java.util.List;

public class TranscriptResponse {

    private String reference;
    private String student;
    private String email;
    private String cohort;
    private List<TranscriptLineResponse> exercises;
    private Double average;

    public TranscriptResponse() {
    }

    public TranscriptResponse(String reference, String student, String email, String cohort, List<TranscriptLineResponse> exercises, Double average) {
        this.reference = reference;
        this.student = student;
        this.email = email;
        this.cohort = cohort;
        this.exercises = exercises;
        this.average = average;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public String getStudent() {
        return student;
    }

    public void setStudent(String student) {
        this.student = student;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCohort() {
        return cohort;
    }

    public void setCohort(String cohort) {
        this.cohort = cohort;
    }

    public List<TranscriptLineResponse> getExercises() {
        return exercises;
    }

    public void setExercises(List<TranscriptLineResponse> exercises) {
        this.exercises = exercises;
    }

    public Double getAverage() {
        return average;
    }

    public void setAverage(Double average) {
        this.average = average;
    }
}
