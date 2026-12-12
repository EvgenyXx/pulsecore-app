package ru.pulsecore.app.shared.util;

import lombok.experimental.UtilityClass;
import ru.pulsecore.app.shared.dto.response.TournamentDto;
import ru.pulsecore.app.tournament.infrastructure.util.DateTimeUtils;
import ru.pulsecore.app.tournament.infrastructure.util.NumberUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;



@UtilityClass
public class TransferInfoComparator {

    public static boolean isTimeChanged(TournamentDto from, TournamentDto to) {
        return !Objects.equals(parseTime(from), parseTime(to));
    }

    public static boolean isDateChanged(TournamentDto from, TournamentDto to) {
        return !Objects.equals(parseDate(from), parseDate(to));
    }

    public static boolean isLeagueChanged(TournamentDto from, TournamentDto to) {
        return from.getLeague() != null
                && to.getLeague() != null
                && !Objects.equals(from.getLeague(), to.getLeague());
    }

    public static boolean isHallChanged(TournamentDto from, TournamentDto to) {
        return !Objects.equals(extractHall(from), extractHall(to));
    }

    public static boolean isPlayersChanged(TournamentDto from, TournamentDto to) {
        return !Objects.equals(extractPlayers(from), extractPlayers(to));
    }

    private static String parseTime(TournamentDto tournament) {
        if (tournament.getDate() == null) return null;
        return DateTimeUtils.parseTime(tournament.getDate().getDate());
    }

    private static LocalDate parseDate(TournamentDto tournament) {
        if (tournament.getDate() == null) return null;
        return DateTimeUtils.parseDate(tournament.getDate().getDate());
    }

    private static Integer extractHall(TournamentDto tournament) {
        return NumberUtils.extractInt(tournament.getHall());
    }

    private static List<String> extractPlayers(TournamentDto tournament) {
        if (tournament.getPlayers() == null) return List.of();
        return tournament.getPlayers().stream()
                .sorted()
                .toList();
    }
}