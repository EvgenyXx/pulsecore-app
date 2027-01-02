package ru.pulsecore.app.tournament.application.leaderboard;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import ru.pulsecore.app.player.api.dto.response.DetailPeriod;
import ru.pulsecore.app.shared.config.CacheNames;
import ru.pulsecore.app.shared.enums.City;
import ru.pulsecore.app.tournament.application.mapping.helper.TopPlayerDetailsHelper;
import ru.pulsecore.app.tournament.domain.entity.TopPlayersView;
import ru.pulsecore.app.tournament.infrastructure.repository.TopPlayersViewRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeaderboardCacheService {

    private final TopPlayersViewRepository repository;
    private final TopPlayerDetailsHelper detailsHelper;

    @Cacheable(value = CacheNames.Leaderboard.TOP_ALL, key = CacheNames.Leaderboard.KEY_PERIOD_CITY)
    public List<TopPlayersView> getTopAll(String period, City city) {
        log.debug("Запрос к БД: топ всех лиг (period={}, city={})", period, city);
        return repository.findByPeriodOrderByTotalDesc(period, city);
    }

    @Cacheable(value = CacheNames.Leaderboard.TOP_LEAGUE, key = CacheNames.Leaderboard.KEY_PERIOD_LEAGUE_CITY)
    public List<TopPlayersView> getTopByLeague(String period, String league, City city) {
        log.debug("Запрос к БД: топ по лиге (period={}, league={}, city={})", period, league, city);
        return repository.findByPeriodAndPrimaryLeagueOrderByTotalDesc(period, league, city);
    }

    @Cacheable(value = CacheNames.Leaderboard.TOP_CUSTOM, key = CacheNames.Leaderboard.KEY_CUSTOM_CITY)
    public List<TopPlayersView> getTopCustom(LocalDate start, LocalDate end, City city) {
        log.debug("Запрос к БД: топ всех лиг за период {}..{} (city={})", start, end, city);

        String cityName = null;
        if (city != null) {
            cityName = city.name();
        }

        return repository.findTopByPeriod(start, end, cityName);
    }

    @Cacheable(value = CacheNames.Leaderboard.TOP_CUSTOM_LEAGUE, key = CacheNames.Leaderboard.KEY_CUSTOM_LEAGUE_CITY)
    public List<TopPlayersView> getTopCustomByLeague(LocalDate start, LocalDate end, String league, City city) {
        log.debug("Запрос к БД: топ по лиге за период {}..{} (league={}, city={})", start, end, league, city);

        String cityName = null;
        if (city != null) {
            cityName = city.name();
        }

        return repository.findTopByPeriodAndLeague(start, end, league, cityName);
    }

    public Map<UUID, DetailPeriod> getDetails(List<TopPlayersView> players, LeaderboardPeriod period) {
        return detailsHelper.prepareDetails(players, period.start(), period.end());
    }
}