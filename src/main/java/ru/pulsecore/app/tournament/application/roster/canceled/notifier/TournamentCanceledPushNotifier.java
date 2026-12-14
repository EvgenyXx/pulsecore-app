package ru.pulsecore.app.tournament.application.roster.canceled.notifier;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.pulsecore.app.shared.dispetcher.PushDispatcher;
import ru.pulsecore.app.shared.dto.response.PlayerData;
import ru.pulsecore.app.shared.event.PushContent;
import ru.pulsecore.app.shared.util.TournamentCanceledPushMessageBuilder;
import ru.pulsecore.app.tournament.domain.entity.PlayerNotification;
import ru.pulsecore.app.tournament.domain.entity.TournamentEntity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;


@Component
@RequiredArgsConstructor
public class TournamentCanceledPushNotifier {

    private final PushDispatcher pushDispatcher;

    public void notify(
            List<PlayerNotification> notifications,
            Map<UUID, PlayerData> playerMap,
            TournamentEntity tournament
    ) {
        pushDispatcher.send(buildPushContent(notifications, playerMap, tournament));
    }

    private Map<UUID, PushContent> buildPushContent(List<PlayerNotification> notifications,
                                                    Map<UUID, PlayerData> playerMap, TournamentEntity tournament) {
        Map<UUID, PushContent> result = new HashMap<>();
        for (PlayerNotification notification : notifications) {
            PlayerData player = playerMap.get(notification.getPlayerId());
            if (player == null) continue;
            result.put(player.id(), new PushContent(
                    TournamentCanceledPushMessageBuilder.TITLE,
                    TournamentCanceledPushMessageBuilder.buildBody(tournament, notifications, playerMap),
                    tournament.getLink()));
        }
        return result;
    }
}