package ru.pulsecore.app.tournament.application.roster.finish;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.pulsecore.app.shared.dto.response.ResultDto;
import ru.pulsecore.app.tournament.domain.model.ParsedResult;
import ru.pulsecore.app.tournament.domain.entity.TournamentResultEntity;
import ru.pulsecore.app.tournament.infrastructure.repository.TournamentResultRepository;
import ru.pulsecore.app.tournament.infrastructure.util.PlayerIdentity;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;



@Service
@RequiredArgsConstructor
@Slf4j
public class TournamentResultPersistence {

    private final TournamentResultRepository tournamentResultRepository;


    @Transactional
    public void updateMissingPlaces(ParsedResult parsed, UUID playerId, String playerName) {

        Integer place = parsed.results().stream()
                .filter(result -> PlayerIdentity.isSamePlayer(playerName, result.getPlayer()))
                .map(ResultDto::getPlace)
                .filter(value -> value > 0)
                .findFirst()
                .orElse(null);

        if (place == null) {
            log.debug(
                    "Место не найдено: player={}, url={}",
                    playerName,
                    parsed.tournamentId()
            );
            return;
        }

        tournamentResultRepository.updateMissingPlace(
                playerId,
                parsed.tournamentId(),
                place
        );
    }

    @Transactional
    public void saveResults(List<TournamentResultEntity> entities) {
        List<TournamentResultEntity> toSave = new ArrayList<>();
        for (TournamentResultEntity entity : entities) {
            if (!tournamentResultRepository.existsByPlayerIdAndTournament_ExternalId(
                    entity.getPlayerId(), entity.getTournament().getExternalId())) {
                toSave.add(entity);
            }
        }
        tournamentResultRepository.saveAll(toSave);
        log.debug("Результаты: сохранено={}", toSave.size());

    }

}