package hei.school.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class TranscriptLineResponse {

    private String exercise;
    private LocalDate deadline;
    private Integer durationMinutes;
    private String status;
    private LocalDateTime submittedAt;
    private boolean late;
    private Long timeUsedMinutes;
    private Double grade;
    private String feedback;

    public TranscriptLineResponse() {
    }

    public String getExercise() {
        return exercise;
    }

    public void setExercise(String exercise) {
        this.exercise = exercise;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public boolean isLate() {
        return late;
    }

    public void setLate(boolean late) {
        this.late = late;
    }

    public Long getTimeUsedMinutes() {
        return timeUsedMinutes;
    }

    public void setTimeUsedMinutes(Long timeUsedMinutes) {
        this.timeUsedMinutes = timeUsedMinutes;
    }

    public Double getGrade() {
        return grade;
    }

    public void setGrade(Double grade) {
        this.grade = grade;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }
}
