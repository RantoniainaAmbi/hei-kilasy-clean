package hei.school.domain.valueobjects;

public record Reference(String value) {
    public Reference {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("La reference ne peut pas etre vide");
        }
    }
}
