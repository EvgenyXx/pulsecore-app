
export async function apiRequest(endpoint, options = {}) {
    const res = await fetch(endpoint, { credentials: 'same-origin', ...options });
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    return res.json();
}

export const API = {
    getMe: () => apiRequest('/api/player/me'),

    logout: () => fetch('/api/player/logout', {
        method: 'POST',
        credentials: 'same-origin'
    }),

    getDashboard: (playerId) => apiRequest(`/api/tournament/${playerId}/dashboard`),

    getHalls: () => apiRequest('/api/player/halls'),

    saveHalls: (hallsStr) => fetch('/api/player/halls', {
        method: 'PUT',
        credentials: 'same-origin',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ halls: hallsStr })
    }),

    updateEarningsStartDate: (startDate) => fetch('/api/player/earnings/start-date', {
        method: 'PUT',
        credentials: 'same-origin',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ startDate })
    }).then(res => {
        if (!res.ok) throw new Error(`HTTP ${res.status}`);
        return res;
    }),

    getMyLineups: (date, page = 0, size = 7) =>
        apiRequest(`/api/tournament/my?date=${date}&page=${page}&size=${size}`),

    getAllLineups: (date) =>
        apiRequest(`/api/tournament/all?date=${date}`),

    getTop: (period, league, city) => {
        let url = league
            ? `/api/tournament/top/${period}/${encodeURIComponent(league)}`
            : `/api/tournament/top/${period}`;

        if (city) {
            url += `?city=${encodeURIComponent(city)}`;
        }

        return apiRequest(url);
    },

    getTopCustom: (league, city) => {
        let url = league
            ? `/api/tournament/top/CUSTOM/${encodeURIComponent(league)}`
            : '/api/tournament/top/CUSTOM';

        if (city) {
            url += `?city=${encodeURIComponent(city)}`;
        }

        return apiRequest(url);
    },

    getLeaderboardPeriod: () =>
        apiRequest('/api/player/leaderboard/period'),

    saveLeaderboardPeriod: (start, end) =>
        apiRequest('/api/player/leaderboard/period', {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ start, end })
        }),

    deleteLeaderboardPeriod: () =>
        apiRequest('/api/player/leaderboard/period', {
            method: 'DELETE'
        }),

    getSum: (params) => {
        const query = new URLSearchParams(params).toString();
        return apiRequest(`/api/tournament/sum?${query}`);
    },

    updateResult: (resultId, amount, bonus) => fetch(`/api/tournament/result/${resultId}`, {
        method: 'PUT',
        credentials: 'same-origin',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ amount, bonus })
    }),

    getVapidKey: () => fetch('/api/push/vapid-public-key', {
        headers: { 'Accept': 'text/plain' }
    }).then(r => r.text()),

    subscribePush: (data) => fetch('/api/push/subscribe', {
        method: 'POST',
        credentials: 'same-origin',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
    }),

    unsubscribePush: (data) => fetch('/api/push/unsubscribe', {
        method: 'POST',
        credentials: 'same-origin',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
    })
};
