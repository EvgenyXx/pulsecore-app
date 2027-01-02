package ru.pulsecore.app.tournament.application.leaderboard;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.pulsecore.app.player.api.dto.response.DetailPeriod;
import ru.pulsecore.app.player.api.dto.response.TopLeagueResponse;
import ru.pulsecore.app.shared.enums.City;
import ru.pulsecore.app.shared.dto.response.PlayerData;
import ru.pulsecore.app.tournament.application.mapping.TopLeagueMapper;
import ru.pulsecore.app.tournament.domain.entity.TopPlayersView;
import ru.pulsecore.app.shared.api.player.PlayerTournamentClient;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LeaderboardService {

    private final LeaderboardCacheService cacheService;
    private final PlayerTournamentClient playerClient;
    private final TopLeagueMapper mapper;
    private final LeaderboardPeriodResolver periodResolver;


//    public TopLeagueResponse getTopAllLeagues(String period, City city, UUID playerId) {
//        List<TopPlayersView> all = cacheService.getTopAll(period, city);
//        Map<UUID, DetailPeriod> details = cacheService.getDetails(all, period);
//        return mapper.toLeagueResponse(all, playerId, details);
//    }
//
//    public TopLeagueResponse getTopByLeague(String period, String league, City city, UUID playerId) {
//        PlayerData player = playerClient.getPlayerById(playerId);
//        List<TopPlayersView> players = cacheService.getTopByLeague(period, league, city);
//        Map<UUID, DetailPeriod> details = cacheService.getDetails(players, period);
//        boolean leagueMatch = league.equals(player.primaryLeague());
//        boolean cityMatch = city == null || city == player.city();
//        if (!leagueMatch || !cityMatch) {
//            return mapper.toLeagueResponseWithoutPlayer(players, details);
//        }
//
//        return mapper.toLeagueResponse(players, playerId, details);
//    }


    public TopLeagueResponse getTopAllLeagues(String period, LocalDate start, LocalDate end, City city, UUID playerId) {
        LeaderboardPeriod resolved = periodResolver.resolvePeriod(period, start, end);

        List<TopPlayersView> all;

        if (resolved.isCustom()) {
            all = cacheService.getTopCustom(resolved.start(), resolved.end(), city);
        } else {
            all = cacheService.getTopAll(resolved.code(), city);
        }

        Map<UUID, DetailPeriod> details = cacheService.getDetails(all, resolved);
        return mapper.toLeagueResponse(all, playerId, details);
    }

    public TopLeagueResponse getTopByLeague(String period, LocalDate start, LocalDate end, String league, City city, UUID playerId) {
        LeaderboardPeriod resolved = periodResolver.resolvePeriod(period, start, end);

        PlayerData player = playerClient.getPlayerById(playerId);

        List<TopPlayersView> players;

        if (resolved.isCustom()) {
            players = cacheService.getTopCustomByLeague(resolved.start(), resolved.end(), league, city);
        } else {
            players = cacheService.getTopByLeague(resolved.code(), league, city);
        }

        Map<UUID, DetailPeriod> details = cacheService.getDetails(players, resolved);

        boolean leagueMatch = league.equals(player.primaryLeague());
        boolean cityMatch = city == null || city == player.city();

        if (!leagueMatch || !cityMatch) {
            return mapper.toLeagueResponseWithoutPlayer(players, details);
        }

        return mapper.toLeagueResponse(players, playerId, details);
    }
}