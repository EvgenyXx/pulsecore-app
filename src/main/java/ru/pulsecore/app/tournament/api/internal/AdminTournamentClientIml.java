package ru.pulsecore.app.tournament.api.internal;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.pulsecore.app.admin.api.dto.UpdateTournamentRequest;
import ru.pulsecore.app.shared.api.tournament.TournamentAdminClient;
import ru.pulsecore.app.shared.dto.response.AdminCalculateResponse;
import ru.pulsecore.app.shared.dto.response.AdminTournamentCityResponse;
import ru.pulsecore.app.shared.dto.response.AdminTournamentResponse;
import ru.pulsecore.app.shared.dto.response.MessageResponse;
import ru.pulsecore.app.tournament.application.admin.AdminCalculateService;
import ru.pulsecore.app.tournament.application.admin.AdminTournamentManagementService;
import ru.pulsecore.app.tournament.application.admin.AdminTournamentQueryService;
import ru.pulsecore.app.tournament.application.admin.AdminTournamentUpdateService;
import ru.pulsecore.app.tournament.application.cascade.CityTournamentSyncService;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;




@Service
@RequiredArgsConstructor
public class AdminTournamentClientIml implements TournamentAdminClient {

    private final AdminTournamentManagementService adminTournamentManagementService;
    private final AdminCalculateService adminCalculateService;
    private final AdminTournamentQueryService adminTournamentQueryService;
    private final AdminTournamentUpdateService adminTournamentUpdateService;
    private final CityTournamentSyncService cityTournamentSyncService;

    @Override
    public MessageResponse resyncCity(String city, LocalDate from, LocalDate to) {
        cityTournamentSyncService.syncCity(
                city,
                YearMonth.from(from),
                YearMonth.from(to)
        );

        return new MessageResponse("Синхронизация мест для города: " + city);
    }

    @Override
    public AdminCalculateResponse calculate(String name, String startDate, String endDate) {
        return adminCalculateService.calculate(name, startDate, endDate);
    }

    @Override
    public MessageResponse deleteAllTournaments(UUID playerId) {
        int deleted = adminTournamentManagementService.deleteAllTournaments(playerId);
        return new MessageResponse("Удалено турниров: " + deleted);
    }

    @Override
    public MessageResponse resyncPeriod(UUID playerId, LocalDate from, LocalDate to) {
        adminTournamentManagementService.resyncPeriod(playerId, from, to);
        return new MessageResponse("Загрузка турниров запущена в фоне: " + from + " – " + to);
    }


    @Override
    public List<AdminTournamentCityResponse> getTournamentsByDate(LocalDate date) {
        return adminTournamentQueryService.getTournamentsByDate(date);
    }


    @Override
    public AdminTournamentResponse updateTournament(Long id, UpdateTournamentRequest request) {
        return adminTournamentUpdateService.update(id, request);
    }
}
