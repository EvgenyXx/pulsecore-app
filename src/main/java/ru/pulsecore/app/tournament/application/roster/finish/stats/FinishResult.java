package ru.pulsecore.app.tournament.application.roster.finish.stats;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum FinishResult {

    IN_CACHE("in_cache"),
    IN_PROGRESS("in_progress"),
    FINISHED("finished"),
    CANCEL("cancel");

    private final String label;
}