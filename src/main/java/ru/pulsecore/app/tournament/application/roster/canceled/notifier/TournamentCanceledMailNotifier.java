package ru.pulsecore.app.tournament.application.roster.canceled.notifier;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.pulsecore.app.notification.application.mail.MailType;
import ru.pulsecore.app.notification.application.mail.context.CanceledTournamentContext;
import ru.pulsecore.app.shared.dispetcher.MailDispatcher;
import ru.pulsecore.app.shared.dto.response.PlayerData;
import ru.pulsecore.app.shared.event.MailContent;
import ru.pulsecore.app.shared.util.TournamentCanceledMailMessageBuilder;
import ru.pulsecore.app.tournament.domain.entity.PlayerNotification;
import ru.pulsecore.app.tournament.domain.entity.TournamentEntity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TournamentCanceledMailNotifier {

    private final MailDispatcher mailDispatcher;

    public void notify(
            List<PlayerNotification> notifications,
            Map<UUID, PlayerData> playerMap,
            TournamentEntity tournament
    ) {
        mailDispatcher.send(buildMailContent(notifications, playerMap, tournament));
    }

    private Map<UUID, MailContent> buildMailContent(List<PlayerNotification> notifications,
                                                    Map<UUID, PlayerData> playerMap, TournamentEntity tournament) {
        Map<UUID, MailContent> result = new HashMap<>();
        for (PlayerNotification notification : notifications) {
            PlayerData player = playerMap.get(notification.getPlayerId());
            if (player == null || player.email() == null || player.email().isBlank()) {
                continue;
            }
            result.put(player.id(), new MailContent(
                    MailType.CANCELED_TOURNAMENT,
                    new CanceledTournamentContext(player.email(), TournamentCanceledMailMessageBuilder.TITLE,
                            TournamentCanceledMailMessageBuilder.buildBody(tournament, notifications, playerMap))));
        }

        return result;
    }
}