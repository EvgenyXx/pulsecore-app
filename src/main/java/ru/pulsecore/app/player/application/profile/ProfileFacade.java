package ru.pulsecore.app.player.application.profile;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.pulsecore.app.player.api.dto.request.UpdateLeaderboardPeriodRequest;
import ru.pulsecore.app.player.api.dto.response.NotificationsStatusResponse;
import ru.pulsecore.app.player.api.dto.response.PlayerProfileResponse;
import ru.pulsecore.app.player.application.player.PlayerSearchService;
import ru.pulsecore.app.player.domain.Player;
import ru.pulsecore.app.player.infrastructure.exception.QrCodeGenerationException;
import ru.pulsecore.app.shared.dto.response.MessageResponse;

import java.time.LocalDate;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProfileFacade {


    private final PasswordService passwordService;
    private final UpdatePlayerService updatePlayerService;
    private final PlayerNotificationService playerNotificationService;
    private final ThemeService themeService;
    private final QrCodeService qrCodeService;
    private final PlayerSearchService playerSearchService;
    private final LeaderboardPeriodService leaderboardPeriodService;


    public MessageResponse deleteDate(UUID playerId){
        return leaderboardPeriodService.deleteLeaderBoardDate(playerId);
    }

    public void updateLeaderboardPeriod(UUID playerId, UpdateLeaderboardPeriodRequest request) {
        leaderboardPeriodService.updatePeriod(playerId, request);
    }

    public LeaderboardPeriodService.LeaderboardPeriod getLeaderboardPeriod(UUID playerId) {
        return leaderboardPeriodService.getPeriod(playerId);
    }


    public void verifyPassword(UUID id, String rawPassword) {
        passwordService.verifyPassword(id, rawPassword);
    }

    public MessageResponse changePassword(UUID playerId, String oldPassword, String newPassword) {
        passwordService.changePassword(playerId, oldPassword, newPassword);
        return new MessageResponse("Пароль успешно изменен");
    }

    public PlayerProfileResponse updateProfile(UUID id, String email) {
        return updatePlayerService.updateProfile(id, email);
    }

    public MessageResponse toggleNotifications(UUID playerId, boolean enabled) {
        playerNotificationService.setNotificationsEnabled(playerId, enabled);
        return new MessageResponse(enabled ? "Уведомления включены" : "Уведомления отключены");
    }

    public NotificationsStatusResponse getNotificationsStatus(UUID playerId) {
        return new NotificationsStatusResponse(playerNotificationService.isNotificationsEnabled(playerId));
    }

    public void setTheme(String playerId, String theme) {
        themeService.setTheme(UUID.fromString(playerId), theme);//??
    }

    public byte[] generateQrCode() {
        try {
            return qrCodeService.generateQrCode();
        } catch (Exception e) {
            throw new QrCodeGenerationException();
        }
    }


    @Transactional
    public void updateEarningsStartDate(UUID uuid, @NotNull LocalDate localDate) {
        Player player = playerSearchService.getById(uuid);
        player.setEarningsStartDate(localDate);
        log.info("Обновление даты для: {} дата: {}", player.getName(), localDate);

    }
}
