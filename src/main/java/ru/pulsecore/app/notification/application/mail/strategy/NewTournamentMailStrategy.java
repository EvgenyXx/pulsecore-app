package ru.pulsecore.app.notification.application.mail.strategy;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.pulsecore.app.notification.application.mail.MailStrategy;
import ru.pulsecore.app.notification.application.mail.MailType;
import ru.pulsecore.app.notification.application.mail.UniversalMailSender;
import ru.pulsecore.app.notification.application.mail.context.MailContext;
import ru.pulsecore.app.notification.application.mail.context.NewTournamentContext;
import ru.pulsecore.app.notification.application.mail.template.MailFormat;
import ru.pulsecore.app.shared.util.NewTournamentMailMessageBuilder;

@Component
@RequiredArgsConstructor
public class NewTournamentMailStrategy implements MailStrategy {

    private static final String SUBJECT = "Новый турнир";

    private final UniversalMailSender mailSender;

    @Override
    public MailType type() {
        return MailType.NEW_TOURNAMENT;
    }

    @Override
    public void send(MailContext ctx) {
        NewTournamentContext context = (NewTournamentContext) ctx;

        String text = NewTournamentMailMessageBuilder.buildBody(context.tournament());

        mailSender.send(
                MailFormat.TEXT,
                context.to(),
                SUBJECT,
                text,
                null,
                null
        );
    }
}