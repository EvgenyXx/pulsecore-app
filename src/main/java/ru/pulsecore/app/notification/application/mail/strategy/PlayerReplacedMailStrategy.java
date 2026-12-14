package ru.pulsecore.app.notification.application.mail.strategy;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.pulsecore.app.notification.application.mail.MailStrategy;
import ru.pulsecore.app.notification.application.mail.MailTemplateService;
import ru.pulsecore.app.notification.application.mail.MailType;
import ru.pulsecore.app.notification.application.mail.UniversalMailSender;
import ru.pulsecore.app.notification.application.mail.context.MailContext;
import ru.pulsecore.app.notification.application.mail.context.PlayerReplacedContext;
import ru.pulsecore.app.notification.application.mail.template.MailFormat;
import ru.pulsecore.app.notification.application.mail.template.MailTemplate;

@Component
@RequiredArgsConstructor
public class PlayerReplacedMailStrategy implements MailStrategy {

    public static final String TITLE = "Произошла замена⚠️";

    private final UniversalMailSender mailSender;
    private final MailTemplateService templates;

    @Override
    public MailType type() {
        return MailType.PLAYER_REPLACED;
    }

    @Override
    public void send(MailContext ctx) {
        PlayerReplacedContext c = (PlayerReplacedContext) ctx;

        String text = templates.format(
                MailTemplate.PLAYER_REPLACED,
                c.league(),
                c.date(),
                c.time(),
                c.hall(),
                c.link()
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