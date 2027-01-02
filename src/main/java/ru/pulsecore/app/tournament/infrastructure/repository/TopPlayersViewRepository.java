
package ru.pulsecore.app.tournament.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.pulsecore.app.shared.enums.City;
import ru.pulsecore.app.tournament.domain.entity.TopPlayersView;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface TopPlayersViewRepository extends JpaRepository<TopPlayersView, UUID> {

    @Query("SELECT t FROM TopPlayersView t WHERE t.period = :period AND t.tournaments > 0 " +
            "AND (:city IS NULL OR t.city = :city) " +
            "ORDER BY t.total DESC")
    List<TopPlayersView> findByPeriodOrderByTotalDesc(
            @Param("period") String period,
            @Param("city") City city
    );

    @Query("SELECT t FROM TopPlayersView t WHERE t.period = :period AND t.primaryLeague = :league AND t.tournaments > 0 " +
            "AND (:city IS NULL OR t.city = :city) " +
            "ORDER BY t.total DESC")
    List<TopPlayersView> findByPeriodAndPrimaryLeagueOrderByTotalDesc(
            @Param("period") String period,
            @Param("league") String league,
            @Param("city") City city
    );

    @Query(value = """
            SELECT player_id, name, primary_league, NULL::varchar AS period,
                   city, total, tournaments
            FROM top_players_by_period(:start, :end)
            WHERE tournaments > 0
              AND (:city IS NULL OR city = :city)
            ORDER BY total DESC
            """, nativeQuery = true)
    List<TopPlayersView> findTopByPeriod(
            @Param("start") LocalDate start,
            @Param("end") LocalDate end,
            @Param("city") String city
    );

    @Query(value = """
            SELECT player_id, name, primary_league, NULL::varchar AS period,
                   city, total, tournaments
            FROM top_players_by_period(:start, :end)
            WHERE tournaments > 0
              AND primary_league = :league
              AND (:city IS NULL OR city = :city)
            ORDER BY total DESC
            """, nativeQuery = true)
    List<TopPlayersView> findTopByPeriodAndLeague(
            @Param("start") LocalDate start,
            @Param("end") LocalDate end,
            @Param("league") String league,
            @Param("city") String city
    );
}
