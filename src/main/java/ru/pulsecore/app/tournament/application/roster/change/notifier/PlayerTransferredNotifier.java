package ru.pulsecore.app.tournament.application.roster.change.notifier;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.pulsecore.app.shared.dto.response.PlayerData;
import ru.pulsecore.app.tournament.application.roster.change.TransferInfo;

@Component
@RequiredArgsConstructor
public class PlayerTransferredNotifier {

    private final PlayerTransferredMailNotifier mailNotifier;
    private final PlayerTransferredPushNotifier playerTransferredPushNotifier;

    public void notify(PlayerData player, TransferInfo transferInfo) {
        mailNotifier.notify(player, transferInfo);
        playerTransferredPushNotifier.notify(player, transferInfo);
    }
}