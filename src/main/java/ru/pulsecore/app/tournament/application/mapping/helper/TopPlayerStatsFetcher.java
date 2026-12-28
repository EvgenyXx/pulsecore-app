package ru.pulsecore.app.tournament.application.mapping.helper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.pulsecore.app.tournament.domain.entity.TopPlayersView;
import ru.pulsecore.app.tournament.infrastructure.repository.TournamentMatchRepository;
import ru.pulsecore.app.tournament.infrastructure.repository.TournamentResultRepository;
import ru.pulsecore.app.tournament.infrastructure.repository.projection.LeagueStatProjection;
import ru.pulsecore.app.tournament.infrastructure.repository.projection.PlayerLeaguePlaceStatsProjection;
import ru.pulsecore.app.tournament.infrastructure.repository.projection.PlayerMatchStatsProjection;
import ru.pulsecore.app.tournament.infrastructure.repository.projection.PlayerTopStatsProjection;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class TopPlayerStatsFetcher {

    private final TournamentResultRepository resultRepository;
    private final TournamentMatchRepository matchRepository;

    public Set<UUID> ids(List<TopPlayersView> players) {
        return players.stream()
                .map(TopPlayersView::getPlayerId)
                .collect(Collectors.toSet());
    }

    public List<String> names(List<TopPlayersView> players) {
        return players.stream()
                .map(p -> p.getName().toLowerCase())
                .toList();
    }

    public Map<UUID, PlayerTopStatsProjection> moneyStats(Set<UUID> ids, LocalDate start, LocalDate end) {
        return resultRepository.getStatsForPlayers(ids, start, end).stream()
                .collect(Collectors.toMap(PlayerTopStatsProjection::getPlayerId, Function.identity()));
    }

    public Map<UUID, List<PlayerLeaguePlaceStatsProjection>> leaguePlaceStats(Set<UUID> ids, LocalDate start, LocalDate end) {
        return resultRepository.getPlaceStatsByLeague(ids, start, end).stream()
                .collect(Collectors.groupingBy(PlayerLeaguePlaceStatsProjection::getPlayerId));
    }

    public Map<String, PlayerMatchStatsProjection> matchStats(List<String> names, LocalDate start, LocalDate end) {
        LocalDateTime startDateTime = start.atStartOfDay();
        LocalDateTime endDateTime = end.plusDays(1).atStartOfDay();

        return matchRepository.getMatchStatsByPlayerNames(names, startDateTime, endDateTime).stream()
                .collect(Collectors.toMap(
                        p -> p.getPlayerName().toLowerCase(),
                        Function.identity(),
                        (existing, replacement) -> existing
                ));
    }

    public Map<String, Double> leagueAvgCheck(LocalDate start, LocalDate end) {
        return resultRepository.getAllLeaguesStatsByPeriod(start, end).stream()
                .filter(s -> s.getLeague() != null && s.getAvg() != null)
                .collect(Collectors.toMap(
                        LeagueStatProjection::getLeague,
                        LeagueStatProjection::getAvg,
                        (a, b) -> a
                ));
    }
}