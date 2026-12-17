package hei.school.dto.request;

import jakarta.validation.constraints.NotNull;

public class StartExerciseRequest {

    @NotNull
    private Long studentId;

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }
}
