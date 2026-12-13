package ru.pulsecore.app.shared.util;

import lombok.experimental.UtilityClass;
import ru.pulsecore.app.shared.dto.response.PlayerData;
import ru.pulsecore.app.tournament.domain.entity.PlayerNotification;
import ru.pulsecore.app.tournament.domain.entity.TournamentEntity;
import ru.pulsecore.app.tournament.infrastructure.util.DateTimeUtils;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@UtilityClass
public class TournamentCanceledPushMessageBuilder {

    public static final String TITLE = "Отмена турнира⚠️";

    public static final String DELIMITER = "\n";
    public static final String VALUE_DELIMITER = " · ";
    public static final String PLAYER_DELIMITER = "       ";
    public static final String HALL_LABEL = "Зал ";

    public static String buildBody(
            TournamentEntity tournament,
            List<PlayerNotification> notifications,
            Map<UUID, PlayerData> playerMap
    ) {
        StringBuilder body = new StringBuilder();

        appendTournament(body, tournament);
        appendPlayers(body, notifications, playerMap);

        return body.toString().trim();
    }

    private static void appendTournament(StringBuilder body, TournamentEntity tournament) {
        String date = tournament.getDate() != null
                ? tournament.getDate().toString()
                : null;

        String time = tournament.getTime() != null
                ? tournament.getTime()
                : "?";

        body.append(DateTimeUtils.formatHumanDate(date))
                .append(VALUE_DELIMITER)
                .append(time)
                .append(VALUE_DELIMITER)
                .append(HALL_LABEL)
                .append(tournament.getHallNumber() != null
                        ? tournament.getHallNumber()
                        : "?");
    }

    private static void appendPlayers(
            StringBuilder body,
            List<PlayerNotification> notifications,
            Map<UUID, PlayerData> playerMap
    ) {
        List<String> players = notifications.stream()
                .map(notification -> playerMap.get(notification.getPlayerId()))
                .filter(player -> player != null && player.name() != null)
                .map(pd -> PlayerNameUtils.capitalize(pd.name()))
                .toList();

        if (players.isEmpty()) return;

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