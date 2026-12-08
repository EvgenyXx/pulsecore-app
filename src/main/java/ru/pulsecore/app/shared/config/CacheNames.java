package ru.pulsecore.app.shared.config;

import lombok.experimental.UtilityClass;

@UtilityClass
public class CacheNames {

    public final String PRICES = "prices";

    @UtilityClass
    public static class Leaderboard {
        public final String TOP_ALL = "top-all";
        public final String TOP_LEAGUE = "top-league";
        public final String DETAILS = "details"; // <-- НОВЫЙ КЕШ

        public final String KEY_PERIOD_CITY = "#period + ':' + #city";
        public final String KEY_PERIOD_LEAGUE_CITY = "#period + ':' + #league + ':' + #city";
        public final String KEY_PERIOD_CITY_DETAILS = "#period + ':' + #city"; // <-- ДЛЯ ДЕТАЛЕЙ
    }

    @UtilityClass
    public static class Analytics {
        public final String ANALYTICS = "analytics";
        public final String MONTHLY_INCOME = "monthly_income";
        public final String DAILY_INCOME = "daily_income";
        public final String BEST_TIME = "best_time";
    }

    @UtilityClass
    public static class Keys {
        public final String PLAYER_ID = "#playerId";
    }
}