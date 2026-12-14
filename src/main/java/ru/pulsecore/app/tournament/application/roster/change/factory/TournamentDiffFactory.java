package ru.pulsecore.app.tournament.application.roster.change.factory;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.pulsecore.app.shared.dto.response.DateDto;
import ru.pulsecore.app.shared.dto.response.TournamentDto;
import ru.pulsecore.app.tournament.application.roster.change.TransferInfo;
import ru.pulsecore.app.tournament.infrastructure.repository.projection.TournamentProjection;

@Component
@RequiredArgsConstructor
public class TournamentDiffFactory {

    public TransferInfo createDiff(TournamentProjection p, TournamentDto newTournament) {
        TournamentDto old = buildOldTournament(p, newTournament);
        return TransferInfo.of(old, newTournament);
    }

    private TournamentDto buildOldTournament(TournamentProjection p, TournamentDto newTournament) {
        TournamentDto old = new TournamentDto();
        old.setId(p.getExternalId());
        old.setLink(p.getLink());
        old.setPlayers(newTournament.getPlayers());

        DateDto dateDto = new DateDto();
        dateDto.setDate(p.getDate() + " " + p.getTime() + ":00.000000");
        old.setDate(dateDto);

        old.setHall(p.getHall() != null ? "№" + p.getHall() : null);
        old.setLeague(newTournament.getLeague());
        return old;
    }
}