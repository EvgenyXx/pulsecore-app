package ru.pulsecore.app.notification.application.mail.context;

public record TournamentScheduleChangedContext(
        String to,
        String title,
        String body
) implements MailContext {
}