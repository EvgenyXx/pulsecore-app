package ru.pulsecore.app.player.application.subscription;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.pulsecore.app.shared.dispetcher.PushDispatcher;
import ru.pulsecore.app.shared.event.PushContent;
import ru.pulsecore.app.shared.util.SubscriptionExpiringPushMessageBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubscriptionExpiringPushNotifier {

    private static final String PROFILE_URL = "/dashboard#/profile";

    private final PushDispatcher pushDispatcher;

    public void send(Set<UUID> playerIds, LocalDate expiresDate) {
        String body = SubscriptionExpiringPushMessageBuilder.buildBody(
                LocalDateTime.of(expiresDate, LocalTime.MAX)
        );

        pushDispatcher.send(PushContent.sameForAll(
                playerIds,
                SubscriptionExpiringPushMessageBuilder.TITLE,
                body,
                PROFILE_URL
        ));
    }
}