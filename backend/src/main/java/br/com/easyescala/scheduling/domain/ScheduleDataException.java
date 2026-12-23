package br.com.easyescala.scheduling.domain;

/**
 * Schedule data that can never be valid, such as a shift that ends when it starts.
 */
public class ScheduleDataException extends RuntimeException {

    private final String type;
    private final String field;

    public ScheduleDataException(String type, String field, String message) {
        super(message);
        this.type = type;
        this.field = field;
    }

    public String type() {
        return type;
    }

    public String field() {
        return field;
    }
}
