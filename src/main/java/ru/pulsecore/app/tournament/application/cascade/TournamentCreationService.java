
package ru.pulsecore.app.tournament.application.cascade;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ru.pulsecore.app.tournament.application.factory.TournamentFactory;
import ru.pulsecore.app.tournament.domain.entity.TournamentEntity;
import ru.pulsecore.app.tournament.domain.model.ParsedResult;
import ru.pulsecore.app.tournament.infrastructure.repository.TournamentRepository;

@Service
@RequiredArgsConstructor
public class TournamentCreationService {

    private final TournamentRepository tournamentRepository;
    private final TournamentFactory tournamentFactory;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public TournamentEntity create(ParsedResult parsed, String url) {
        return tournamentRepository.saveAndFlush(
                tournamentFactory.createFromParsed(parsed, url)
        );
    }
}
