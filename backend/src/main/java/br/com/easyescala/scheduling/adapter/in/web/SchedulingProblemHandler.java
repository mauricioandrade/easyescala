package br.com.easyescala.scheduling.adapter.in.web;

import br.com.easyescala.scheduling.domain.ScheduleDataException;
import br.com.easyescala.shared.error.ProblemTypes;
import java.util.List;
import java.util.Map;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
class SchedulingProblemHandler {

    @ExceptionHandler(ScheduleDataException.class)
    ProblemDetail handleInvalidData(ScheduleDataException exception) {
        var status = HttpStatus.UNPROCESSABLE_CONTENT;
        var problem = ProblemDetail.forStatusAndDetail(status, exception.getMessage());
        problem.setType(ProblemTypes.of(exception.type()));
        problem.setTitle(status.getReasonPhrase());
        if (exception.field() != null) {
            var error = Map.of("field", exception.field(), "message", exception.getMessage());
            problem.setProperty("errors", List.of(error));
        }
        return problem;
    }
}
