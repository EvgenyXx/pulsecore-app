package ru.pulsecore.app.tournament.application.mapping.factory;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import ru.pulsecore.app.player.api.dto.response.SumResponse;
import ru.pulsecore.app.shared.dto.response.PlayerData;
import ru.pulsecore.app.shared.dto.response.ResultDto;
import ru.pulsecore.app.shared.util.PlayerNameUtils;
import ru.pulsecore.app.tournament.domain.entity.TournamentEntity;
import ru.pulsecore.app.tournament.domain.entity.TournamentResultEntity;
import ru.pulsecore.app.tournament.infrastructure.repository.projection.PeriodStatsProjection;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Component
public class TournamentResultFactory {

    public TournamentResultEntity buildEntity(UUID playerId, TournamentEntity tournament, ResultDto r,
                                               double bonus, boolean hasRemoved, String league) {
        return TournamentResultEntity.builder()
                .playerId(playerId)
                .playerName(r.getPlayer())
                .amount((double) r.getTotal())
                .date(LocalDate.parse(r.getDate()))
                .tournament(tournament)
                .isNight(bonus > 0)
                .bonus(bonus)
                .hasRemoved(hasRemoved)
                .league(league)
                .place(r.getPlace() > 0 ? r.getPlace() : null)
                .build();
    }

    public SumResponse toSumResponse(PlayerData player, LocalDate start, LocalDate end,
                                     PeriodStatsProjection stats, Page<TournamentResultEntity> pageResult) {
        return SumResponse.builder()
                .playerName(PlayerNameUtils.capitalize(player.name()))
                .start(start.toString())
                .end(end.toString())
                .sum(stats != null ? stats.getSum() : 0)
                .average(stats != null ? stats.getAverage() : 0)
                .count(stats != null ? stats.getCount() : 0)
                .tournaments(toTournamentItems(pageResult.getContent()))
                .totalPages(pageResult.getTotalPages())
                .currentPage(pageResult.getNumber())
                .totalElements(pageResult.getTotalElements())
                .build();
    }

    public SumResponse toEmptySumResponse(PlayerData player) {
        return SumResponse.builder()
                .playerName(PlayerNameUtils.capitalize(player.name()))
                .sum(0.0)
                .average(0.0)
                .count(0L)
                .tournaments(List.of())
                .totalPages(0)
                .currentPage(0)
                .totalElements(0)
                .build();
    }

    private List<SumResponse.TournamentItem> toTournamentItems(List<TournamentResultEntity> entities) {
        return entities.stream()
                .map(e -> SumResponse.TournamentItem.builder()
                        .date(e.getDate().toString())
                        .amount(e.getAmount())
                        .resultId(e.getId())
                        .hasRemoved(e.isHasRemoved())
                        .build())
                .toList();
    }
}