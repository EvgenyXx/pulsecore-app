package ru.pulsecore.app.notification.application.mail.strategy;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.pulsecore.app.notification.application.mail.MailStrategy;
import ru.pulsecore.app.notification.application.mail.MailType;
import ru.pulsecore.app.notification.application.mail.UniversalMailSender;
import ru.pulsecore.app.notification.application.mail.context.MailContext;
import ru.pulsecore.app.notification.application.mail.context.PlayerTransferredContext;
import ru.pulsecore.app.notification.application.mail.template.MailFormat;



@Component
@RequiredArgsConstructor
public class PlayerTransferredMailStrategy implements MailStrategy {


    private final UniversalMailSender mailSender;


    @Override
    public MailType type() {
        return MailType.PLAYER_TRANSFERRED;
    }

    @Override
    public void send(MailContext ctx) {
        PlayerTransferredContext context = (PlayerTransferredContext) ctx;
        mailSender.send(
                MailFormat.TEXT,
                context.to(),
                context.title(),
                context.body(),
                null,
                null
        );
    }
}