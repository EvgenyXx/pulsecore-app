package ru.pulsecore.app.shared.util;


import lombok.experimental.UtilityClass;

@UtilityClass
public class PushMessageBuilder {



    public static String buildCancelledBody(String date, String time) {
        return "Турнир отменён\n\n"
                + "Дата: " + date + "\n"
                + "Время: " + time + "\n\n"
                + "PulseCore";
    }


    public static final String SUBSCRIPTION_EXPIRING_BODY = """
            Завтра истекает срок действия подписки.
            
             Push-уведомления будут отключены.
             Продлите подписку, чтобы продолжить получать уведомления о турнирах.
            
            PulseCore""";

    public static String buildHourReminderBody(String time) {
        return "Начало в " + time + ".";
    }

    public static String buildEveningReminderBody(String time) {
        return "Начало в " + time + ".";
    }


}