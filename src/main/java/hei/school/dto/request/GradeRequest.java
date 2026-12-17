package hei.school.dto.request;

import jakarta.validation.constraints.NotNull;

public class GradeRequest {

    @NotNull
    private Double points;
    private String feedback;

    public Double getPoints() {
        return points;
    }

    public void setPoints(Double points) {
        this.points = points;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }
}
