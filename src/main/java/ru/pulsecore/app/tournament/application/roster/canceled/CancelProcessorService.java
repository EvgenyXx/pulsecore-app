package ru.pulsecore.app.tournament.application.roster.canceled;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.pulsecore.app.tournament.infrastructure.circuit.MastersApiCircuitBreaker;
import ru.pulsecore.app.tournament.infrastructure.repository.TournamentRepository;

import java.util.List;


@Slf4j
@Service
@RequiredArgsConstructor
public class CancelProcessorService {

    private final TournamentCanceledService tournamentCanceledService;
    private final TournamentRepository tournamentRepository;
    private final MastersApiCircuitBreaker breaker;

    public void processCanceled() {
        if (breaker.isBlocked()) {
            log.warn("Клиент недоступен.До разблокировки:{} минут", breaker.remainingBlock().toMinutes());
            return;
        }
        List<String> links = tournamentRepository.findNotStartedForCancelLinks();
        log.info("Началась проверка отмененых и битых турниров в количестве:{}", links.size());
        for (String link : links) {
            if (breaker.isBlocked()) {
                log.warn("Клиент недопустпен оставшиеся турниры пропущены");
                break;
            }
            tournamentCanceledService.processLink(link);
        }


    }
}
