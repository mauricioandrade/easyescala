package br.com.easyescala.notification.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import br.com.easyescala.notification.EmailMessage;
import br.com.easyescala.shared.config.AppProperties;
import java.net.URI;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

class SmtpEmailSenderTest {

    private final JavaMailSender mailSender = mock(JavaMailSender.class);
    private final AppProperties properties = new AppProperties(ZoneId.of("America/Sao_Paulo"),
            URI.create("http://localhost:5173"), new AppProperties.Mail("no-reply@easyescala.test"));
    private final SmtpEmailSender sender = new SmtpEmailSender(mailSender, properties);

    @Test
    void shouldSendPlainTextMessageFromConfiguredSender() {
        var captor = ArgumentCaptor.forClass(SimpleMailMessage.class);

        sender.send(new EmailMessage("maria@posto.com.br", "Convite", "Olá, Maria"));

        verify(mailSender).send(captor.capture());
        var mail = captor.getValue();
        assertThat(mail.getFrom()).isEqualTo("no-reply@easyescala.test");
        assertThat(mail.getTo()).containsExactly("maria@posto.com.br");
        assertThat(mail.getSubject()).isEqualTo("Convite");
        assertThat(mail.getText()).isEqualTo("Olá, Maria");
    }
}
