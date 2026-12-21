package br.com.easyescala.notification.service;

import br.com.easyescala.notification.EmailMessage;
import br.com.easyescala.notification.EmailSender;
import br.com.easyescala.shared.config.AppProperties;
import br.com.easyescala.shared.privacy.EmailMasker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
class SmtpEmailSender implements EmailSender {

    private static final Logger log = LoggerFactory.getLogger(SmtpEmailSender.class);

    private final JavaMailSender mailSender;
    private final AppProperties properties;

    SmtpEmailSender(JavaMailSender mailSender, AppProperties properties) {
        this.mailSender = mailSender;
        this.properties = properties;
    }

    @Override
    public void send(EmailMessage message) {
        var mail = new SimpleMailMessage();
        mail.setFrom(properties.mail().from());
        mail.setTo(message.to());
        mail.setSubject(message.subject());
        mail.setText(message.body());
        mailSender.send(mail);
        log.info("E-mail '{}' sent to {}", message.subject(), EmailMasker.mask(message.to()));
    }
}
