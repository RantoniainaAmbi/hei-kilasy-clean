package hei.school.domain.valueobjects;

public record Phone(String value) {
    public Phone {
        if (value != null && !value.matches("^\\+?[0-9 ]+$")) {
            throw new IllegalArgumentException("Numero de telephone invalide");
        }
    }
}
