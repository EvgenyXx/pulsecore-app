package ru.pulsecore.app.shared.api.tournament;

import ru.pulsecore.app.admin.api.dto.UpdateTournamentRequest;
import ru.pulsecore.app.shared.dto.response.AdminCalculateResponse;
import ru.pulsecore.app.shared.dto.response.AdminTournamentCityResponse;
import ru.pulsecore.app.shared.dto.response.AdminTournamentResponse;
import ru.pulsecore.app.shared.dto.response.MessageResponse;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;



public interface TournamentAdminClient {

    /**
     * Запускает фоновую синхронизацию турниров всех игроков выбранного города
     * за указанный период.
     *
     * @param city город игроков
     * @param from начальная дата
     * @param to   конечная дата
     * @return сообщение о запуске синхронизации
     */
    MessageResponse resyncCity(String city, LocalDate from, LocalDate to);

    /**
     * Пересчитывает заработок игрока за указанный период.
     *
     * @param name      имя игрока
     * @param startDate начальная дата (yyyy-MM-dd)
     * @param endDate   конечная дата (yyyy-MM-dd), если null — только startDate
     * @return результат с суммой, количеством турниров и списком
     */
    AdminCalculateResponse calculate(String name, String startDate, String endDate);


    /**
     * Удаляет все турниры выбранного игрока.
     *
     * @param playerId ID игрока
     * @return сообщение с количеством удалённых турниров
     */
    MessageResponse deleteAllTournaments(UUID playerId);

    /**
     * Перезагружает историю результатов игрока за указанный период в фоне.
     *
     * @param playerId ID игрока
     * @param from     с какой даты
     * @param to       по какую дату
     * @return сообщение о запуске перезагрузки
     */
    MessageResponse resyncPeriod(UUID playerId, LocalDate from, LocalDate to);

    List<AdminTournamentCityResponse> getTournamentsByDate(LocalDate date);


    AdminTournamentResponse updateTournament(Long id, UpdateTournamentRequest request);
}
