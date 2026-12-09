
package ru.pulsecore.app.tournament.application.earnings.sum;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import ru.pulsecore.app.player.api.dto.response.LastResultDto;
import ru.pulsecore.app.player.api.dto.response.SumResponse;
import ru.pulsecore.app.shared.api.player.PlayerTournamentClient;
import ru.pulsecore.app.shared.dto.response.PlayerData;
import ru.pulsecore.app.tournament.application.mapping.factory.TournamentResultFactory;
import ru.pulsecore.app.tournament.domain.entity.TournamentResultEntity;
import ru.pulsecore.app.tournament.infrastructure.cache.CacheEvictionService;
import ru.pulsecore.app.tournament.infrastructure.exception.InvalidDateRangeException;
import ru.pulsecore.app.tournament.infrastructure.exception.TournamentResultNotFoundException;
import ru.pulsecore.app.tournament.infrastructure.repository.TournamentResultRepository;
import ru.pulsecore.app.tournament.infrastructure.repository.projection.PeriodStatsProjection;
import java.time.LocalDate;
import java.util.UUID;



@Slf4j
@Service
@RequiredArgsConstructor
public class EarningsService {

    private final PlayerTournamentClient playerClient;
    private final TournamentResultRepository tournamentResultRepository;
    private final TournamentResultFactory resultMapper;
    private final CacheEvictionService cacheEvictionService;

    public LastResultDto getLastResult(UUID playerId) {
        PlayerData player = playerClient.getPlayerById(playerId);

        log.info("Игрок '{}' открыл последний результат", player.name());

        return tournamentResultRepository.getLastResult(playerId)
                .map(projection -> LastResultDto.builder()
                        .resultId(projection.getId())
                        .date(projection.getDate())
                        .amount(projection.getAmount())
                        .league(projection.getLeague())
                        .place(projection.getPlace())
                        .build())
                .orElse(null);
    }

    public void updateResult(Long id, Double amount, Double bonus) {
        TournamentResultEntity result = tournamentResultRepository.findById(id)
                .orElseThrow(() -> new TournamentResultNotFoundException(id));

        if (amount != null) {
            result.setAmount(amount);
        }
        if (bonus != null) {
            result.setBonus(bonus);
        }

        tournamentResultRepository.save(result);
        cacheEvictionService.evictHallOfFame();
        cacheEvictionService.evictAnalytics();
    }

    public SumResponse getSum(UUID playerId, LocalDate start, LocalDate end, int page, int size) {
        PlayerData player = playerClient.getPlayerById(playerId);

        if (start != null || end != null) {
            return getSumByCustomPeriod(player, start, end, page, size);
        }

        return getSumByDefaultPeriod(player, page, size);
    }

    private SumResponse getSumByCustomPeriod(PlayerData player, LocalDate start, LocalDate end, int page, int size) {
        LocalDate effectiveStart = resolveStartDate(player, start);
        LocalDate effectiveEnd = resolveEndDate(end);

        if (effectiveStart == null) {
            return resultMapper.toEmptySumResponse(player);
        }

        return calculateSum(player, effectiveStart, effectiveEnd, page, size);
    }

    private SumResponse getSumByDefaultPeriod(PlayerData player, int page, int size) {
        LocalDate start = player.earningsStartDate();

        if (start == null) {
            return resultMapper.toEmptySumResponse(player);
        }
        log.info("Игрок '{}' открыл статистику заработка: start={}",
        player.name(), start);
        return calculateSum(player, start, LocalDate.now(), page, size);
    }

    private SumResponse calculateSum(PlayerData player, LocalDate start, LocalDate end, int page, int size) {
        if (start.isAfter(end)) {
            throw new InvalidDateRangeException("Начальная дата не может быть позже конечной");
        }

        PeriodStatsProjection stats = tournamentResultRepository.getStats(
                player.id(), start, end
        );

        Page<TournamentResultEntity> pageResult =
                tournamentResultRepository.findByPlayerIdAndDateBetweenOrderByDateAsc(
                        player.id(),
                        start,
                        end,
                        PageRequest.of(page, size)
                );

        return resultMapper.toSumResponse(player, start, end, stats, pageResult);
    }

    private LocalDate resolveStartDate(PlayerData player, LocalDate start) {
        if (start != null) {
            return start;
        }
        return player.earningsStartDate();
    }

    private LocalDate resolveEndDate(LocalDate end) {
        if (end != null) {
            return end;
        }
        return LocalDate.now();
    }
}
