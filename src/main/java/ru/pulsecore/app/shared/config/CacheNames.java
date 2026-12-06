package ru.pulsecore.app.shared.config;

import lombok.experimental.UtilityClass;

@UtilityClass
public class CacheNames {
    // Имена кешей (старые)
    public static final String PRICES = "prices";
    public static final String LAST_RESULT = "last_result";
    public static final String SUBSCRIPTION = "subscription";
    public static final String ANALYTICS = "analytics";
    public static final String MONTHLY_INCOME = "monthly_income";
    public static final String DAILY_INCOME = "daily_income";
    public static final String BEST_TIME = "best_time";

    // Старые ключи (если где-то используются)
    public static final String KEY_PLAYER_ID = "#id";
    public static final String KEY_PERIOD = "#period";
    public static final String KEY_PERIOD_LEAGUE = "#period + ':' + #league";

    @UtilityClass
    public static class Leaderboard {
        public static final String TOP_ALL = "top-all";
        public static final String TOP_LEAGUE = "top-league";

        public static final String KEY_PERIOD_CITY = "#period + ':' + #city";
        public static final String KEY_PERIOD_LEAGUE_CITY = "#period + ':' + #league + ':' + #city";
    }
}