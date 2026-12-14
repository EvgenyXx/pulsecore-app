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
public class TournamentCanceledMailMessageBuilder {

    public static final String TITLE = "Отмена турнира⚠️";

    public static final String DELIMITER = "\n";
    public static final String SECTION_DELIMITER = "\n\n";
    public static final String VALUE_DELIMITER = " · ";
    public static final String HALL_LABEL = "Зал ";

    public static String buildBody(
            TournamentEntity tournament,
            List<PlayerNotification> notifications,
            Map<UUID, PlayerData> playerMap
    ) {
        StringBuilder body = new StringBuilder();

        appendTournament(body, tournament);
        appendPlayers(body, notifications, playerMap);
        appendLink(body, tournament.getLink());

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
        body.append(SECTION_DELIMITER);

        for (PlayerNotification notification : notifications) {
            PlayerData player = playerMap.get(notification.getPlayerId());

            if (player == null || player.name() == null) continue;

            body.append(player.name()).append(DELIMITER);
        }
    }

    private static void appendLink(StringBuilder body, String link) {
        if (link == null || link.isBlank()) return;

        body.append(SECTION_DELIMITER).append(link);
    }
}