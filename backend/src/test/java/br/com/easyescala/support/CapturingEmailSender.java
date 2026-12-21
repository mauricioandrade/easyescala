package br.com.easyescala.support;

import br.com.easyescala.notification.EmailMessage;
import br.com.easyescala.notification.EmailSender;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class CapturingEmailSender implements EmailSender {

    private final List<EmailMessage> sent = new CopyOnWriteArrayList<>();
    private final Set<String> failingOnce = ConcurrentHashMap.newKeySet();

    @Override
    public void send(EmailMessage message) {
        if (failingOnce.remove(message.to().toLowerCase(Locale.ROOT))) {
            throw new IllegalStateException("Simulated delivery failure");
        }
        sent.add(message);
    }

    public void failNextTo(String email) {
        failingOnce.add(email.toLowerCase(Locale.ROOT));
    }

    public List<EmailMessage> sentTo(String email) {
        return sent.stream().filter(message -> message.to().equalsIgnoreCase(email)).toList();
    }

    public Optional<EmailMessage> lastTo(String email) {
        var messages = sentTo(email);
        return messages.isEmpty() ? Optional.empty() : Optional.of(messages.getLast());
    }
}
