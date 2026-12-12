package ru.pulsecore.app.tournament.application.roster.change.notifier;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.pulsecore.app.shared.dispetcher.PushDispatcher;
import ru.pulsecore.app.shared.dto.response.PlayerData;
import ru.pulsecore.app.shared.dto.response.TournamentDto;
import ru.pulsecore.app.shared.event.PushContent;
import ru.pulsecore.app.tournament.application.roster.change.TransferInfo;
import ru.pulsecore.app.shared.util.ScheduleChangePushMessageBuilder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class ScheduleChangePushNotifier {

    private static final String TITLE = "Изменение в турнире";

    private final PushDispatcher pushDispatcher;

    public void notifyPlayers(List<PlayerData> oldPlayers, TransferInfo info, TournamentDto newTournament) {

        Map<UUID, PushContent> content = new HashMap<>();
        for (PlayerData player : oldPlayers) {
            content.put(player.id(), new PushContent(
                    TITLE,
                    ScheduleChangePushMessageBuilder.buildBody(info),
                    newTournament.getLink()
            ));
        }
        pushDispatcher.send(content);
    }
}