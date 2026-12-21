package br.com.easyescala.identity.service;

import br.com.easyescala.identity.service.PasswordResetService.IssuedReset;
import br.com.easyescala.notification.EmailMessage;
import br.com.easyescala.notification.EmailSender;
import br.com.easyescala.shared.config.AppProperties;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
class PasswordResetMailer {

    private static final String SUBJECT = "Redefinição de senha do EasyEscala";
    private static final String BODY = """
            Olá, %s!

            Recebemos um pedido para redefinir a sua senha no EasyEscala.

            Para criar uma senha nova, abra o link abaixo. Ele vale por 1 hora e só pode ser usado uma vez:
            %s

            Se você não pediu a redefinição, ignore este e-mail: a sua senha continua a mesma.
            """;

    private final PasswordResetService resetService;
    private final EmailSender emailSender;
    private final AppProperties properties;

    PasswordResetMailer(PasswordResetService resetService, EmailSender emailSender, AppProperties properties) {
        this.resetService = resetService;
        this.emailSender = emailSender;
        this.properties = properties;
    }

    @Async
    @TransactionalEventListener
    void on(PasswordResetRequested event) {
        resetService.issueToken(event.userId()).ifPresent(this::send);
    }

    private void send(IssuedReset reset) {
        var link = properties.frontendUrl().toString().replaceAll("/+$", "") + "/redefinir-senha/" + reset.rawToken();
        emailSender.send(new EmailMessage(reset.email(), SUBJECT, BODY.formatted(reset.name(), link)));
    }
}
