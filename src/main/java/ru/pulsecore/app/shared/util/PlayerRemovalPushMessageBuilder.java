
package ru.pulsecore.app.shared.util;

import ru.pulsecore.app.shared.dto.response.TournamentDto;
import ru.pulsecore.app.tournament.infrastructure.util.DateTimeUtils;

public final class PlayerRemovalPushMessageBuilder {

    public static final String TITLE = "Произошла замена⚠️";
    private static final String DELIMITER = "\n";
    private static final String LEAGUE_LABEL = "Лига ";

    private PlayerRemovalPushMessageBuilder() {
    }

    public static String buildBody(TournamentDto tournament) {
        String rawDate = tournament.getDate().getDate();

        String date = DateTimeUtils.formatHumanDate(rawDate);
        String time = DateTimeUtils.formatTime(rawDate);

        String league;

        if (tournament.getLeague() != null) {
            league = LEAGUE_LABEL + tournament.getLeague();
        } else {
            league = "—";
        }

        return date + " · " + time + " · " + league
                + DELIMITER
                + "Вы больше не участвуете в этом турнире.";
    }
}
