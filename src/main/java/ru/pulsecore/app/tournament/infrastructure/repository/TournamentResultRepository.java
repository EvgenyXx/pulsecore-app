package ru.pulsecore.app.tournament.infrastructure.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.pulsecore.app.tournament.domain.entity.TournamentResultEntity;
import ru.pulsecore.app.tournament.infrastructure.repository.projection.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public interface TournamentResultRepository extends JpaRepository<TournamentResultEntity, Long> {

    @Modifying
    @Query("""
            UPDATE TournamentResultEntity r
            SET r.place = :place
            WHERE r.playerId = :playerId
              AND r.tournament.externalId = :externalId
              AND r.place IS NULL
            """)
    int updateMissingPlace(
            @Param("playerId") UUID playerId,
            @Param("externalId") Long externalId,
            @Param("place") Integer place
    );


    @Query(value = """
            SELECT
                player_id AS playerId,
                league AS league,
                COUNT(*) FILTER (WHERE place = 1) AS firstPlaces,
                COUNT(*) FILTER (WHERE place = 2) AS secondPlaces,
                COUNT(*) FILTER (WHERE place = 3) AS thirdPlaces,
                COUNT(*) FILTER (WHERE place = 4) AS fourthPlaces
            FROM tournament_results
            WHERE player_id IN (:playerIds)
              AND date BETWEEN :start AND :end
              AND place BETWEEN 1 AND 4
            GROUP BY player_id, league
            """, nativeQuery = true)
    List<PlayerLeaguePlaceStatsProjection> getPlaceStatsByLeague(
            @Param("playerIds") Set<UUID> playerIds,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end
    );


    @Query(value = """
            SELECT
                player_id AS playerId,
                COUNT(id) AS tournaments,
                COALESCE(SUM(amount), 0) AS totalAmount,
                CAST(ROUND(CAST(COALESCE(AVG(amount), 0) AS numeric), 0) AS double precision) AS averageAmount,
                COUNT(*) FILTER (WHERE place = 1) AS firstPlaces,
                COUNT(*) FILTER (WHERE place = 2) AS secondPlaces,
                COUNT(*) FILTER (WHERE place = 3) AS thirdPlaces,
                COUNT(*) FILTER (WHERE place = 4) AS fourthPlaces
            FROM tournament_results
            WHERE player_id IN (:playerIds)
              AND date BETWEEN :start AND :end
            GROUP BY player_id
            """, nativeQuery = true)
    List<PlayerTopStatsProjection> getStatsForPlayers(
            @Param("playerIds") Set<UUID> playerIds,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end
    );

    @Query(value = """
                SELECT player_id AS playerId, league
                FROM (
                    SELECT player_id, league, ROW_NUMBER() OVER (
                        PARTITION BY player_id ORDER BY cnt DESC, last_date DESC
                    ) AS rn
                    FROM (
                        SELECT player_id, league, COUNT(*) AS cnt, MAX(date) AS last_date
                        FROM (
                            SELECT player_id, league, date,
                                   ROW_NUMBER() OVER (PARTITION BY player_id ORDER BY date DESC) AS rn2
                            FROM tournament_results
                            WHERE player_id IN (:playerIds)
                        ) ranked
                        WHERE rn2 <= 7
                        GROUP BY player_id, league
                    ) grouped
                ) ranked2
                WHERE rn = 1 AND league IS NOT NULL
            """, nativeQuery = true)
    List<PrimaryLeagueProjection> findPrimaryLeagues(@Param("playerIds") Set<UUID> playerIds);

    @Modifying
    @Query("DELETE FROM TournamentResultEntity t WHERE t.playerId = :playerId")
    int deleteByPlayerId(@Param("playerId") UUID playerId);

    @Query("SELECT DAY(tr.date) as day, COALESCE(SUM(tr.amount), 0) as total, COUNT(tr) as count " +
            "FROM TournamentResultEntity tr " +
            "WHERE tr.playerId = :playerId AND tr.date BETWEEN :start AND :end " +
            "GROUP BY DAY(tr.date) " +
            "ORDER BY DAY(tr.date)")
    List<DailyIncomeProjection> getDailyIncome(@Param("playerId") UUID playerId,
                                               @Param("start") LocalDate start,
                                               @Param("end") LocalDate end);

    @Query("SELECT CONCAT(CAST(YEAR(tr.date) AS string), '-', LPAD(CAST(MONTH(tr.date) AS string), 2, '0')) as month, " +
            "SUM(tr.amount) as total, COUNT(tr) as count, AVG(tr.amount) as average " +
            "FROM TournamentResultEntity tr " +
            "WHERE tr.playerId = :playerId AND tr.date >= :since AND YEAR(tr.date) = :year " +
            "GROUP BY YEAR(tr.date), MONTH(tr.date) " +
            "ORDER BY MONTH(tr.date) ASC")
    List<MonthlyIncomeProjection> getMonthlyIncome(@Param("playerId") UUID playerId,
                                                   @Param("since") LocalDate since,
                                                   @Param("year") int year);

    @Query("SELECT tr.league as league, COUNT(tr) as count, SUM(tr.amount) as sum, AVG(tr.amount) as avg " +
            "FROM TournamentResultEntity tr " +
            "WHERE tr.date >= :since " +
            "GROUP BY tr.league " +
            "ORDER BY SUM(tr.amount) DESC")
    List<LeagueStatProjection> getAllLeaguesStats(@Param("since") LocalDate since);

    // Средние по лигам СТРОГО за период
    @Query("SELECT tr.league as league, COUNT(tr) as count, SUM(tr.amount) as sum, AVG(tr.amount) as avg " +
            "FROM TournamentResultEntity tr " +
            "WHERE tr.date BETWEEN :start AND :end " +
            "GROUP BY tr.league " +
            "ORDER BY SUM(tr.amount) DESC")
    List<LeagueStatProjection> getAllLeaguesStatsByPeriod(
            @Param("start") LocalDate start,
            @Param("end") LocalDate end
    );

    boolean existsByPlayerIdAndTournament_ExternalId(UUID playerId, Long externalId);

    @Query("SELECT t FROM TournamentResultEntity t WHERE t.playerId = :playerId AND t.date BETWEEN :start AND :end ORDER BY t.date ASC")
    Page<TournamentResultEntity> findByPlayerIdAndDateBetweenOrderByDateAsc(
            @Param("playerId") UUID playerId,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end,
            Pageable pageable);

    @Query("""
            SELECT COUNT(t) as count, COALESCE(SUM(t.amount), 0) as sum,
                   COALESCE(AVG(t.amount), 0) as average, COALESCE(SUM(t.amount) * 0.97, 0) as minusThreePercent
            FROM TournamentResultEntity t
            WHERE t.playerId = :playerId AND t.date BETWEEN :start AND :end
            """)
    PeriodStatsProjection getStats(@Param("playerId") UUID playerId, @Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query(value = """
            SELECT
                tr.id AS id,
                tr.date AS date,
                tr.amount AS amount,
                tr.place AS place,
                tr.league AS league
            FROM tournament_results tr
            WHERE tr.player_id = :playerId
            ORDER BY tr.date DESC, tr.id DESC
            LIMIT 1
            """, nativeQuery = true)
    Optional<LastResultProjection> getLastResult(@Param("playerId") UUID playerId);

    // Лига за период (мода) + данные для H2H
    @Query("""
                SELECT p.id AS playerId,
                       p.name AS playerName,
                       MODE() WITHIN GROUP (ORDER BY tr.league) AS primaryLeague,
                       COUNT(DISTINCT tr.tournament) AS tournaments,
                       COALESCE(SUM(tr.amount), 0) AS totalAmount,
                       COALESCE(AVG(tr.amount), 0) AS averageAmount
                FROM Player p
                JOIN TournamentResultEntity tr ON tr.playerId = p.id
                  AND tr.date BETWEEN :start AND :end
                WHERE LOWER(p.name) IN (:playerNames)
                GROUP BY p.id, p.name
            """)
    List<PlayerCompareResponse> findPlayersForCompare(
            @Param("playerNames") List<String> playerNames,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end
    );

    @Query(value = """
            SELECT COALESCE(AVG(t.amount), 0)
            FROM (
                SELECT tr.amount
                FROM tournament_results tr
                WHERE tr.player_id = :playerId
                ORDER BY tr.date DESC
                LIMIT :limit
            ) t
            """, nativeQuery = true)
    double getPlayerAverageLastGames(@Param("playerId") UUID playerId, @Param("limit") int limit);


    @Query("SELECT r FROM TournamentResultEntity r WHERE r.tournament.id IN :ids")
    List<TournamentResultEntity> findByTournamentIds(@Param("ids") List<Long> ids);
}