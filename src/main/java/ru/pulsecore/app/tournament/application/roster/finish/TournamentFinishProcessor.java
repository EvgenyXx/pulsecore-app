package ru.pulsecore.app.tournament.application.roster.finish;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.pulsecore.app.tournament.application.roster.finish.stats.FinishStats;
import ru.pulsecore.app.tournament.infrastructure.repository.TournamentRepository;
import java.util.List;
import java.util.concurrent.CompletableFuture;



@Service
@RequiredArgsConstructor
@Slf4j
public class TournamentFinishProcessor {

    private final TournamentAsyncFinishProcessor asyncProcessor;
    private final TournamentRepository tournamentRepository;
    private final FinishStats finishStats;


    @Transactional
    public void processFinish() {
        List<String>links = tournamentRepository.findStartedNotFinishedLinks();
        finishStats.clear();
        List<CompletableFuture<Void>> futures = links.stream()
                .map(asyncProcessor::processAsync)
                .toList();
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        finishStats.logSummary();
    }
}