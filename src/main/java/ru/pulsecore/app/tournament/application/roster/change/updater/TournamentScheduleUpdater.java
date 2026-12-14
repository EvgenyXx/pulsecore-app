package ru.pulsecore.app.tournament.application.roster.change.updater;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.pulsecore.app.shared.dto.response.TournamentDto;
import ru.pulsecore.app.tournament.application.roster.change.TransferInfo;
import ru.pulsecore.app.tournament.infrastructure.repository.TournamentRepository;
import ru.pulsecore.app.tournament.infrastructure.util.DateTimeUtils;
import java.time.LocalDate;


@Slf4j
@Component
@RequiredArgsConstructor
public class TournamentScheduleUpdater {

    private final TournamentRepository tournamentRepository;

    public void update(Long tournamentId, TransferInfo info, TournamentDto newTournament) {
        if (info.timeChanged()) {
            String newTime = DateTimeUtils.parseTime(newTournament.getDate().getDate());
            tournamentRepository.updateTimeById(tournamentId, newTime);
            log.debug("Расписание: обновлено время={} для tournamentId={}", newTime, tournamentId);
        }

        if (info.dateChanged()) {
            LocalDate newDate = DateTimeUtils.parseDate(newTournament.getDate().getDate());
            tournamentRepository.updateDateById(tournamentId, newDate);
            log.debug("Расписание: обновлена дата={} для tournamentId={}", newDate, tournamentId);
        }

        if (info.hallChanged()) {
            Integer newHall = newTournament.getHallNumber();
            tournamentRepository.updateHallById(tournamentId, newHall);
        }
    }
}