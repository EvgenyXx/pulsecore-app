package ru.pulsecore.app.tournament.application.leaderboard;

import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import ru.pulsecore.app.player.api.dto.response.DetailPeriod;
import ru.pulsecore.app.player.domain.enums.City;
import ru.pulsecore.app.shared.config.CacheNames;
import ru.pulsecore.app.tournament.application.mapping.helper.TopPlayerDetailsHelper;
import ru.pulsecore.app.tournament.domain.entity.TopPlayersView;
import ru.pulsecore.app.tournament.infrastructure.repository.TopPlayersViewRepository;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LeaderboardCacheService {

    private final TopPlayersViewRepository repository;
    private final TopPlayerDetailsHelper detailsHelper;

    @Cacheable(value = CacheNames.Leaderboard.TOP_ALL, key = CacheNames.Leaderboard.KEY_PERIOD_CITY)
    public List<TopPlayersView> getTopAll(String period, City city) {
        return repository.findByPeriodOrderByTotalDesc(period, city);
    }

    @Cacheable(value = CacheNames.Leaderboard.TOP_LEAGUE, key = CacheNames.Leaderboard.KEY_PERIOD_LEAGUE_CITY)
    public List<TopPlayersView> getTopByLeague(String period, String league, City city) {
        return repository.findByPeriodAndPrimaryLeagueOrderByTotalDesc(period, league, city);
    }

    public Map<UUID, DetailPeriod> getDetails(List<TopPlayersView> players, String period) {
        return detailsHelper.prepareDetails(players, period);
    }
}