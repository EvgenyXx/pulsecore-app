
package ru.pulsecore.app.player.api.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record UpdateLeaderboardPeriodRequest(

        @NotNull(message = "Необходимо указать дату начала периода")
        LocalDate start,

        @NotNull(message = "Необходимо указать дату окончания периода")
        LocalDate end

) {

    @AssertTrue(message = "Дата начала не может быть позже даты окончания")
    public boolean isPeriodValid() {
        if (start == null || end == null) {
            return true;
        }

        return !start.isAfter(end);
    }
}
