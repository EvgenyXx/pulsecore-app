package ru.pulsecore.app.tournament.application.mapping;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.pulsecore.app.player.api.dto.response.SumResponse;
import ru.pulsecore.app.tournament.domain.entity.TournamentResultEntity;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SumMapper {

    @Mapping(target = "date", expression = "java(entity.getDate().toString())")
    @Mapping(target = "amount", source = "amount")
    @Mapping(target = "resultId", source = "id")
    @Mapping(target = "hasRemoved", source = "hasRemoved")
    SumResponse.TournamentItem toItem(TournamentResultEntity entity);

    List<SumResponse.TournamentItem> toItems(List<TournamentResultEntity> entities);
}