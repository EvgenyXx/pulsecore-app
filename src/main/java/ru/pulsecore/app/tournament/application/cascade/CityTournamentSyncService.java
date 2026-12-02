package ru.pulsecore.app.tournament.application.cascade;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.pulsecore.app.player.domain.enums.City;
import ru.pulsecore.app.player.infrastructure.repository.PlayerRepository;
import ru.pulsecore.app.player.infrastructure.repository.projection.PlayerSyncProjection;

import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CityTournamentSyncService {

    private final PlayerRepository playerRepository;
    private final TournamentSyncExecutor syncExecutor;

    public void syncCity(City city, YearMonth from, YearMonth to) {

        List<PlayerSyncProjection> players =
                playerRepository.findAllByCity(city);

        List<String>name = players.stream().map(PlayerSyncProjection::getName).toList();
        log.info("Запуск синхронизации города {}. Игроков: {}", city, name);

        for (PlayerSyncProjection player : players) {
            syncExecutor.runAsync(
                    player.getId(),
                    player.getName(),
                    from,
                    to
            );
        }

        log.info("Задачи синхронизации города {} отправлены в очередь", city);
    }
}