package ru.pulsecore.app.player.api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LastResultDto {

    private Long resultId;
    private String date;
    private Double amount;
    private Integer place;
    private String league;
}