package ru.pulsecore.app.tournament.infrastructure.repository;


import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.pulsecore.app.tournament.domain.entity.TournamentEntity;
import ru.pulsecore.app.tournament.infrastructure.repository.projection.TournamentProjection;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TournamentRepository extends JpaRepository<TournamentEntity, Long> {

    @Query("SELECT t.link FROM TournamentEntity t " +
            "WHERE t.started = false " +
            "AND t.cancelled = false " +
            "AND t.finished = false " +
            "AND t.broken = false " +
            "AND t.link IS NOT NULL")
    List<String> findNotStartedForCancelLinks();

    Optional<TournamentEntity> findByExternalId(Long externalId);


    List<TournamentEntity> findByBrokenTrueAndDateBetween(LocalDate start, LocalDate end);


    @Query(value = """
            select distinct
            t.link
            from tournament t
            where t.started = true
                             and  t.processed=false
                             and t.finished = false
                             and t.cancelled= false
                             and t.date <= current_date
            """, nativeQuery = true)
    List<String> findStartedNotFinishedLinks();


    @Query("SELECT t FROM TournamentEntity t WHERE t.date = :date AND t.started = false")
    List<TournamentEntity> findNotStartedTournaments(@Param("date") LocalDate date);


    @EntityGraph(attributePaths = "notifications")
    Optional<TournamentEntity> findByLink(String link);


    @Query("""
                SELECT t.id AS id,
                       t.externalId AS externalId,
                       t.link AS link,
                       t.date AS date,
                       t.time AS time,
                       t.hallNumber AS hall
                FROM TournamentEntity t
                WHERE t.link = :link
            """)
    Optional<TournamentProjection> findDtoByLink(@Param("link") String link);


    @Modifying
    @Query("UPDATE TournamentEntity t SET t.time = :newTime WHERE t.id = :id")
    void updateTimeById(@Param("id") Long id, @Param("newTime") String newTime);

    @Modifying
    @Query("UPDATE TournamentEntity t SET t.date = :newDate WHERE t.id = :id")
    void updateDateById(@Param("id") Long id, @Param("newDate") LocalDate newDate);

    @Modifying
    @Query("UPDATE TournamentEntity t SET t.hallNumber = :newHall WHERE t.id = :id")
    void updateHallById(@Param("id") Long id, @Param("newHall") Integer newHall);


    @Modifying
    @Query("UPDATE TournamentEntity t SET t.started = true, " +
            "t.finished = true, t.cancelled = true, t.processed = true, t.broken = true " +
            "WHERE t.link = :uri")
    void markAsBroken(@Param("uri") String uri);


    @Modifying
    @Query(value = """
                DELETE FROM tournament
                WHERE id NOT IN (SELECT tournament_id FROM player_notification)
                  AND id NOT IN (SELECT tournament_id FROM tournament_results)
                  AND id NOT IN (SELECT tournament_id FROM tournament_match)
            """, nativeQuery = true)
    int deleteOrphans();


    List<TournamentEntity> findByDateOrderByTimeAsc(LocalDate date);

    @Query("SELECT t FROM TournamentEntity t WHERE t.date >= :startDate AND t.date <= :endDate")
    List<TournamentEntity> findTournamentsBetweenDates(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}