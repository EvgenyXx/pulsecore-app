package ru.pulsecore.app.tournament.application.mapping.helper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.pulsecore.app.player.api.dto.response.DetailPeriod;
import ru.pulsecore.app.tournament.domain.entity.TopPlayersView;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class TopPlayerDetailsHelper {

    private final TopPlayerPeriodResolver periodResolver;
    private final TopPlayerStatsFetcher fetcher;
    private final TopPlayerDetailFactory factory;

    public Map<UUID, DetailPeriod> prepareDetails(List<TopPlayersView> players, String period) {
        LocalDate end = LocalDate.now();
        LocalDate start = periodResolver.resolveStart(period, end);
        return prepareDetails(players, start, end);
    }

    public Map<UUID, DetailPeriod> prepareDetails(List<TopPlayersView> players, LocalDate start, LocalDate end) {
        if (players == null || players.isEmpty()) {
            return Map.of();
        }

        var ids = fetcher.ids(players);
        var names = fetcher.names(players);

        var moneyStats = fetcher.moneyStats(ids, start, end);
        var leaguePlaceStats = fetcher.leaguePlaceStats(ids, start, end);
        var matchStats = fetcher.matchStats(names, start, end);
        var leagueAvgCheck = fetcher.leagueAvgCheck(start, end);

        return players.stream().collect(Collectors.toMap(
                TopPlayersView::getPlayerId,
                view -> factory.create(view, moneyStats, leaguePlaceStats, matchStats, leagueAvgCheck)
        ));
    }
}