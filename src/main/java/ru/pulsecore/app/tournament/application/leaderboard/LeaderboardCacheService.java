package ru.pulsecore.app.tournament.application.leaderboard;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
import java.util.stream.Collectors;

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

    @Cacheable(value = CacheNames.Leaderboard.DETAILS, key = CacheNames.Leaderboard.KEY_PERIOD_CITY_DETAILS)
    public Map<String, DetailPeriod> getDetails(List<TopPlayersView> players, String period, City city) {
        log.debug("Запрос к БД: детали игроков (period={}, city={}, players={})", period, city, players.size());

        return detailsHelper.prepareDetails(players, period).entrySet().stream()
                .collect(Collectors.toMap(
                        e -> e.getKey().toString(),
                        Map.Entry::getValue
                ));
    }
}