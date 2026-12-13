package ru.pulsecore.app.tournament.application.roster.change.notifier;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.pulsecore.app.shared.dto.response.PlayerData;
import ru.pulsecore.app.shared.dto.response.TournamentDto;

@Component
@RequiredArgsConstructor
public class PlayerReplacedNotifier {

    private final PlayerReplacedMailNotifier mailNotifier;
    private final PlayerRemovalPushNotifier playerRemovalPushNotifier;

    public void notify(PlayerData player, TournamentDto tournament) {
        mailNotifier.notify(player, tournament);
        playerRemovalPushNotifier.notifyPlayer(player, tournament);
    }
}