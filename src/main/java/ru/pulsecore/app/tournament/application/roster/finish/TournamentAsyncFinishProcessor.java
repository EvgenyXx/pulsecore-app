package ru.pulsecore.app.tournament.application.roster.finish;

import io.github.bucket4j.Bucket;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.nodes.Document;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import ru.pulsecore.app.shared.config.AsyncConfig;
import ru.pulsecore.app.shared.exception.SiteUnavailableException;
import ru.pulsecore.app.tournament.application.roster.canceled.TournamentCanceledAuditor;
import ru.pulsecore.app.tournament.application.roster.canceled.TournamentCancellationService;
import ru.pulsecore.app.tournament.application.roster.finish.stats.FinishResult;
import ru.pulsecore.app.tournament.application.roster.finish.stats.FinishStats;
import ru.pulsecore.app.tournament.domain.TournamentPage;
import ru.pulsecore.app.tournament.domain.enums.TournamentStatus;
import ru.pulsecore.app.tournament.infrastructure.cache.TournamentStatusCache;
import ru.pulsecore.app.tournament.infrastructure.config.RateLimiterConfig;
import ru.pulsecore.app.tournament.infrastructure.exception.TournamentNotFoundException;
import ru.pulsecore.app.tournament.infrastructure.exception.TournamentParseException;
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
    private final TournamentCanceledAuditor tournamentCanceledAuditor;
    private final TournamentCancellationService tournamentCancellationService;

    public TournamentAsyncFinishProcessor(DocumentLoader documentLoader,
                                          TournamentFinishService finishService,
                                          JsonTournamentParser jsonTournamentParser,
                                          JsonTournamentStatusParser jsonTournamentStatusParser,
                                          TournamentStatusCache tournamentStatusCache,
                                          @Qualifier(RateLimiterConfig.FINISH_RATE_LIMITER) Bucket finishRateLimiter, FinishStats finishStats, TournamentCanceledAuditor tournamentCanceledAuditor, TournamentCancellationService tournamentCancellationService) {
        this.documentLoader = documentLoader;
        this.finishService = finishService;
        this.jsonTournamentParser = jsonTournamentParser;
        this.jsonTournamentStatusParser = jsonTournamentStatusParser;
        this.tournamentStatusCache = tournamentStatusCache;
        this.finishRateLimiter = finishRateLimiter;
        this.finishStats = finishStats;
        this.tournamentCanceledAuditor = tournamentCanceledAuditor;
        this.tournamentCancellationService = tournamentCancellationService;
    }

    @Async(AsyncConfig.TOURNAMENT_EXECUTOR)
    public CompletableFuture<Void> processAsync(String link) {
        try {
            finishRateLimiter.asBlocking().consumeUninterruptibly(1);
            process(link);
        } catch (SiteUnavailableException e) {
            log.warn("{}Турнир пропущен {}", e.getMessage(), link);
        } catch (TournamentNotFoundException | TournamentParseException e) {
            log.warn(e.getMessage());
        } catch (Exception e) {
            log.error("Непредвиденная ошибка обработки турнира {}: {}", link, e.getMessage(), e);
        }

        return CompletableFuture.completedFuture(null);
    }

    private void process(String link) {

        if (tournamentStatusCache.isInProgress(link)) {
            finishStats.increment(FinishResult.IN_CACHE);
            return;
        }

        Document doc = documentLoader.load(link);

        TournamentPage page = jsonTournamentParser.parse(doc);
        if (page == null) {
            throw new TournamentParseException(link);
        }

        TournamentStatus status = jsonTournamentStatusParser.parseStatus(page);

        if (status == TournamentStatus.IN_PROGRESS) {
            tournamentStatusCache.setInProgress(link);
            finishStats.increment(FinishResult.IN_PROGRESS);
            return;
        }

        if (status == TournamentStatus.CANCELLED) {
            log.warn("Стартовавший турнир был отменен {}", link);
            tournamentCanceledAuditor.logCancelled(link);
            tournamentCancellationService.handleCancelled(link);
            finishStats.increment(FinishResult.CANCEL);
            return;
        }

        tournamentStatusCache.remove(link);
        finishStats.increment(FinishResult.FINISHED);
        finishService.handleFinished(link, page);
    }


}