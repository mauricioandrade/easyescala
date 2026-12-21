package br.com.easyescala.identity.service;

import br.com.easyescala.identity.InvitationIssued;
import br.com.easyescala.identity.service.InvitationTokenIssuer.IssuedInvitation;
import br.com.easyescala.notification.EmailMessage;
import br.com.easyescala.notification.EmailSender;
import br.com.easyescala.shared.config.AppProperties;
import br.com.easyescala.shared.tenant.TenantContext;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
class InvitationMailer {

    private static final String SUBJECT = "Convite para o EasyEscala: %s";
    private static final String BODY = """
            Olá, %s!

            Você foi convidado(a) para administrar a escala da empresa %s no EasyEscala.

            Para aceitar, abra o link abaixo e crie a sua senha. O link vale por 72 horas e só pode ser usado uma vez:
            %s

            Se você não esperava este convite, ignore este e-mail.
            """;

    private final InvitationTokenIssuer issuer;
    private final EmailSender emailSender;
    private final AppProperties properties;

    InvitationMailer(InvitationTokenIssuer issuer, EmailSender emailSender, AppProperties properties) {
        this.issuer = issuer;
        this.emailSender = emailSender;
        this.properties = properties;
    }

    @Async
    @TransactionalEventListener
    void on(InvitationIssued event) {
        TenantContext.runAsSystem(() -> issuer.issue(event.invitationId())).ifPresent(this::send);
    }

    private void send(IssuedInvitation invitation) {
        var link = properties.frontendUrl().toString().replaceAll("/+$", "") + "/convite/" + invitation.rawToken();
        var body = BODY.formatted(invitation.name(), invitation.companyName(), link);
        emailSender.send(new EmailMessage(invitation.email(), SUBJECT.formatted(invitation.companyName()), body));
    }
}
