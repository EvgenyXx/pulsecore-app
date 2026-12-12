package ru.pulsecore.app.shared.util;

import lombok.experimental.UtilityClass;
import ru.pulsecore.app.tournament.application.roster.change.TransferInfo;
import ru.pulsecore.app.tournament.infrastructure.util.DateTimeUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@UtilityClass
public class ScheduleChangePushMessageBuilder {

    public static final String TIME_LABEL = "Время: ";
    public static final String DATE_LABEL = "Дата: ";
    public static final String HALL_LABEL = "Зал: ";
    public static final String LEAGUE_LABEL = "Лига: ";
    public static final String ARROW = " → ";
    public static final String DELIMITER = "\n";
    public static final String TODAY = "Сегодня";
    public static final String TOMORROW = "Завтра";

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

        String header = buildHeader(info);
        return header + DELIMITER + String.join(DELIMITER, changes);
    }

    private static String buildHeader(TransferInfo info) {
        String rawDate = info.from().getDate().getDate();
        String date = formatHumanDate(rawDate);
        String time = DateTimeUtils.formatTime(rawDate);
        String league = info.to().getLeague() != null ? "Лига " + info.to().getLeague() : "";

        return date + " в " + time + " (" + league + "):";
    }

    private static String formatHumanDate(String rawDate) {
        String dateOnly = rawDate.split(" ")[0];
        LocalDate tournamentDate = LocalDate.parse(dateOnly);
        LocalDate today = LocalDate.now();

        if (tournamentDate.isEqual(today)) {
            return TODAY;
        }
        if (tournamentDate.isEqual(today.plusDays(1))) {
            return TOMORROW;
        }
        return DateTimeUtils.formatDate(rawDate);
    }
}