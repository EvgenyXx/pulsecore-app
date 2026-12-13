package ru.pulsecore.app.notification.application.mail.context;

public record CanceledTournamentContext(
        String to,
        String title,
        String body
) implements MailContext {
}