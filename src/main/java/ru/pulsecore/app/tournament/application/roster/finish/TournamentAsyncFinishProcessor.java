package ru.pulsecore.app.tournament.application.roster.finish;

import io.github.bucket4j.Bucket;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.nodes.Document;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import ru.pulsecore.app.shared.config.AsyncConfig;
import ru.pulsecore.app.tournament.application.roster.finish.stats.FinishResult;
import ru.pulsecore.app.tournament.application.roster.finish.stats.FinishStats;
import ru.pulsecore.app.tournament.domain.TournamentPage;
import ru.pulsecore.app.tournament.domain.enums.TournamentStatus;
import ru.pulsecore.app.tournament.infrastructure.cache.TournamentStatusCache;
import ru.pulsecore.app.tournament.infrastructure.config.RateLimiterConfig;
import ru.pulsecore.app.tournament.infrastructure.exception.TournamentNotFoundException;
import ru.pulsecore.app.tournament.infrastructure.parser.DocumentLoader;
import ru.pulsecore.app.tournament.infrastructure.parser.JsonTournamentParser;
import ru.pulsecore.app.tournament.infrastructure.parser.JsonTournamentStatusParser;

import java.util.concurrent.CompletableFuture;


@Service
@Slf4j
public class TournamentAsyncFinishProcessor {

    private final DocumentLoader documentLoader;
    private final TournamentFinishService finishService;
    private final JsonTournamentParser jsonTournamentParser;
    private final JsonTournamentStatusParser jsonTournamentStatusParser;
    private final TournamentStatusCache tournamentStatusCache;
    private final Bucket finishRateLimiter;
    private final FinishStats finishStats;

    public TournamentAsyncFinishProcessor(DocumentLoader documentLoader,
                                          TournamentFinishService finishService,
                                          JsonTournamentParser jsonTournamentParser,
                                          JsonTournamentStatusParser jsonTournamentStatusParser,
                                          TournamentStatusCache tournamentStatusCache,
                                          @Qualifier(RateLimiterConfig.FINISH_RATE_LIMITER) Bucket finishRateLimiter, FinishStats finishStats) {
        this.documentLoader = documentLoader;
        this.finishService = finishService;
        this.jsonTournamentParser = jsonTournamentParser;
        this.jsonTournamentStatusParser = jsonTournamentStatusParser;
        this.tournamentStatusCache = tournamentStatusCache;
        this.finishRateLimiter = finishRateLimiter;
        this.finishStats = finishStats;
    }

    @Async(AsyncConfig.TOURNAMENT_EXECUTOR)
    public CompletableFuture<Void> processAsync(String link) {
        finishRateLimiter.asBlocking().consumeUninterruptibly(1);
        process(link);
        return CompletableFuture.completedFuture(null);
    }

    private void process(String link) {

        if (tournamentStatusCache.isInProgress(link)) {
            finishStats.increment(FinishResult.IN_CACHE);
            return;
        }

        Document doc = documentLoader.load(link);

        TournamentPage page = jsonTournamentParser.parse(doc);


        TournamentStatus status = jsonTournamentStatusParser.parseStatus(page);

        if (status == TournamentStatus.IN_PROGRESS) {
            tournamentStatusCache.setInProgress(link);
            finishStats.increment(FinishResult.IN_PROGRESS);
            return;
        }

        tournamentStatusCache.remove(link);
        finishStats.increment(FinishResult.FINISHED);

        try {
            finishService.handleFinished(link, page);
        } catch (TournamentNotFoundException e) {
            log.warn(e.getMessage());
        }
    }


}