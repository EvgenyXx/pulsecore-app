package ru.pulsecore.app.tournament.application.roster.discovery.notifier;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.pulsecore.app.shared.dispetcher.PushDispatcher;
import ru.pulsecore.app.shared.dto.response.PlayerData;
import ru.pulsecore.app.shared.dto.response.TournamentDto;
import ru.pulsecore.app.shared.event.PushContent;
import ru.pulsecore.app.shared.util.NewTournamentPushMessageBuilder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;



@Component
@RequiredArgsConstructor
public class NewTournamentPushNotifier {

    private final PushDispatcher pushDispatcher;

    public void notify(Map<PlayerData, List<TournamentDto>> tournamentsByPlayer) {
        Map<UUID, PushContent> content = new HashMap<>();
        for (Map.Entry<PlayerData, List<TournamentDto>> entry : tournamentsByPlayer.entrySet()) {
            PlayerData player = entry.getKey();
            List<TournamentDto> tournaments = entry.getValue();
            if (tournaments == null || tournaments.isEmpty()) continue;
            content.put(player.id(), new PushContent(NewTournamentPushMessageBuilder.TITLE,
                                                        NewTournamentPushMessageBuilder.buildBody(tournaments),
                                                        tournaments.get(0).getLink()));
        }

        pushDispatcher.send(content);
    }
}