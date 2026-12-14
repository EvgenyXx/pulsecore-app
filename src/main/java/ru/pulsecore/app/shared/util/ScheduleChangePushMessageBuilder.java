package ru.pulsecore.app.shared.util;

import lombok.experimental.UtilityClass;
import ru.pulsecore.app.tournament.application.roster.change.TransferInfo;
import ru.pulsecore.app.tournament.infrastructure.util.DateTimeUtils;

import java.util.ArrayList;
import java.util.List;

@UtilityClass
public class ScheduleChangePushMessageBuilder {

    public static final String TITLE = "Изменение в турнире⚠️";

    public static final String TIME_LABEL = "Время: ";
    public static final String DATE_LABEL = "Дата: ";
    public static final String HALL_LABEL = "Зал: ";
    public static final String LEAGUE_LABEL = "Лига: ";
    public static final String ARROW = " → ";
    public static final String DELIMITER = "\n";
    public static final String VALUE_DELIMITER = " · ";

    public static String buildBody(TransferInfo info) {
        List<String> changes = new ArrayList<>();

        if (info.timeChanged()) {
            String oldTime = DateTimeUtils.formatTime(info.from().getDate().getDate());
            String newTime = DateTimeUtils.formatTime(info.to().getDate().getDate());
            changes.add(TIME_LABEL + oldTime + ARROW + newTime);
        }

        if (info.dateChanged()) {
            String oldDate = DateTimeUtils.formatDate(info.from().getDate().getDate());
            String newDate = DateTimeUtils.formatDate(info.to().getDate().getDate());
            changes.add(DATE_LABEL + oldDate + ARROW + newDate);
        }

        if (info.hallChanged()) {
            changes.add(HALL_LABEL + info.from().getHall() + ARROW + info.to().getHall());
        }

        if (info.leagueChanged()) {
            changes.add(LEAGUE_LABEL + info.from().getLeague() + ARROW + info.to().getLeague());
        }

        return buildHeader(info)
                + DELIMITER
                + "Изменилось:"
                + DELIMITER
                + String.join(DELIMITER, changes);
    }

    private static String buildHeader(TransferInfo info) {
        String rawDate = info.from().getDate().getDate();

        return DateTimeUtils.formatHumanDate(rawDate)
                + VALUE_DELIMITER + DateTimeUtils.formatTime(rawDate)
                + VALUE_DELIMITER + "Лига " + info.from().getLeague()
                + VALUE_DELIMITER + "Зал " + info.from().getHall();
    }
}