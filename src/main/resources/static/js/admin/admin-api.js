const BASE = '/api';

async function apiRequest(endpoint, options = {}) {
    const res = await fetch(`${BASE}${endpoint}`, {credentials: 'same-origin', ...options});

    if (!res.ok) {
        const err = await res.json().catch(() => ({}));
        throw new Error(err.message || `HTTP ${res.status}`);
    }

    // Фикс для пустых ответов (например, ResponseEntity<Void>)
    if (res.status === 204 || res.headers.get('content-length') === '0') {
        return null;
    }

    return res.json().catch(() => null);
}

export const AdminAPI = {
    getMe: () => apiRequest('/player/me'),

    searchPlayers: (q, page = 0, size = 5) =>
        apiRequest(`/admin/search?q=${encodeURIComponent(q)}&page=${page}&size=${size}`)
            .then(data => data.content.map(p => ({
                id: p.id,
                name: p.name,
                email: p.email,
                primaryLeague: p.primaryLeague,
                city: p.city,
                pushEnabled: p.pushEnabled,
                notificationsEnabled: p.notificationsEnabled,
                activeSubscription: p.activeSubscription,
                selectedHalls: p.selectedHalls,
                liveSelectedHalls: p.liveSelectedHalls,
                lastLoginAt: p.lastLoginAt,
                earningsStartDate: p.earningsStartDate
            }))),

    // ===== СОЗДАНИЕ ИГРОКА =====
    createPlayer: (payload) =>
        apiRequest('/admin/players/create', {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(payload)
        }),

    getPlayerSubscription: (playerId) =>
        apiRequest(`/admin/players/${playerId}/subscription`),

    getPlayerRoles: (playerId) =>
        apiRequest(`/admin/players/${playerId}/roles`),

    deletePlayerTournaments: (playerId) =>
        apiRequest(`/admin/players/${playerId}/tournaments`, {method: 'DELETE'}),

    resyncPlayerTournaments: (playerId, from, to) =>
        apiRequest(`/admin/players/${playerId}/tournaments/resync`, {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify({from, to})
        }),

    deletePlayerAccount: (playerId) =>
        apiRequest(`/admin/players/${playerId}`, {method: 'DELETE'}),

    togglePlayerRole: (playerId, role, isGrant) =>
        apiRequest(`/admin/players/${playerId}/roles/${isGrant ? 'grant' : 'revoke'}?role=${role}`, {
            method: isGrant ? 'POST' : 'DELETE'
        }),

    giveSubscription: (playerId, days) =>
        apiRequest(`/admin/players/${playerId}/subscribe?days=${days}`, {
            method: 'POST'
        }),

    removeSubscription: (playerId) =>
        apiRequest(`/admin/players/${playerId}/unsubscribe`, {method: 'DELETE'}),

    enableSubscription: (playerId) =>
        apiRequest(`/admin/players/${playerId}/subscription/enable`, {method: 'POST'}),

    activateSubscriptionForPeriod: (playerId, start, end) =>
        apiRequest(`/admin/players/${playerId}/subscription/period`, {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify({start, end})
        }),

    updatePlayer: (playerId, data) =>
        apiRequest(`/admin/players/${playerId}`, {
            method: 'PATCH',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(data)
        }),

    getPrices: () => apiRequest('/admin/prices'),

    updatePrices: (prices) =>
        apiRequest('/admin/update', {
            method: 'PUT',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(prices)
        }),

    calculatePlayer: ({name, startDate, endDate}) =>
        apiRequest('/admin/tournaments/calculate', {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify({name, startDate, endDate})
        }),

    broadcast: (message) =>
        apiRequest('/admin/broadcast', {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify({message})
        }),

    getPageStats: (days) =>
        apiRequest(`/admin/stats/page-views?days=${days}`),

    getPlayerStats: (days) =>
        apiRequest(`/admin/stats/page-views/players?days=${days}`),

    getLastLogin: (page = 0, size = 20) =>
        apiRequest(`/admin/stats/last-login?page=${page}&size=${size}`),

    getTournamentsByDate: (date) =>
        apiRequest(`/admin/tournaments?date=${date}`),

    getTournamentById: (id) =>
        apiRequest(`/admin/tournaments/${id}`),

    updateTournament: (id, data) =>
        apiRequest(`/admin/tournaments/${id}`, {
            method: 'PATCH',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(data)
        }),

    getSchedulerStatus: () =>
        apiRequest('/admin/scheduler/status'),

    pauseScheduler: () =>
        apiRequest('/admin/scheduler/pause', {method: 'POST'}),

    resumeScheduler: () =>
        apiRequest('/admin/scheduler/resume', {method: 'POST'}),

    checkStart: () => apiRequest('/admin/scheduler/check-start', {method: 'POST'}),
    processFinished: () => apiRequest('/admin/scheduler/process-finished', {method: 'POST'}),
    checkNew: () => apiRequest('/admin/scheduler/check-new', {method: 'POST'}),
    checkChanged: () => apiRequest('/admin/scheduler/check-changed', {method: 'POST'}),
    checkCanceled: () => apiRequest('/admin/scheduler/check-canceled', {method: 'POST'}),
    syncUpcomingCities: () =>
        apiRequest('/admin/players/cities/sync', {method: 'POST'}),
    resyncCityTournaments: (city, from, to) => {
        const params = new URLSearchParams({city, from, to});

        return apiRequest(`/admin/players/cities/tournaments/resync?${params}`, {
            method: 'POST'
        });
    },

    getAllSubscriptions: () =>
        apiRequest('/admin/subscriptions/overview'),

    logout: () =>
        fetch(`${BASE}/player/logout`, {method: 'POST', credentials: 'same-origin'})
};