package ru.pulsecore.app.notification.application.mail.strategy;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.pulsecore.app.notification.application.mail.MailStrategy;
import ru.pulsecore.app.notification.application.mail.MailType;
import ru.pulsecore.app.notification.application.mail.UniversalMailSender;
import ru.pulsecore.app.notification.application.mail.context.CanceledTournamentContext;
import ru.pulsecore.app.notification.application.mail.context.MailContext;
import ru.pulsecore.app.notification.application.mail.template.MailFormat;
import ru.pulsecore.app.shared.util.TournamentCanceledMailMessageBuilder;

@Component
@RequiredArgsConstructor
public class CanceledTournamentStrategy implements MailStrategy {

    private final UniversalMailSender mailSender;

    @Override
    public MailType type() {
        return MailType.CANCELED_TOURNAMENT;
    }

    @Override
    public void send(MailContext context) {
        CanceledTournamentContext ctx = (CanceledTournamentContext) context;

        mailSender.send(
                MailFormat.TEXT,
                ctx.to(),
                TournamentCanceledMailMessageBuilder.TITLE,
                ctx.body(),
                null,
                null
        );
    }
}