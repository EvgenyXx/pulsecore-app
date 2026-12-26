package ru.pulsecore.app.tournament.application.roster.finish;

import io.github.bucket4j.Bucket;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import ru.pulsecore.app.shared.config.AsyncConfig;
import ru.pulsecore.app.shared.exception.SiteUnavailableException;
import ru.pulsecore.app.tournament.infrastructure.config.RateLimiterConfig;
import ru.pulsecore.app.tournament.infrastructure.exception.PageNotFoundException;
import ru.pulsecore.app.tournament.infrastructure.exception.TournamentNotFoundException;
import ru.pulsecore.app.tournament.infrastructure.exception.TournamentParseException;

import java.util.concurrent.CompletableFuture;


@Service
@Slf4j
public class TournamentAsyncFinishProcessor {

    private final Bucket finishRateLimiter;
    private final TournamentFinishResolver tournamentFinishResolver;


    public TournamentAsyncFinishProcessor(@Qualifier(RateLimiterConfig.FINISH_RATE_LIMITER) Bucket finishRateLimiter,
                                          TournamentFinishResolver tournamentFinishResolver) {
        this.finishRateLimiter = finishRateLimiter;
        this.tournamentFinishResolver = tournamentFinishResolver;
    }


    @Async(AsyncConfig.TOURNAMENT_EXECUTOR)
    public CompletableFuture<Void> processAsync(String link) {
        try {
            finishRateLimiter.asBlocking().consumeUninterruptibly(1);
            tournamentFinishResolver.resolve(link);
        } catch (SiteUnavailableException e) {
            log.warn("{}Турнир пропущен {}", e.getMessage(), link);
        } catch (PageNotFoundException | TournamentNotFoundException | TournamentParseException e) {
            log.warn(e.getMessage());
        } catch (Exception e) {
            log.error("Непредвиденная ошибка обработки турнира {}: {}", link, e.getMessage(), e);
        }

        return CompletableFuture.completedFuture(null);
    }

}