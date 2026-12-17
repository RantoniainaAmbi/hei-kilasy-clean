package hei.school.dto.response;

public class StudentResponse {

    private Long id;
    private String reference;
    private String fullName;
    private String email;
    private String phone;
    private String cohort;

    public StudentResponse() {
    }

    public StudentResponse(Long id, String reference, String fullName, String email, String phone, String cohort) {
        this.id = id;
        this.reference = reference;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.cohort = cohort;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCohort() {
        return cohort;
    }

    public void setCohort(String cohort) {
        this.cohort = cohort;
    }
}
