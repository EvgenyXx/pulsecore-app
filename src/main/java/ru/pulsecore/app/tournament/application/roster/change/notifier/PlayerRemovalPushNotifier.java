
package ru.pulsecore.app.tournament.application.roster.change.notifier;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.pulsecore.app.shared.dispetcher.PushDispatcher;
import ru.pulsecore.app.shared.dto.response.PlayerData;
import ru.pulsecore.app.shared.dto.response.TournamentDto;
import ru.pulsecore.app.shared.event.PushContent;
import ru.pulsecore.app.shared.util.PlayerRemovalPushMessageBuilder;
import java.util.Map;


@Component
@RequiredArgsConstructor
public class PlayerRemovalPushNotifier {

    public static final String TITLE = "Произошла замена⚠️";

    private final PushDispatcher pushDispatcher;

    public void notifyPlayer(PlayerData player, TournamentDto tournament) {
        PushContent content = new PushContent(
                TITLE,
                PlayerRemovalPushMessageBuilder.buildBody(tournament),
                tournament.getLink()
        );

        pushDispatcher.send(Map.of(player.id(), content));
    }
}
