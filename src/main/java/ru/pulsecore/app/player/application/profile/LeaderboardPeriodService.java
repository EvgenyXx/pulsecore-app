
package ru.pulsecore.app.player.application.profile;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.pulsecore.app.player.api.dto.request.UpdateLeaderboardPeriodRequest;
import ru.pulsecore.app.player.application.player.PlayerSearchService;
import ru.pulsecore.app.player.domain.Player;
import ru.pulsecore.app.shared.dto.response.MessageResponse;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LeaderboardPeriodService {

    private final PlayerSearchService playerSearchService;

    @Transactional
    public MessageResponse deleteLeaderBoardDate(UUID playerId){
        Player player = playerSearchService.getById(playerId);
        player.setLeaderboardPeriodStart(null);
        player.setLeaderboardPeriodEnd(null);
        return new MessageResponse("Даты кастомного периода успешно удалены");
    }


    @Transactional
    public void updatePeriod(UUID playerId, UpdateLeaderboardPeriodRequest request) {
        Player player = playerSearchService.getById(playerId);
        player.setLeaderboardPeriodStart(request.start());
        player.setLeaderboardPeriodEnd(request.end());
    }

    @Transactional(readOnly = true)
    public LeaderboardPeriod getPeriod(UUID playerId) {
        Player player = playerSearchService.getById(playerId);

        return new LeaderboardPeriod(
                player.getLeaderboardPeriodStart(),
                player.getLeaderboardPeriodEnd()
        );
    }

    public record LeaderboardPeriod(
            java.time.LocalDate start,
            java.time.LocalDate end
    ) {
    }
}
