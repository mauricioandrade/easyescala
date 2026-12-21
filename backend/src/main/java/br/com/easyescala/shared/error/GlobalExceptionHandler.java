package br.com.easyescala.shared.error;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final String VALIDATION_TYPE = "validation-error";
    private static final String VALIDATION_DETAIL = "Alguns campos estão inválidos.";
    private static final String INTERNAL_TYPE = "internal-error";
    private static final String INTERNAL_DETAIL = "Ocorreu um erro inesperado. Tente novamente em instantes.";
    private static final String ERRORS_PROPERTY = "errors";
    private static final String STALE_TYPE = "stale-version";
    private static final String STALE_DETAIL =
            "Os dados mudaram desde que você abriu esta tela. Recarregue e tente de novo.";
    private static final String CONFLICT_TYPE = "conflict";
    private static final String CONFLICT_DETAIL =
            "Outra alteração acabou de usar estes dados. Recarregue e tente de novo.";
    private static final String SORT_TYPE = "invalid-sort";
    private static final String SORT_DETAIL = "Não é possível ordenar por esse campo.";
    private static final String UNIQUE_VIOLATION = "23505";

    @ExceptionHandler(BusinessException.class)
    ProblemDetail handleBusiness(BusinessException exception) {
        return problem(exception.status(), exception.type(), exception.getMessage());
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    ProblemDetail handleStale(OptimisticLockingFailureException exception) {
        return problem(HttpStatus.PRECONDITION_FAILED, STALE_TYPE, STALE_DETAIL);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail handleIntegrity(DataIntegrityViolationException exception) {
        if (isUniqueViolation(exception)) {
            return problem(HttpStatus.CONFLICT, CONFLICT_TYPE, CONFLICT_DETAIL);
        }
        return handleUnexpected(exception);
    }

    @ExceptionHandler(PropertyReferenceException.class)
    ProblemDetail handleUnknownSort(PropertyReferenceException exception) {
        return problem(HttpStatus.BAD_REQUEST, SORT_TYPE, SORT_DETAIL);
    }

    @ExceptionHandler(Exception.class)
    ProblemDetail handleUnexpected(Exception exception) {
        log.error("Unexpected error", exception);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, INTERNAL_TYPE, INTERNAL_DETAIL);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException exception,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        var problem = problem(HttpStatus.BAD_REQUEST, VALIDATION_TYPE, VALIDATION_DETAIL);
        problem.setProperty(ERRORS_PROPERTY, fieldErrors(exception.getBindingResult().getFieldErrors()));
        return ResponseEntity.badRequest().body(problem);
    }

    private static List<Map<String, String>> fieldErrors(List<FieldError> errors) {
        return errors.stream()
                .map(error -> Map.of("field", error.getField(), "message", String.valueOf(error.getDefaultMessage())))
                .toList();
    }

    private static boolean isUniqueViolation(Throwable exception) {
        for (var cause = exception; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sql && UNIQUE_VIOLATION.equals(sql.getSQLState())) {
                return true;
            }
        }
        return false;
    }

    private static ProblemDetail problem(HttpStatus status, String type, String detail) {
        var problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setType(ProblemTypes.of(type));
        problem.setTitle(status.getReasonPhrase());
        return problem;
    }
}
