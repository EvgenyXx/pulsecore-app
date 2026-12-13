package ru.pulsecore.app.notification.application.mail.strategy;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.pulsecore.app.notification.application.mail.MailStrategy;
import ru.pulsecore.app.notification.application.mail.MailTemplateService;
import ru.pulsecore.app.notification.application.mail.MailType;
import ru.pulsecore.app.notification.application.mail.UniversalMailSender;
import ru.pulsecore.app.notification.application.mail.context.MailContext;
import ru.pulsecore.app.notification.application.mail.context.PlayerTransferredContext;
import ru.pulsecore.app.notification.application.mail.template.MailFormat;
import ru.pulsecore.app.notification.application.mail.template.MailTemplate;
import ru.pulsecore.app.shared.util.PlayerTransferredPushMessageBuilder;
import ru.pulsecore.app.tournament.application.roster.change.TransferInfo;



@Component
@RequiredArgsConstructor
public class PlayerTransferredMailStrategy implements MailStrategy {

    public static final String TITLE = "Изменение в турнире⚠️";

    private final UniversalMailSender mailSender;
    private final MailTemplateService templates;

    @Override
    public MailType type() {
        return MailType.PLAYER_TRANSFERRED;
    }

    @Override
    public void send(MailContext ctx) {
        PlayerTransferredContext context = (PlayerTransferredContext) ctx;
        TransferInfo info = context.transferInfo();

        String text = templates.format(
                MailTemplate.PLAYER_TRANSFERRED,
                PlayerTransferredPushMessageBuilder.buildBody(info)
        );

        mailSender.send(
                MailFormat.TEXT,
                context.to(),
                TITLE,
                text,
                null,
                null
        );
    }
}