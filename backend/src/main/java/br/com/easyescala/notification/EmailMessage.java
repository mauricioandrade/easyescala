package br.com.easyescala.notification;

public record EmailMessage(String to, String subject, String body) {
}
