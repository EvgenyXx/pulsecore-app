package ru.pulsecore.app.tournament.application.calculation.league;

import org.springframework.stereotype.Component;
import ru.pulsecore.app.tournament.domain.enums.LegacyMatchStage;
import ru.pulsecore.app.tournament.domain.enums.Place;
import ru.pulsecore.app.tournament.domain.model.Match;

@Component
public class PlacementCalculator {

    public int calculatePlace(Match match) {

        if (match == null) {
            return 0;
        }

        if (LegacyMatchStage.FINAL.matches(match.getStage())) {
            if (match.winnerOf().equals(match.getPlayer1())) {
                return Place.FIRST.getValue();
            }
            return Place.SECOND.getValue();
        }

        if (LegacyMatchStage.THIRD_PLACE.matches(match.getStage())) {
            if (match.winnerOf().equals(match.getPlayer1())) {
                return Place.THIRD.getValue();
            }
            return Place.FOURTH.getValue();
        }

        return 0;
    }
}