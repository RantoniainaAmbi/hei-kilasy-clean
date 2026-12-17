package hei.school.domain;

import hei.school.domain.valueobjects.Email;
import hei.school.domain.valueobjects.Phone;
import hei.school.domain.valueobjects.Reference;

public class Student {

    private Long id;
    private Reference reference;
    private String fullName;
    private Email email;
    private Phone phone;
    private String cohort;

    public Student() {
    }

    public Student(Long id, Reference reference, String fullName, Email email, Phone phone, String cohort) {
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

    public Reference getReference() {
        return reference;
    }

    public void setReference(Reference reference) {
        this.reference = reference;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public Email getEmail() {
        return email;
    }

    public void setEmail(Email email) {
        this.email = email;
    }

    public Phone getPhone() {
        return phone;
    }

    public void setPhone(Phone phone) {
        this.phone = phone;
    }

    public String getCohort() {
        return cohort;
    }

    public void setCohort(String cohort) {
        this.cohort = cohort;
    }

    public boolean hasId() {
        return id != null;
    }
}
