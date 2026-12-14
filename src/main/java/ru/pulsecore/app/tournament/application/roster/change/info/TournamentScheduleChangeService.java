package ru.pulsecore.app.tournament.application.roster.change.info;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.pulsecore.app.shared.dto.response.PlayerData;
import ru.pulsecore.app.shared.dto.response.TournamentDto;
import ru.pulsecore.app.tournament.application.roster.change.TransferInfo;
import ru.pulsecore.app.tournament.application.roster.change.factory.TournamentDiffFactory;
import ru.pulsecore.app.tournament.application.roster.change.notifier.ScheduleChangeNotifier;
import ru.pulsecore.app.tournament.application.roster.change.updater.TournamentScheduleUpdater;
import ru.pulsecore.app.tournament.infrastructure.repository.TournamentRepository;
import ru.pulsecore.app.tournament.infrastructure.repository.projection.TournamentProjection;
import java.util.List;



@Slf4j
@Service
@RequiredArgsConstructor
public class TournamentScheduleChangeService {

    private final TournamentRepository tournamentRepository;
    private final TournamentDiffFactory diffFactory;
    private final TournamentScheduleUpdater updater;
    private final ScheduleChangeNotifier notifier;

    @Transactional
    public void processScheduleChange(
            List<PlayerData> oldPlayers,
            String link,
            TournamentDto newTournament) {

        TournamentProjection p = tournamentRepository.findDtoByLink(link).stream().findFirst().orElseThrow();
        TransferInfo info = diffFactory.createDiff(p, newTournament);
        if (!info.timeChanged() && !info.dateChanged() && !info.hallChanged()) {
            return;
        }
        log.debug("Расписание: обнаружены изменения time={}, date={}, hall={}",
                info.timeChanged(), info.dateChanged(), info.hallChanged());
        updater.update(p.getId(), info, newTournament);
        notifier.notifyPlayers(oldPlayers, info, newTournament);
    }
}