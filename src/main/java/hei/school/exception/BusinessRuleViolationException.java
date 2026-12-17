package hei.school.exception;

public class BusinessRuleViolationException extends RuntimeException {

    private final int status;

    public BusinessRuleViolationException(String message, int status) {
        super(message);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
