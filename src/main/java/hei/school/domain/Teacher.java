package hei.school.domain;

import hei.school.domain.valueobjects.Email;
import hei.school.domain.valueobjects.Reference;

public class Teacher {

    private Long id;
    private Reference reference;
    private String fullName;
    private Email email;

    public Teacher() {
    }

    public Teacher(Long id, Reference reference, String fullName, Email email) {
        this.id = id;
        this.reference = reference;
        this.fullName = fullName;
        this.email = email;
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

    public boolean hasId() {
        return id != null;
    }
}
