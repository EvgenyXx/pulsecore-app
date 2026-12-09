
package ru.pulsecore.app.tournament.application.leaderboard;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.pulsecore.app.player.api.dto.response.DetailPeriod;
import ru.pulsecore.app.player.api.dto.response.TopLeagueResponse;
import ru.pulsecore.app.shared.enums.City;
import ru.pulsecore.app.shared.dto.response.PlayerData;
import ru.pulsecore.app.tournament.application.mapping.TopLeagueMapper;
import ru.pulsecore.app.tournament.domain.entity.TopPlayersView;
import ru.pulsecore.app.shared.api.player.PlayerTournamentClient;
import java.util.List;
import java.util.Map;
import java.util.UUID;



@Slf4j
@Service
@RequiredArgsConstructor
public class LeaderboardService {

    private final LeaderboardCacheService cacheService;
    private final PlayerTournamentClient playerClient;
    private final TopLeagueMapper mapper;

    public TopLeagueResponse getTopAllLeagues(String period, City city, UUID playerId) {
        PlayerData player = playerClient.getPlayerById(playerId);

        log.info("Игрок '{}' открыл общий рейтинг: period={}, city={}", player.name(), period, city);

        List<TopPlayersView> all = cacheService.getTopAll(period, city);
        Map<UUID, DetailPeriod> details = cacheService.getDetails(all, period);

        return mapper.toLeagueResponse(all, playerId, details);
    }

    public TopLeagueResponse getTopByLeague(String period, String league, City city, UUID playerId) {
        PlayerData player = playerClient.getPlayerById(playerId);

        log.info("Игрок '{}' открыл рейтинг лиги: league={}, period={}, city={}", player.name(), league, period, city);

        List<TopPlayersView> players = cacheService.getTopByLeague(period, league, city);
        Map<UUID, DetailPeriod> details = cacheService.getDetails(players, period);

        boolean leagueMatch = league.equals(player.primaryLeague());
        boolean cityMatch = city == null || city == player.city();

        if (!leagueMatch || !cityMatch) {
            return mapper.toLeagueResponseWithoutPlayer(players, details);
        }

        return mapper.toLeagueResponse(players, playerId, details);
    }
}
