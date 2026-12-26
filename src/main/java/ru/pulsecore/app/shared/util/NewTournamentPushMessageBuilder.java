package ru.pulsecore.app.shared.util;

import lombok.experimental.UtilityClass;
import ru.pulsecore.app.shared.dto.response.TournamentDto;
import ru.pulsecore.app.tournament.infrastructure.util.DateTimeUtils;

import java.util.List;

@UtilityClass
public class NewTournamentPushMessageBuilder {

    public static final String TITLE = "Новый турнир";

    public static final String DELIMITER = "\n";
    public static final String SECTION_DELIMITER = "\n\n";
    public static final String VALUE_DELIMITER = " · ";
    public static final String PLAYER_DELIMITER = "       ";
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
        List<String>players = tournament.getPlayers()
                        .stream().map(PlayerNameUtils::shortName).toList();
        body.append(DateTimeUtils.formatHumanDate(date))
                .append(VALUE_DELIMITER)
                .append(DateTimeUtils.formatTime(date))
                .append(VALUE_DELIMITER)
                .append(LEAGUE_LABEL)
                .append(tournament.getLeague())
                .append(VALUE_DELIMITER)
                .append(HALL_LABEL)
                .append(tournament.getHall());

        appendPlayers(body, players);
    }

    private static void appendPlayers(StringBuilder body, List<String> players) {
        if (players == null || players.isEmpty()) return;

        body.append(DELIMITER);

        for (int i = 0; i < players.size(); i += 2) {
            if (i > 0) {
                body.append(DELIMITER);
            }

            body.append(players.get(i));

            if (i + 1 < players.size()) {
                body.append(PLAYER_DELIMITER)
                        .append(players.get(i + 1));
            }
        }
    }
}