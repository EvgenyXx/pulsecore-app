package ru.pulsecore.app.notification.application.mail.strategy;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.pulsecore.app.notification.application.mail.MailStrategy;
import ru.pulsecore.app.notification.application.mail.MailTemplateService;
import ru.pulsecore.app.notification.application.mail.MailType;
import ru.pulsecore.app.notification.application.mail.UniversalMailSender;
import ru.pulsecore.app.notification.application.mail.context.MailContext;
import ru.pulsecore.app.notification.application.mail.context.TournamentScheduleChangedContext;
import ru.pulsecore.app.notification.application.mail.template.MailFormat;
import ru.pulsecore.app.notification.application.mail.template.MailTemplate;
import ru.pulsecore.app.tournament.application.roster.change.TransferInfo;
import ru.pulsecore.app.shared.util.ScheduleChangePushMessageBuilder;

@Component
@RequiredArgsConstructor
public class TournamentScheduleChangedMailStrategy implements MailStrategy {

    private static final String TITLE = "Изменение в турнире";

    private final UniversalMailSender mailSender;
    private final MailTemplateService templates;

    @Override
    public MailType type() {
        return MailType.TOURNAMENT_SCHEDULE_CHANGED;
    }

    @Override
    public void send(MailContext ctx) {
        TournamentScheduleChangedContext c = (TournamentScheduleChangedContext) ctx;
        TransferInfo info = c.transferInfo();

        String text = templates.format(
                MailTemplate.TOURNAMENT_SCHEDULE_CHANGED,
                ScheduleChangePushMessageBuilder.buildBody(info),
                info.to().getLink()
        );

        mailSender.send(
                MailFormat.TEXT,
                c.to(),
                TITLE,
                text,
                null,
                null);
    }
}