package ru.pulsecore.app.tournament.application.roster.finish;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.pulsecore.app.tournament.domain.TournamentPage;
import ru.pulsecore.app.tournament.infrastructure.cache.CacheEvictionService;

@Service
@RequiredArgsConstructor
public class TournamentFinishService {

    private final TournamentResultSaver resultSaver;
    private final CacheEvictionService cacheEvictionService;

    public void handleFinished(String link, TournamentPage page) {
        boolean saved = resultSaver.saveFinished(link, page);
        if (saved) {
            cacheEvictionService.evictHallOfFame();
            cacheEvictionService.evictAnalytics();
        }

    }
}