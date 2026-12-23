package br.com.easyescala.shared.error;

import java.util.Map;
import org.springframework.http.HttpStatus;

public class BusinessException extends RuntimeException {

    private final HttpStatus status;
    private final String type;
    private final Map<String, Object> properties;

    public BusinessException(HttpStatus status, String type, String message) {
        this(status, type, message, Map.of());
    }

    public BusinessException(HttpStatus status, String type, String message, Map<String, Object> properties) {
        super(message);
        this.status = status;
        this.type = type;
        this.properties = Map.copyOf(properties);
    }

    public HttpStatus status() {
        return status;
    }

    public String type() {
        return type;
    }

    public Map<String, Object> properties() {
        return properties;
    }
}
