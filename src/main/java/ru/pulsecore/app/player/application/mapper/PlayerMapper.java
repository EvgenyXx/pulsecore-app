package ru.pulsecore.app.player.application.mapper;

import org.mapstruct.*;
import ru.pulsecore.app.admin.api.dto.UpdatePlayerRequest;
import ru.pulsecore.app.player.api.dto.response.AuthResponse;
import ru.pulsecore.app.player.api.dto.response.PlayerProfileResponse;
import ru.pulsecore.app.player.domain.Player;
import ru.pulsecore.app.player.infrastructure.repository.projection.PlayerDataProjection;
import ru.pulsecore.app.player.infrastructure.repository.projection.PlayerLastLoginProjection;
import ru.pulsecore.app.shared.dto.response.LastLoginResponse;
import ru.pulsecore.app.shared.dto.response.PlayerData;
import ru.pulsecore.app.shared.util.PlayerNameUtils;


@Mapper(componentModel = "spring", imports = PlayerNameUtils.class)
public interface PlayerMapper {

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "earningsStartDate", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_NULL)
    void updateEntity(UpdatePlayerRequest request, @MappingTarget Player entity);

    @Mapping(target = "hasActiveSubscription", expression = "java(player.hasActiveSubscription())")
    PlayerData toData(Player player);

    @Mapping(target = "name", expression = "java(PlayerNameUtils.capitalize(projection.getName()))")
    PlayerData toData(PlayerDataProjection projection);

    PlayerProfileResponse toProfileResponse(Player player);

    AuthResponse toAuthResponse(Player player);

    LastLoginResponse toLastLoginResponse(PlayerLastLoginProjection playerLastLoginProjection);
}