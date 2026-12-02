ALTER TABLE tournament_results
    ADD COLUMN place INTEGER;

CREATE INDEX idx_tournament_results_place
    ON tournament_results (place);