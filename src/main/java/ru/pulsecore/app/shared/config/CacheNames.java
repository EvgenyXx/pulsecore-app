package ru.pulsecore.app.shared.config;

import lombok.experimental.UtilityClass;

@UtilityClass
public class CacheNames {

    public final String PRICES = "prices";

    @UtilityClass
    public static class Leaderboard {
        public final String TOP_ALL = "top-all";
        public final String TOP_LEAGUE = "top-league";
        public final String TOP_CUSTOM = "top-custom";
        public final String TOP_CUSTOM_LEAGUE = "top-custom-league";

        public final String KEY_PERIOD_CITY =
                "#period + ':' + (#city != null ? #city.name() : 'ALL')";

        public final String KEY_PERIOD_LEAGUE_CITY =
                "#period + ':' + #league + ':' + (#city != null ? #city.name() : 'ALL')";

        public final String KEY_CUSTOM_CITY =
                "#start + ':' + #end + ':' + (#city != null ? #city.name() : 'ALL')";

        public final String KEY_CUSTOM_LEAGUE_CITY =
                "#start + ':' + #end + ':' + #league + ':' + (#city != null ? #city.name() : 'ALL')";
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