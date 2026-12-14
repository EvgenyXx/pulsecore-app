
package ru.pulsecore.app.tournament.application.roster.change.notifier;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.pulsecore.app.notification.application.mail.MailType;
import ru.pulsecore.app.notification.application.mail.context.PlayerReplacedContext;
import ru.pulsecore.app.shared.dispetcher.MailDispatcher;
import ru.pulsecore.app.shared.dto.response.PlayerData;
import ru.pulsecore.app.shared.dto.response.TournamentDto;
import ru.pulsecore.app.shared.event.MailContent;
import ru.pulsecore.app.tournament.infrastructure.util.DateTimeUtils;

@Component
@RequiredArgsConstructor
public class PlayerReplacedMailNotifier {

    private final MailDispatcher mailDispatcher;

    public void notify(PlayerData player, TournamentDto tournament) {
        mailDispatcher.send(
                player,
                player.email(),
                new MailContent(
                        MailType.PLAYER_REPLACED,
                        new PlayerReplacedContext(
                                player.email(),
                                tournament.getLink(),
                                DateTimeUtils.formatDate(tournament.getDate().getDate()),
                                DateTimeUtils.formatTime(tournament.getDate().getDate()),
                                tournament.getHall() != null ? tournament.getHall() : "—",
                                tournament.getLeague() != null ? tournament.getLeague() : "—"
                        )
                )
        );
    }
}
