package ru.pulsecore.app.tournament.application.roster.canceled;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.pulsecore.app.shared.api.player.PlayerTournamentClient;
import ru.pulsecore.app.shared.dto.response.PlayerData;
import ru.pulsecore.app.tournament.application.roster.canceled.notifier.TournamentCanceledMailNotifier;
import ru.pulsecore.app.tournament.application.roster.canceled.notifier.TournamentCanceledPushNotifier;
import ru.pulsecore.app.tournament.domain.entity.PlayerNotification;
import ru.pulsecore.app.tournament.domain.entity.TournamentEntity;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;



@Service
@RequiredArgsConstructor
@Slf4j
public class TournamentCanceledNotificationService {

    private final PlayerTournamentClient playerClient;
    private final TournamentCanceledPushNotifier pushNotifier;
    private final TournamentCanceledMailNotifier mailNotifier;

    public void sendCancelled(TournamentEntity tournament) {
        List<PlayerNotification> notifications = tournament.getNotifications();

        Set<UUID> playerIds = notifications.stream()
                .map(PlayerNotification::getPlayerId)
                .collect(Collectors.toSet());

        Map<UUID, PlayerData> playerMap = playerClient.getPlayerDataByIds(playerIds).stream()
                .collect(Collectors.toMap(PlayerData::id, player -> player));

        pushNotifier.notify(notifications, playerMap, tournament);
        mailNotifier.notify(notifications, playerMap, tournament);

        log.info("Отмена турнира: уведомления отправлены {} игрокам", notifications.size());
    }
}