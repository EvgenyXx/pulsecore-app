package ru.pulsecore.app.shared.util;

import lombok.experimental.UtilityClass;
import ru.pulsecore.app.tournament.application.roster.change.TransferInfo;

@UtilityClass
public class PlayerTransferredMailMessageBuilder {

    public static final String TITLE = "Изменение в турнире⚠️";

    public static String buildBody(TransferInfo info) {
        return PlayerTransferredPushMessageBuilder.buildBody(info);
    }
}