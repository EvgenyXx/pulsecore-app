package ru.pulsecore.app.tournament.application.roster.change.notifier;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.pulsecore.app.shared.dto.response.PlayerData;
import ru.pulsecore.app.shared.dto.response.TournamentDto;
import ru.pulsecore.app.tournament.application.roster.change.TransferInfo;
import java.util.List;



@Slf4j
@Component
@RequiredArgsConstructor
public class ScheduleChangeNotifier {

    private final ScheduleChangeMailNotifier mailNotifier;
    private final ScheduleChangePushNotifier pushNotifier;

    public void notifyPlayers(List<PlayerData> oldPlayers, TransferInfo info, TournamentDto newTournament) {
        log.info("📅 Изменение расписания в турнире {} ({}): уведомлено игроков: {}",
                newTournament.getTitle(), newTournament.getId(), oldPlayers.size());

        mailNotifier.notifyPlayers(oldPlayers, info);
        pushNotifier.notifyPlayers(oldPlayers, info, newTournament);
    }
}