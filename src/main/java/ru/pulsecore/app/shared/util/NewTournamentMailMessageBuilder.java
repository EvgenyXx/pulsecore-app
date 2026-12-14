package ru.pulsecore.app.shared.util;

import lombok.experimental.UtilityClass;
import ru.pulsecore.app.shared.dto.response.TournamentDto;
import ru.pulsecore.app.tournament.infrastructure.util.DateTimeUtils;

import java.util.List;

@UtilityClass
public class NewTournamentMailMessageBuilder {

    public static final String TITLE = "Новый турнир";
    public static final String DELIMITER = "\n";
    public static final String SECTION_DELIMITER = "\n\n";
    public static final String VALUE_DELIMITER = " · ";
    public static final String ROSTER_DELIMITER = "↓";

    public static final String LEAGUE_LABEL = "Лига ";
    public static final String HALL_LABEL = "Зал ";

    public static String buildBody(TournamentDto tournament) {
        StringBuilder body = new StringBuilder();
        appendTournament(body, tournament);
        return body.toString().trim();
    }

    public static String buildBody(List<TournamentDto> tournaments) {
        StringBuilder body = new StringBuilder();

        for (TournamentDto tournament : tournaments) {
            if (!body.isEmpty()) {
                body.append(SECTION_DELIMITER);
            }

            appendTournament(body, tournament);
        }

        return body.toString().trim();
    }

    private static void appendTournament(StringBuilder body, TournamentDto tournament) {
        String date = tournament.getDate() != null
                ? tournament.getDate().getDate()
                : null;

        body.append(DateTimeUtils.formatHumanDate(date))
                .append(VALUE_DELIMITER)
                .append(DateTimeUtils.formatTime(date))
                .append(VALUE_DELIMITER)
                .append(LEAGUE_LABEL)
                .append(tournament.getLeague())
                .append(VALUE_DELIMITER)
                .append(HALL_LABEL)
                .append(tournament.getHall());

        appendPlayers(body, tournament.getPlayers());
    }

    private static void appendPlayers(StringBuilder body, List<String> players) {
        if (players == null || players.isEmpty()) return;

        int middle = body.length() / 2;

        body.append(DELIMITER)
                .append(" ".repeat(middle))
                .append(ROSTER_DELIMITER);

        for (String player : players) {
            body.append(DELIMITER).append(player);
        }
    }
}