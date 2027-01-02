-- V37__top_players_by_period.sql
-- Функция для топа игроков за произвольный диапазон дат.
-- Вью top_players_view (WEEK/MONTH/YEAR) не трогаем.

CREATE OR REPLACE FUNCTION top_players_by_period(start_date date, end_date date)
RETURNS TABLE (
    player_id uuid,
    name text,
    primary_league varchar,
    city varchar,
    total numeric,
    tournaments bigint
) AS $$
    SELECT
        p.id,
        p.name::text,
        p.primary_league,
        p.city,
        COALESCE(SUM(tr.amount), 0) AS total,
        COUNT(tr.id) AS tournaments
    FROM players p
    LEFT JOIN tournament_results tr
        ON tr.player_id = p.id
       AND tr.date BETWEEN start_date AND end_date
    WHERE p.primary_league IS NOT NULL
    GROUP BY p.id, p.name, p.primary_league, p.city
    ORDER BY total DESC;
$$ LANGUAGE sql STABLE;