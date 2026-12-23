package br.com.easyescala.identity.web;

import br.com.easyescala.shared.error.ProblemResponseWriter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.csrf.CsrfException;

class HidingAccessDeniedHandler implements AccessDeniedHandler {

    private final ProblemResponseWriter problemWriter;

    HidingAccessDeniedHandler(ProblemResponseWriter problemWriter) {
        this.problemWriter = problemWriter;
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException exception)
            throws IOException {
        if (exception instanceof CsrfException) {
            problemWriter.write(response, HttpStatus.FORBIDDEN, "forbidden", "Você não tem permissão para esta ação.");
            return;
        }
        problemWriter.write(response, HttpStatus.NOT_FOUND, "not-found", "Recurso não encontrado.");
    }
}
