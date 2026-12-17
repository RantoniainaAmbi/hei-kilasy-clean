package hei.school.domain;

import java.time.LocalDateTime;

public class Submission {

    private Long id;
    private Long exerciseId;
    private Long studentId;
    private String content;
    private String repoUrl;
    private LocalDateTime submittedAt;
    private Double rawPoints;
    private String feedback;
    private LocalDateTime gradedAt;

    public Submission() {
    }

    public Submission(Long id, Long exerciseId, Long studentId, String content, String repoUrl, LocalDateTime submittedAt, Double rawPoints, String feedback, LocalDateTime gradedAt) {
        this.id = id;
        this.exerciseId = exerciseId;
        this.studentId = studentId;
        this.content = content;
        this.repoUrl = repoUrl;
        this.submittedAt = submittedAt;
        this.rawPoints = rawPoints;
        this.feedback = feedback;
        this.gradedAt = gradedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getExerciseId() {
        return exerciseId;
    }

    public void setExerciseId(Long exerciseId) {
        this.exerciseId = exerciseId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getRepoUrl() {
        return repoUrl;
    }

    public void setRepoUrl(String repoUrl) {
        this.repoUrl = repoUrl;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public Double getRawPoints() {
        return rawPoints;
    }

    public void setRawPoints(Double rawPoints) {
        this.rawPoints = rawPoints;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public LocalDateTime getGradedAt() {
        return gradedAt;
    }

    public void setGradedAt(LocalDateTime gradedAt) {
        this.gradedAt = gradedAt;
    }

    public boolean hasContent() {
        return content != null && !content.isBlank();
    }

    public boolean hasRepoUrl() {
        return repoUrl != null && !repoUrl.isBlank();
    }

    public boolean isGraded() {
        return rawPoints != null;
    }
}
