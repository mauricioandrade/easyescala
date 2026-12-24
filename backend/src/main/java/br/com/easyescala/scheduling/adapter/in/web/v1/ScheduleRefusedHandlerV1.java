package br.com.easyescala.scheduling.adapter.in.web.v1;

import br.com.easyescala.scheduling.application.port.in.ScheduleRefusedException;
import br.com.easyescala.shared.error.ProblemTypes;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
class ScheduleRefusedHandlerV1 {

    @ExceptionHandler(ScheduleRefusedException.class)
    ProblemDetail handleRefused(ScheduleRefusedException exception) {
        var refusal = switch (exception.reason()) {
            case BLOCKING_VIOLATION -> new Refusal(HttpStatus.UNPROCESSABLE_CONTENT, "blocking-violation",
                    "Nada foi salvo: a escala ficaria com um problema impossível.");
            case WARNINGS_NOT_ACKNOWLEDGED -> new Refusal(HttpStatus.CONFLICT, "warnings-not-acknowledged",
                    "Confirme os avisos graves antes de publicar.");
        };
        var problem = ProblemDetail.forStatusAndDetail(refusal.status(), refusal.message());
        problem.setType(ProblemTypes.of(refusal.type()));
        problem.setTitle(refusal.status().getReasonPhrase());
        problem.setProperty("violations", exception.violations().stream().map(ViolationV1::from).toList());
        return problem;
    }

    private record Refusal(HttpStatus status, String type, String message) {
    }
}
