package ru.pulsecore.app.tournament.application.roster.change;

import ru.pulsecore.app.shared.dto.response.TournamentDto;
import ru.pulsecore.app.shared.util.TransferInfoComparator;


public record TransferInfo(
        TournamentDto from,
        TournamentDto to,
        boolean timeChanged,
        boolean dateChanged,
        boolean leagueChanged,
        boolean hallChanged,
        boolean playersChanged
) {

    public static TransferInfo of(TournamentDto from, TournamentDto to) {
        return new TransferInfo(
                from,
                to,
                TransferInfoComparator.isTimeChanged(from, to),
                TransferInfoComparator.isDateChanged(from, to),
                TransferInfoComparator.isLeagueChanged(from, to),
                TransferInfoComparator.isHallChanged(from, to),
                TransferInfoComparator.isPlayersChanged(from, to)
        );
    }
}