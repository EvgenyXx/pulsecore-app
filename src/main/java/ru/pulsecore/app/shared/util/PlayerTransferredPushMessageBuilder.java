package ru.pulsecore.app.shared.util;

import lombok.experimental.UtilityClass;
import ru.pulsecore.app.shared.dto.response.TournamentDto;
import ru.pulsecore.app.tournament.application.roster.change.TransferInfo;
import ru.pulsecore.app.tournament.infrastructure.util.DateTimeUtils;

import java.util.List;


@UtilityClass
public class PlayerTransferredPushMessageBuilder {


    public static final String TITLE = "Изменение в турнире⚠️";

    public static final String DELIMITER = "\n";
    public static final String ARROW_DOWN = "↓";

    public static String buildBody(TransferInfo info) {
        StringBuilder body = new StringBuilder();

        String fromLine = formatTournamentLine(info.from());
        String toLine = formatTournamentLine(info.to());

        int maxLength = Math.max(fromLine.length(), toLine.length());

        int centerPosition = Math.max(0, (maxLength / 2) + 8);

        body.append("Вы были перенесены с турнира").append(DELIMITER);
        body.append(fromLine).append(DELIMITER);

        body.append(" ".repeat(centerPosition)).append(ARROW_DOWN).append(DELIMITER);

        body.append(toLine).append(DELIMITER).append(DELIMITER);

        appendPlayers(body, info.to().getPlayers());

        return body.toString().trim();
    }

    private static String formatTournamentLine(TournamentDto tournament) {
        String date = tournament.getDate() != null ? tournament.getDate().getDate() : null;
        if (date == null) return "Данные о турнире отсутствуют";

        return String.format("Лига %s, %s, %s, Зал: %s",
                tournament.getLeague(),
                DateTimeUtils.formatDate(date),
                DateTimeUtils.formatTime(date),
                tournament.getHall()
        );
    }

    private static void appendPlayers(StringBuilder body, List<String> players) {
        if (players == null || players.isEmpty()) return;

        for (String player : players) {
            body.append(player).append(DELIMITER);
        }
    }
}