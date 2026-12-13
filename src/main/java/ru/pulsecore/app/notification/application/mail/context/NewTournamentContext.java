package ru.pulsecore.app.notification.application.mail.context;

import ru.pulsecore.app.shared.dto.response.TournamentDto;

public record NewTournamentContext(
        String to,
        TournamentDto tournament
) implements MailContext {}