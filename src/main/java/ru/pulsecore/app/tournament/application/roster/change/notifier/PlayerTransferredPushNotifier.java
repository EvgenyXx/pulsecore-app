package ru.pulsecore.app.tournament.application.roster.change.notifier;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.pulsecore.app.shared.dispetcher.PushDispatcher;
import ru.pulsecore.app.shared.dto.response.PlayerData;
import ru.pulsecore.app.shared.event.PushContent;
import ru.pulsecore.app.shared.util.PlayerTransferredPushMessageBuilder;
import ru.pulsecore.app.tournament.application.roster.change.TransferInfo;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PlayerTransferredPushNotifier {

    public static final String TITLE = "Изменение в турнире⚠️";
    private final PushDispatcher pushDispatcher;

    public void notify(PlayerData player, TransferInfo info) {
        Map<UUID, PushContent> content = new HashMap<>();

        content.put(player.id(), new PushContent(
                TITLE,
                PlayerTransferredPushMessageBuilder.buildBody(info),
                info.to().getLink()
        ));

        pushDispatcher.send(content);
    }
}