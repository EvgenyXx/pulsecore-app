package ru.pulsecore.app.admin.api;

public final class AdminApi {

    private AdminApi() {
    }

    public static final String BASE = "/api/admin";

    /**
     * Управление игроками.
     * CREATE_PLAYER — /players/create, создать игрока.
     * DELETE_PLAYER — /players/{id}, удалить игрока.
     * SEARCH_BY_NAME — /search, поиск по имени.
     * PLAYER_UPDATE — /players/{id}, обновить игрока.
     * Admin.
     */
    public static final String CREATE_PLAYER = "/players/create";
    public static final String DELETE_PLAYER = "/players/{id}";
    public static final String SEARCH_BY_NAME = "/search";
    public static final String PLAYER_UPDATE = "/players/{id}";

    /**
     * Цены подписки.
     * UPDATE_SUB_PRICE — /update, обновить цены.
     * GET_PRICE_SUB — /prices, получить текущие цены.
     * Admin.
     */
    public static final String UPDATE_SUB_PRICE = "/update";
    public static final String GET_PRICE_SUB = "/prices";

    /**
     * Роли игроков.
     * ROLES_GRANT — /players/{id}/roles/grant, выдать роль.
     * ROLES_REVOKE — /players/{id}/roles/revoke, отозвать роль.
     * ROLES — /players/{id}/roles, получить роли.
     * Admin.
     */
    public static final String ROLES_GRANT = "/players/{id}/roles/grant";
    public static final String ROLES_REVOKE = "/players/{id}/roles/revoke";
    public static final String ROLES = "/players/{id}/roles";

    /**
     * Подписка игрока.
     * SUBSCRIBE — /players/{id}/subscribe, выдать подписку.
     * UNSUBSCRIBE — /players/{id}/unsubscribe, отключить подписку.
     * ENABLE_SUBSCRIPTION — /players/{id}/subscription/enable, включить обратно.
     * PLAYER_SUBSCRIPTION — /players/{id}/subscription, получить подписку.
     * Admin.
     */
    public static final String SUBSCRIBE = "/players/{id}/subscribe";
    public static final String UNSUBSCRIBE = "/players/{id}/unsubscribe";
    public static final String ENABLE_SUBSCRIPTION = "/players/{id}/subscription/enable";
    public static final String PLAYER_SUBSCRIPTION = "/players/{id}/subscription";
    public static final String ALL_SUBSCRIPTIONS = "/subscriptions/overview";
    public static final String SUBSCRIBE_PERIOD = "/players/{id}/subscription/period";

    /**
     * Турниры игрока.
     * TOURNAMENT_CALCULATE — /tournaments/calculate, рассчитать результаты.
     * PLAYER_TOURNAMENTS — /players/{id}/tournaments, удалить турниры.
     * PLAYER_TOURNAMENTS_RESYNC — /players/{id}/tournaments/resync, ресинхронизация.
     * Admin.
     */
    public static final String TOURNAMENT_CALCULATE = "/tournaments/calculate";
    public static final String PLAYER_TOURNAMENTS = "/players/{id}/tournaments";
    public static final String PLAYER_TOURNAMENTS_RESYNC = "/players/{id}/tournaments/resync";

    /**
     * Управление турнирами.
     * TOURNAMENTS_BY_DATE — /tournaments?date=, получить турниры по дате.
     * TOURNAMENT_BY_ID — /tournaments/{id}, получить турнир.
     * TOURNAMENT_UPDATE — /tournaments/{id}, обновить турнир.
     * Admin.
     */
    public static final String TOURNAMENTS_BY_DATE = "/tournaments";
    public static final String TOURNAMENT_UPDATE = "/tournaments/{id}";

    /**
     * Рассылки.
     * BROADCAST — /broadcast, отправить сообщение всем.
     * Admin.
     */
    public static final String BROADCAST = "/broadcast";

    /**
     * Статистика.
     * PAGE_VIEWS_STATS — /stats/page-views, по страницам.
     * PAGE_VIEWS_PLAYERS — /stats/page-views/players, по игрокам.
     * Admin.
     */
    public static final String PAGE_VIEWS_STATS = "/stats/page-views";
    public static final String PAGE_VIEWS_PLAYERS = "/stats/page-views/players";

    /**
     * Управление планировщиком.
     * SCHEDULER_PAUSE — /scheduler/pause, приостановить.
     * SCHEDULER_RESUME — /scheduler/resume, возобновить.
     * SCHEDULER_STATUS — /scheduler/status, статус.
     * Admin.
     */
    public static final String SCHEDULER_PAUSE = "/scheduler/pause";
    public static final String SCHEDULER_RESUME = "/scheduler/resume";
    public static final String SCHEDULER_STATUS = "/scheduler/status";

    /**
     * Последние входы игроков.
     * LAST_LOGIN — /stats/last-login, список последних входов с пагинацией.
     * Admin.
     */
    public static final String LAST_LOGIN = "/stats/last-login";

    /**
     * Управление планировщиком (Ручной запуск).
     * SCHEDULER_CHECK_START — /scheduler/check-start, проверить старт.
     * SCHEDULER_PROCESS_FINISHED — /scheduler/process-finished, обработать завершенные.
     * SCHEDULER_CHECK_NEW — /scheduler/check-new, проверить новые.
     * SCHEDULER_CHECK_CHANGED — /scheduler/check-changed, проверить измененные.
     * SCHEDULER_CHECK_CANCELED — /scheduler/check-canceled, проверить отмененные.
     * Admin.
     */
    public static final String SCHEDULER_CHECK_START = "/scheduler/check-start";
    public static final String SCHEDULER_PROCESS_FINISHED = "/scheduler/process-finished";
    public static final String SCHEDULER_CHECK_NEW = "/scheduler/check-new";
    public static final String SCHEDULER_CHECK_CHANGED = "/scheduler/check-changed";
    public static final String SCHEDULER_CHECK_CANCELED = "/scheduler/check-canceled";


    /**
     * Синхронизация городов игроков.
     * PLAYER_CITIES_SYNC — /players/cities/sync, синхронизация городов игроков.
     * Admin.
     */
    public static final String PLAYER_CITIES_SYNC = "/players/cities/sync";

    /**
     * Синхронизация турниров игроков выбранного города.
     * CITY_TOURNAMENTS_RESYNC — /players/cities/tournaments/resync, массовая синхронизация турниров.
     * Admin.
     */
    public static final String CITY_TOURNAMENTS_RESYNC = "/players/cities/tournaments/resync";
}