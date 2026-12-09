package ru.pulsecore.app.tournament.application.analytics;

import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import ru.pulsecore.app.shared.config.CacheNames;
import ru.pulsecore.app.player.api.dto.response.AnalyticsResponse;
import ru.pulsecore.app.player.api.dto.response.BestTimeResponse;
import ru.pulsecore.app.player.api.dto.response.DailyIncomeResponse;
import ru.pulsecore.app.player.api.dto.response.MonthlyIncomeResponse;
import ru.pulsecore.app.tournament.infrastructure.repository.PlayerAnalyticsRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AnalyticsFacade {

    private final LeagueAnalyticsService leagueAnalyticsService;
    private final TournamentIncomeService tournamentIncomeService;
    private final PlayerAnalyticsRepository playerAnalyticsRepository;

    @Cacheable(value = CacheNames.Analytics.ANALYTICS,
            key = CacheNames.Keys.PLAYER_ID + " + ':' + #month")
    public AnalyticsResponse getAnalytics(UUID playerId, int days) {
        return leagueAnalyticsService.getAnalytics(playerId, days);
    }

    @Cacheable(value = CacheNames.Analytics.MONTHLY_INCOME,
            key = CacheNames.Keys.PLAYER_ID + " + ':' + #year")
    public MonthlyIncomeResponse getMonthlyIncome(UUID playerId, int year) {
        return tournamentIncomeService.getMonthlyIncome(playerId, year);
    }

    @Cacheable(value = CacheNames.Analytics.DAILY_INCOME,
            key = CacheNames.Keys.PLAYER_ID + " + ':' + #year + ':' + #month")
    public DailyIncomeResponse getDailyIncome(UUID playerId, int year, int month) {
        return tournamentIncomeService.getDailyIncome(playerId, year, month);
    }

    @Cacheable(value = CacheNames.Analytics.BEST_TIME,
            key = CacheNames.Keys.PLAYER_ID + " + ':' + #start + ':' + #end")
    public List<BestTimeResponse> getBestTime(UUID playerId, LocalDate start, LocalDate end) {
        return playerAnalyticsRepository.getBestTime(playerId, start, end);
    }
}