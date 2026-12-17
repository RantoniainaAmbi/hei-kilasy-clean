package hei.school.dto.response;

import java.time.LocalDate;

public class ExerciseResponse {

    private Long id;
    private Long teacherId;
    private String title;
    private String description;
    private Double maxPoints;
    private LocalDate deadline;
    private Integer durationMinutes;

    public ExerciseResponse() {
    }

    public ExerciseResponse(Long id, Long teacherId, String title, String description, Double maxPoints, LocalDate deadline, Integer durationMinutes) {
        this.id = id;
        this.teacherId = teacherId;
        this.title = title;
        this.description = description;
        this.maxPoints = maxPoints;
        this.deadline = deadline;
        this.durationMinutes = durationMinutes;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getMaxPoints() {
        return maxPoints;
    }

    public void setMaxPoints(Double maxPoints) {
        this.maxPoints = maxPoints;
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
}
