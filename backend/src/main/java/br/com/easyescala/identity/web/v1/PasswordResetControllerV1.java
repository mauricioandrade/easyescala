package br.com.easyescala.identity.web.v1;

import br.com.easyescala.identity.service.PasswordResetService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/public/password-resets")
class PasswordResetControllerV1 {

    private final PasswordResetService resetService;

    PasswordResetControllerV1(PasswordResetService resetService) {
        this.resetService = resetService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    void request(@Valid @RequestBody PasswordResetRequestV1 body) {
        resetService.request(body.email());
    }

    @GetMapping("/{token}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void validate(@PathVariable String token) {
        resetService.validate(token);
    }

    @PostMapping("/{token}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void reset(@PathVariable String token, @Valid @RequestBody NewPasswordRequestV1 body) {
        resetService.reset(token, body.newPassword());
    }
}
