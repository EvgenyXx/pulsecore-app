package ru.pulsecore.app.tournament.application.compare;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.pulsecore.app.tournament.api.dto.response.SalaryH2HPlayerDto;
import ru.pulsecore.app.tournament.api.dto.response.SalaryH2HResponseDto;
import ru.pulsecore.app.tournament.application.compare.assembler.SalaryH2HAssembler;
import ru.pulsecore.app.tournament.infrastructure.repository.TournamentMatchRepository;
import ru.pulsecore.app.tournament.infrastructure.repository.TournamentResultRepository;
import ru.pulsecore.app.tournament.infrastructure.repository.projection.PlayerCompareResponse;
import ru.pulsecore.app.tournament.infrastructure.repository.projection.PlayerMatchStatsProjection;
import ru.pulsecore.app.tournament.infrastructure.repository.projection.PlayerTopStatsProjection;
import ru.pulsecore.app.tournament.infrastructure.util.DateTimeUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SalaryH2HService {

    private final TournamentResultRepository resultRepository;
    private final TournamentMatchRepository matchRepository;
    private final SalaryH2HAssembler assembler;

    public SalaryH2HResponseDto getSalaryH2H(String player1Name, String player2Name, LocalDate start, LocalDate end) {
        List<String> names = List.of(player1Name.toLowerCase(), player2Name.toLowerCase());

        LocalDateTime effectiveStart = start.atStartOfDay();
        LocalDateTime effectiveEnd = end.plusDays(1).atStartOfDay();

        List<PlayerCompareResponse> moneyStats = resultRepository.findPlayersForCompare(names, start, end);
        List<PlayerMatchStatsProjection> matchStats = matchRepository.findWinrateForCompare(names, effectiveStart, effectiveEnd);

        Set<UUID> playerIds = moneyStats.stream()
                .map(PlayerCompareResponse::getPlayerId)
                .collect(Collectors.toSet());

        Map<UUID, PlayerTopStatsProjection> placeStats = resultRepository
                .getStatsForPlayers(playerIds, start, end).stream()
                .collect(Collectors.toMap(
                        PlayerTopStatsProjection::getPlayerId,
                        Function.identity()
                ));

        SalaryH2HPlayerDto p1 = assembler.assemblePlayerDto(player1Name, moneyStats, matchStats, placeStats);
        SalaryH2HPlayerDto p2 = assembler.assemblePlayerDto(player2Name, moneyStats, matchStats, placeStats);

        double p1Amount = p1.getTotalAmount() != null ? p1.getTotalAmount() : 0.0;
        double p2Amount = p2.getTotalAmount() != null ? p2.getTotalAmount() : 0.0;

        double diff = p2Amount - p1Amount;
        p1.setAmountDiff(-diff);
        p2.setAmountDiff(diff);

        return SalaryH2HResponseDto.builder()
                .player1(p1)
                .player2(p2)
                .period(DateTimeUtils.formatPeriod(start, end))
                .build();
    }
}