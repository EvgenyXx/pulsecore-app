
package ru.pulsecore.app.tournament.application.admin;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.pulsecore.app.shared.api.player.PlayerTournamentClient;
import ru.pulsecore.app.shared.dto.response.AdminTournamentCityResponse;
import ru.pulsecore.app.shared.dto.response.PlayerData;
import ru.pulsecore.app.shared.enums.City;
import ru.pulsecore.app.tournament.application.mapping.helper.AdminTournamentAssembler;
import ru.pulsecore.app.tournament.domain.entity.PlayerNotification;
import ru.pulsecore.app.tournament.domain.entity.TournamentEntity;
import ru.pulsecore.app.tournament.domain.entity.TournamentResultEntity;
import ru.pulsecore.app.tournament.infrastructure.repository.TournamentRepository;
import ru.pulsecore.app.tournament.infrastructure.repository.TournamentResultRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminTournamentQueryService {

    private final TournamentRepository tournamentRepository;
    private final TournamentResultRepository tournamentResultRepository;
    private final AdminTournamentAssembler assembler;
    private final PlayerTournamentClient playerClient;

    @Transactional(readOnly = true)
    public List<AdminTournamentCityResponse> getTournamentsByDate(LocalDate date) {
        log.debug("Запрос турниров по дате: {}", date);

        List<TournamentEntity> tournaments =
                tournamentRepository.findByDateOrderByTimeAsc(date);

        if (tournaments.isEmpty()) {
            return List.of();
        }

        List<PlayerData> players = loadPlayers(tournaments);
        List<TournamentResultEntity> results = loadResults(tournaments);

        return groupByCity(tournaments, players, results);
    }

    private List<PlayerData> loadPlayers(List<TournamentEntity> tournaments) {
        Set<UUID> playerIds = tournaments.stream()
                .flatMap(tournament -> tournament.getNotifications().stream())
                .map(PlayerNotification::getPlayerId)
                .collect(Collectors.toSet());

        if (playerIds.isEmpty()) {
            return List.of();
        }

        return playerClient.getPlayerDataByIds(playerIds);
    }

    private List<TournamentResultEntity> loadResults(List<TournamentEntity> tournaments) {
        List<Long> tournamentIds = tournaments.stream()
                .map(TournamentEntity::getId)
                .toList();

        return tournamentResultRepository.findByTournamentIds(tournamentIds);
    }

    private List<AdminTournamentCityResponse> groupByCity(
            List<TournamentEntity> tournaments,
            List<PlayerData> players,
            List<TournamentResultEntity> results
    ) {
        Map<City, List<TournamentEntity>> grouped = new EnumMap<>(City.class);
        List<TournamentEntity> unknownCity = new ArrayList<>();

        for (TournamentEntity tournament : tournaments) {
            Integer hallNumber = tournament.getHallNumber();

            if (hallNumber == null) {
                unknownCity.add(tournament);
                log.warn("У турнира {} отсутствует номер зала", tournament.getId());
                continue;
            }

            City city = City.fromHallNumber(hallNumber);

            grouped.computeIfAbsent(city, ignored -> new ArrayList<>())
                    .add(tournament);
        }

        List<AdminTournamentCityResponse> response = new ArrayList<>();

        for (City city : City.values()) {
            List<TournamentEntity> cityTournaments = grouped.get(city);

            if (cityTournaments == null) {
                continue;
            }

            response.add(new AdminTournamentCityResponse(
                    city,
                    assembler.assemble(
                            cityTournaments,
                            players,
                            filterResults(cityTournaments, results)
                    )
            ));
        }

        if (!unknownCity.isEmpty()) {
            response.add(new AdminTournamentCityResponse(
                    null,
                    assembler.assemble(
                            unknownCity,
                            players,
                            filterResults(unknownCity, results)
                    )
            ));
        }

        return List.copyOf(response);
    }

    private List<TournamentResultEntity> filterResults(
            List<TournamentEntity> tournaments,
            List<TournamentResultEntity> results
    ) {
        Set<Long> tournamentIds = tournaments.stream()
                .map(TournamentEntity::getId)
                .collect(Collectors.toSet());

        return results.stream()
                .filter(result -> tournamentIds.contains(result.getTournament().getId()))
                .toList();
    }
}
