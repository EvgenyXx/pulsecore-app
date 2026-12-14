package ru.pulsecore.app.shared.util;

import lombok.experimental.UtilityClass;
import ru.pulsecore.app.tournament.infrastructure.util.DateTimeUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@UtilityClass
public class SubscriptionExpiringPushMessageBuilder {

    public static final String TITLE = "Подписка скоро закончится";

    private static final String VALUE_DELIMITER = " в ";
    private static final String TIME_PATTERN = "HH:mm";

    public static String buildBody(LocalDateTime expiresAt) {
        return DateTimeUtils.formatHumanDate(expiresAt.toLocalDate().toString())
                + VALUE_DELIMITER
                + expiresAt.toLocalTime().format(DateTimeFormatter.ofPattern(TIME_PATTERN))
                + " истекает срок действия подписки.\n"
                + "Уведомления будут отключены.\n"
                + "Продлите подписку, чтобы продолжить получать уведомления о турнирах.";
    }
}