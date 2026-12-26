package ru.pulsecore.app.tournament.application.roster.finish;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Service;
import ru.pulsecore.app.tournament.application.roster.canceled.TournamentCanceledAuditor;
import ru.pulsecore.app.tournament.application.roster.canceled.TournamentCancellationService;
import ru.pulsecore.app.tournament.application.roster.finish.stats.FinishResult;
import ru.pulsecore.app.tournament.application.roster.finish.stats.FinishStats;
import ru.pulsecore.app.tournament.domain.TournamentPage;
import ru.pulsecore.app.tournament.domain.enums.TournamentStatus;
import ru.pulsecore.app.tournament.infrastructure.cache.TournamentStatusCache;
import ru.pulsecore.app.tournament.infrastructure.exception.TournamentParseException;
import ru.pulsecore.app.tournament.infrastructure.parser.DocumentLoader;
import ru.pulsecore.app.tournament.infrastructure.parser.JsonTournamentParser;
import ru.pulsecore.app.tournament.infrastructure.parser.JsonTournamentStatusParser;


@Service
@RequiredArgsConstructor
@Slf4j
public class TournamentFinishResolver {

    private final DocumentLoader documentLoader;
    private final TournamentFinishService finishService;
    private final JsonTournamentParser jsonTournamentParser;
    private final JsonTournamentStatusParser jsonTournamentStatusParser;
    private final TournamentStatusCache tournamentStatusCache;
    private final FinishStats finishStats;
    private final TournamentCanceledAuditor tournamentCanceledAuditor;
    private final TournamentCancellationService tournamentCancellationService;


    public void resolve(String link) {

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
