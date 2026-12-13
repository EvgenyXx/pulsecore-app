//package ru.pulsecore.app.tournament.application.roster.change.remove;
//
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Component;
//import ru.pulsecore.app.notification.application.mail.MailType;
//import ru.pulsecore.app.notification.application.mail.context.PlayerReplacedContext;
//import ru.pulsecore.app.notification.application.mail.context.PlayerTransferredContext;
//import ru.pulsecore.app.shared.dispetcher.MailDispatcher;
//import ru.pulsecore.app.shared.dto.response.PlayerData;
//import ru.pulsecore.app.shared.dto.response.TournamentDto;
//import ru.pulsecore.app.shared.event.MailContent;
//import ru.pulsecore.app.tournament.application.roster.change.TransferInfo;
//import ru.pulsecore.app.tournament.infrastructure.util.DateTimeUtils;
//import ru.pulsecore.app.shared.util.PlayerNameUtils;
//
//@Slf4j
//@Component
//@RequiredArgsConstructor
//public class PlayerChangeNotificationPublisher {
//
//    private final MailDispatcher mailDispatcher;
//
//    public void sendReplacementNotification(PlayerData player, TournamentDto tournament) {
//        mailDispatcher.send(
//                player,
//                player.email(),
//                new MailContent(
//                        MailType.PLAYER_REPLACED,
//                        new PlayerReplacedContext(
//                                player.email(),
//                                tournament.getTitle(),
//                                DateTimeUtils.formatDate(tournament.getDate().getDate()),
//                                DateTimeUtils.formatTime(tournament.getDate().getDate()),
//                                tournament.getHall() != null ? tournament.getHall() : "—",
//                                tournament.getLeague() != null ? tournament.getLeague() : "—"
//                        )
//                )
//        );
//
//        log.info("Событие замены опубликовано: player={}", player.name());
//    }
//
//    public void sendTransferNotification(PlayerData player, TransferInfo transferInfo) {
//        mailDispatcher.send(
//                player,
//                player.email(),
//                new MailContent(
//                        MailType.PLAYER_TRANSFERRED,
//                        new PlayerTransferredContext(
//                                player.email(),
//                                PlayerNameUtils.extractFirstName(player.name()),
//                                transferInfo
//                        )
//                )
//        );
//
//        log.info("Событие переноса опубликовано: player={}", player.name());
//    }
//}