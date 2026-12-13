
package ru.pulsecore.app.tournament.application.roster.discovery;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.pulsecore.app.shared.dto.response.PlayerData;
import ru.pulsecore.app.shared.dto.response.TournamentDto;
import ru.pulsecore.app.tournament.application.roster.discovery.notifier.NewTournamentMailNotifier;
import ru.pulsecore.app.tournament.application.roster.discovery.notifier.NewTournamentPushNotifier;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class NewTournamentEventPublisher {

    private final NewTournamentPushNotifier pushNotifier;
    private final NewTournamentMailNotifier mailNotifier;

    public void publish(Map<PlayerData, List<TournamentDto>> map) {
        if (map == null || map.isEmpty()) return;

        pushNotifier.notify(map);
        mailNotifier.notify(map);
    }
}
