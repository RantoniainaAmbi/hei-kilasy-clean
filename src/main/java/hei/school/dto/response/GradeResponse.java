package hei.school.dto.response;

public class GradeResponse {

    private Long id;
    private Double rawPoints;
    private Double maxPoints;
    private Double grade;
    private boolean late;
    private String feedback;

    public GradeResponse() {
    }

    public GradeResponse(Long id, Double rawPoints, Double maxPoints, Double grade, boolean late, String feedback) {
        this.id = id;
        this.rawPoints = rawPoints;
        this.maxPoints = maxPoints;
        this.grade = grade;
        this.late = late;
        this.feedback = feedback;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Double getRawPoints() {
        return rawPoints;
    }

    public void setRawPoints(Double rawPoints) {
        this.rawPoints = rawPoints;
    }

    public Double getMaxPoints() {
        return maxPoints;
    }

    public void setMaxPoints(Double maxPoints) {
        this.maxPoints = maxPoints;
    }

    public Double getGrade() {
        return grade;
    }

    public void setGrade(Double grade) {
        this.grade = grade;
    }

    public boolean isLate() {
        return late;
    }

    public void setLate(boolean late) {
        this.late = late;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }
}
