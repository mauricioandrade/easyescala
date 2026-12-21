package br.com.easyescala.notification;

public interface EmailSender {

    void send(EmailMessage message);
}
