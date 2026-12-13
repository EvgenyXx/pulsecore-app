package ru.pulsecore.app.shared.util;


import lombok.experimental.UtilityClass;

@UtilityClass
public class PushMessageBuilder {


    public static final String SUBSCRIPTION_EXPIRING_BODY = """
            Завтра истекает срок действия подписки.
            
             Push-уведомления будут отключены.
             Продлите подписку, чтобы продолжить получать уведомления о турнирах.
            
            PulseCore""";




}