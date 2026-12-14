package ru.pulsecore.app.shared.util;

import lombok.experimental.UtilityClass;
import ru.pulsecore.app.tournament.domain.entity.TournamentEntity;
import ru.pulsecore.app.tournament.infrastructure.util.DateTimeUtils;

@UtilityClass
public class TournamentEveningReminderMessageBuilder {

    public static final String TITLE = "Напоминание 🔔";

    public static final String HALL_LABEL = "Зал ";
    public static final String VALUE_DELIMITER = " · ";

    public static String buildBody(TournamentEntity tournament) {
        return DateTimeUtils.formatHumanDate(tournament.getDate().toString())
                + VALUE_DELIMITER + tournament.getTime()
                + VALUE_DELIMITER + HALL_LABEL + tournament.getHallNumber();
    }
}