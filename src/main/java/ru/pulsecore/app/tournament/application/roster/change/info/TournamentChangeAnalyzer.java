package ru.pulsecore.app.tournament.application.roster.change.info;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.pulsecore.app.shared.dto.response.PlayerData;
import ru.pulsecore.app.shared.dto.response.TournamentDto;
import ru.pulsecore.app.tournament.application.roster.change.remove.PlayerReplacementService;
import ru.pulsecore.app.tournament.domain.entity.TournamentEntity;
import ru.pulsecore.app.shared.api.player.PlayerTournamentClient;
import ru.pulsecore.app.tournament.infrastructure.repository.PlayerNotificationRepository;
import ru.pulsecore.app.tournament.infrastructure.repository.TournamentRepository;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class TournamentChangeAnalyzer {

    private final TournamentRepository tournamentRepository;
    private final PlayerNotificationRepository notificationRepository;
    private final PlayerTournamentClient playerClient;
    private final PlayerReplacementService replacementService;
    private final TournamentScheduleChangeService scheduleChangeService;

    public void analyze(TournamentDto newTournament, Map<String, List<TournamentDto>> allTournaments) {
        Optional<TournamentEntity> oldTournamentOpt = tournamentRepository
                .findByLink(newTournament.getLink());

        if (oldTournamentOpt.isEmpty()) {
            return;
        }

        TournamentEntity oldTournament = oldTournamentOpt.get();

        Set<UUID> oldPlayerIds = notificationRepository
                .findPlayerIdsByTournamentId(oldTournament.getId());


        List<PlayerData> oldPlayers = playerClient.getPlayerDataByIds(oldPlayerIds);

        boolean playersChanged = replacementService.processReplacement(
                oldPlayers, newTournament, oldTournament.getId(), allTournaments);

        if (!playersChanged) {
            scheduleChangeService.processScheduleChange(oldPlayers, oldTournament.getLink(), newTournament);
        }

        log.debug("Анализ: завершён для турнира={}", newTournament.getId());
    }
}