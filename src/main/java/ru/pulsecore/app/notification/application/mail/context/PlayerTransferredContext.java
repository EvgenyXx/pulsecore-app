package ru.pulsecore.app.notification.application.mail.context;

public record PlayerTransferredContext(
        String to,
        String title,
        String body
) implements MailContext {
}