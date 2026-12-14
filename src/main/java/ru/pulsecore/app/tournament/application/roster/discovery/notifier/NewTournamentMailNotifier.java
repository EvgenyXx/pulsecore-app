package ru.pulsecore.app.tournament.application.roster.discovery.notifier;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.pulsecore.app.notification.application.mail.MailType;
import ru.pulsecore.app.notification.application.mail.context.MailContext;
import ru.pulsecore.app.notification.application.mail.context.NewTournamentContext;
import ru.pulsecore.app.shared.dispetcher.MailDispatcher;
import ru.pulsecore.app.shared.dto.response.PlayerData;
import ru.pulsecore.app.shared.dto.response.TournamentDto;
import ru.pulsecore.app.shared.event.MailContent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class NewTournamentMailNotifier {

    private final MailDispatcher mailDispatcher;

    public void notify(Map<PlayerData, List<TournamentDto>> map) {
        mailDispatcher.send(buildMailContent(map));
    }

    private Map<UUID, MailContent> buildMailContent(
            Map<PlayerData, List<TournamentDto>> map) {

        Map<UUID, MailContent> result = new HashMap<>();

        for (Map.Entry<PlayerData, List<TournamentDto>> entry : map.entrySet()) {
            PlayerData player = entry.getKey();
            List<TournamentDto> tournaments = entry.getValue();

            if (tournaments == null || tournaments.isEmpty()) continue;

            TournamentDto tournament = tournaments.get(0);

            MailContext context = new NewTournamentContext(
                    player.email(),
                    tournament
            );

            result.put(player.id(), new MailContent(
                    MailType.NEW_TOURNAMENT,
                    context
            ));
        }

        return result;
    }
}