package ru.pulsecore.app.notification.application.mail.strategy;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.pulsecore.app.notification.application.mail.MailStrategy;
import ru.pulsecore.app.notification.application.mail.MailType;
import ru.pulsecore.app.notification.application.mail.UniversalMailSender;
import ru.pulsecore.app.notification.application.mail.context.MailContext;
import ru.pulsecore.app.notification.application.mail.context.TournamentScheduleChangedContext;
import ru.pulsecore.app.notification.application.mail.template.MailFormat;


@Component
@RequiredArgsConstructor
public class TournamentScheduleChangedMailStrategy implements MailStrategy {


    private final UniversalMailSender mailSender;


    @Override
    public MailType type() {
        return MailType.TOURNAMENT_SCHEDULE_CHANGED;
    }

    @Override
    public void send(MailContext ctx) {
        TournamentScheduleChangedContext c = (TournamentScheduleChangedContext) ctx;
        mailSender.send(MailFormat.TEXT, c.to(), c.title(), c.body(), null, null);
    }
}