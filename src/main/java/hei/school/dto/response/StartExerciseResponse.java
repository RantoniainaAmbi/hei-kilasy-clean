package hei.school.dto.response;

import java.time.LocalDateTime;

public class StartExerciseResponse {

    private Long exerciseId;
    private Long studentId;
    private LocalDateTime startedAt;
    private Integer durationMinutes;
    private LocalDateTime endsAt;
    private boolean created;

    public StartExerciseResponse() {
    }

    public StartExerciseResponse(Long exerciseId, Long studentId, LocalDateTime startedAt, Integer durationMinutes, LocalDateTime endsAt, boolean created) {
        this.exerciseId = exerciseId;
        this.studentId = studentId;
        this.startedAt = startedAt;
        this.durationMinutes = durationMinutes;
        this.endsAt = endsAt;
        this.created = created;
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

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public LocalDateTime getEndsAt() {
        return endsAt;
    }

    public void setEndsAt(LocalDateTime endsAt) {
        this.endsAt = endsAt;
    }

    public boolean isCreated() {
        return created;
    }

    public void setCreated(boolean created) {
        this.created = created;
    }
}
