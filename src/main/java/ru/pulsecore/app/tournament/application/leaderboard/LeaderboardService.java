package ru.pulsecore.app.tournament.application.leaderboard;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.pulsecore.app.player.api.dto.response.DetailPeriod;
import ru.pulsecore.app.player.api.dto.response.TopLeagueResponse;
import ru.pulsecore.app.player.domain.enums.City;
import ru.pulsecore.app.shared.dto.response.PlayerData;
import ru.pulsecore.app.tournament.application.mapping.TopLeagueMapper;
import ru.pulsecore.app.tournament.domain.entity.TopPlayersView;
import ru.pulsecore.app.shared.api.player.PlayerTournamentClient;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeaderboardService {

    private final LeaderboardCacheService cacheService;
    private final PlayerTournamentClient playerClient;
    private final TopLeagueMapper mapper;

    public TopLeagueResponse getTopAllLeagues(String period, City city, UUID playerId) {
        List<TopPlayersView> all = cacheService.getTopAll(period, city);
        Map<UUID, DetailPeriod> details = convertToUuidMap(cacheService.getDetails(all, period, city));
        return mapper.toLeagueResponse(all, playerId, details);
    }

    public TopLeagueResponse getTopByLeague(String period, String league, City city, UUID playerId) {
        PlayerData player = playerClient.getPlayerById(playerId);
        List<TopPlayersView> players = cacheService.getTopByLeague(period, league, city);
        Map<UUID, DetailPeriod> details = convertToUuidMap(cacheService.getDetails(players, period, city));

        boolean leagueMatch = league.equals(player.primaryLeague());
        boolean cityMatch = (city == null || city == player.city());

        if (!leagueMatch || !cityMatch) {
            return mapper.toLeagueResponseWithoutPlayer(players, details);
        }

        return mapper.toLeagueResponse(players, playerId, details);
    }

    private Map<UUID, DetailPeriod> convertToUuidMap(Map<String, DetailPeriod> details) {
        return details.entrySet().stream()
                .collect(Collectors.toMap(
                        e -> UUID.fromString(e.getKey()),
                        Map.Entry::getValue
                ));
    }
}