package ru.pulsecore.app.shared.util;

import lombok.experimental.UtilityClass;
import ru.pulsecore.app.tournament.domain.entity.TournamentEntity;

@UtilityClass
public class TournamentHourReminderMessageBuilder {

    public static final String TITLE = "Напоминание 🔔";

    public static final String BODY_PREFIX = "Через час начало турнира";
    public static final String HALL_LABEL = "Зал ";
    public static final String VALUE_DELIMITER = " · ";

    public static String buildBody(TournamentEntity tournament) {
        return BODY_PREFIX
                + VALUE_DELIMITER + HALL_LABEL + tournament.getHallNumber();
    }
}