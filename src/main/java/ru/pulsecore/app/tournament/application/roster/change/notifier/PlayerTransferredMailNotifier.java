package ru.pulsecore.app.tournament.application.roster.change.notifier;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.pulsecore.app.notification.application.mail.MailType;
import ru.pulsecore.app.notification.application.mail.context.PlayerTransferredContext;
import ru.pulsecore.app.shared.dispetcher.MailDispatcher;
import ru.pulsecore.app.shared.dto.response.PlayerData;
import ru.pulsecore.app.shared.event.MailContent;
import ru.pulsecore.app.shared.util.PlayerTransferredMailMessageBuilder;
import ru.pulsecore.app.tournament.application.roster.change.TransferInfo;


@Component
@RequiredArgsConstructor
public class PlayerTransferredMailNotifier {

    private final MailDispatcher mailDispatcher;

    public void notify(PlayerData player, TransferInfo transferInfo) {
        mailDispatcher.send(
                player,
                player.email(),
                new MailContent(
                        MailType.PLAYER_TRANSFERRED,
                        new PlayerTransferredContext(
                                player.email(),
                                PlayerTransferredMailMessageBuilder.buildBody(transferInfo),
                                PlayerTransferredMailMessageBuilder.TITLE
                        )
                )
        );
    }
}