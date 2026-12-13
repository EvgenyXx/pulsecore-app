package ru.pulsecore.app.tournament.application.roster.change.notifier;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.pulsecore.app.notification.application.mail.MailType;
import ru.pulsecore.app.notification.application.mail.context.TournamentScheduleChangedContext;
import ru.pulsecore.app.shared.dispetcher.MailDispatcher;
import ru.pulsecore.app.shared.dto.response.PlayerData;
import ru.pulsecore.app.shared.event.MailContent;
import ru.pulsecore.app.shared.util.ScheduleChangePushMessageBuilder;
import ru.pulsecore.app.tournament.application.roster.change.TransferInfo;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;


@Component
@RequiredArgsConstructor
public class ScheduleChangeMailNotifier {

    private final MailDispatcher mailDispatcher;

    public void notifyPlayers(List<PlayerData> oldPlayers, TransferInfo info) {
        Map<UUID, MailContent> content = oldPlayers.stream()
                .collect(Collectors.toMap(PlayerData::id,
                        p -> new MailContent(
                                MailType.TOURNAMENT_SCHEDULE_CHANGED,
                                new TournamentScheduleChangedContext(p.email(),
                                        ScheduleChangePushMessageBuilder.TITLE,
                                        ScheduleChangePushMessageBuilder.buildBody(info)))));
        mailDispatcher.send(content);
    }
}