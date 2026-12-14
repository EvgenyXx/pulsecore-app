package ru.pulsecore.app.player.application.subscription;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.pulsecore.app.player.domain.Subscription;
import ru.pulsecore.app.player.infrastructure.repository.SubscriptionRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionExpiryProcessor {

    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionQueryService subscriptionQueryService;
    private final SubscriptionExpiringPushNotifier subscriptionExpiringPushNotifier;


    @Transactional
    public void processDeactivatedSubscription() {
        List<Subscription> expired = subscriptionQueryService.findExpired();
        List<Subscription> save = new ArrayList<>();

        for (Subscription sub : expired) {
            sub.setActive(false);
            save.add(sub);
        }

        subscriptionRepository.saveAll(save);

        if (!expired.isEmpty()) {
            log.info("Деактивировано {} просроченных подписок", expired.size());
        }
    }

    public void processCheckingSubscription() {
        Set<UUID> expiringIds = subscriptionQueryService
                .findExpiringPlayerIds(LocalDate.now().plusDays(1));

        if (expiringIds.isEmpty()) return;

        subscriptionExpiringPushNotifier.send(expiringIds, LocalDate.now().plusDays(1));
    }
}