package ru.pulsecore.app.tournament.application.roster.finish.stats;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class FinishStats {

    private final Map<FinishResult, Integer> stats = new ConcurrentHashMap<>();

    public void increment(FinishResult result) {
        stats.merge(result, 1, Integer::sum);
    }

    public void clear() {
        stats.clear();
    }

    public void logSummary() {
        int inCache = stats.getOrDefault(FinishResult.IN_CACHE, 0);
        int inProgress = stats.getOrDefault(FinishResult.IN_PROGRESS, 0);
        int finished = stats.getOrDefault(FinishResult.FINISHED, 0);

        int total = inCache + inProgress + finished;

        log.info("FINISH: total={}, finished={}, in_progress={}, in_cache={}",
                total, finished, inProgress, inCache);
    }
}