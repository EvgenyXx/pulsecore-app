
import { AdminAPI } from './admin-api.js';

let currentDate = getTodayString();
let expandedTournamentId = null;
let tournamentsCache = [];
let autoRefreshInterval = null;
let selectedCity = 'ALL';
let cityDropdownOpen = false;

const CITY_OPTIONS = [
    { value: 'ALL', label: 'Все города' },
    { value: 'ROSTOV', label: 'Ростов' },
    { value: 'ORENBURG', label: 'Оренбург' },
    { value: 'PITER', label: 'Питер' },
    { value: 'USSURIYSK', label: 'Уссурийск' },
    { value: 'SARANSK', label: 'Саранск' }
];

function getTodayString() {
    const d = new Date();
    const year = d.getFullYear();
    const month = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
}

export async function loadTournaments(date) {
    if (date) currentDate = date;

    const container = document.getElementById('tournamentList');
    if (!container) return;

    const dateLabel = document.getElementById('tournamentDateLabel');
    if (dateLabel) dateLabel.textContent = formatDate(currentDate);

    container.innerHTML = '<p class="text-center text-zinc-500 py-8">Загрузка...</p>';

    try {
        tournamentsCache = await AdminAPI.getTournamentsByDate(currentDate);
        renderTournamentList();
        startAutoRefresh();
    } catch (e) {
        console.error('Ошибка загрузки турниров:', e);
        container.innerHTML = '<p class="text-red-400 text-center py-8">Ошибка загрузки турниров</p>';
    }
}

function startAutoRefresh() {
    if (autoRefreshInterval) {
        clearInterval(autoRefreshInterval);
    }

    autoRefreshInterval = setInterval(async () => {
        if (document.hidden) return;

        const section = document.getElementById('section-tournaments');
        if (!section || section.classList.contains('hidden')) return;

        try {
            const freshData = await AdminAPI.getTournamentsByDate(currentDate);

            if (JSON.stringify(freshData) !== JSON.stringify(tournamentsCache)) {
                tournamentsCache = freshData;

                if (expandedTournamentId && !findTournament(expandedTournamentId)) {
                    expandedTournamentId = null;
                }

                renderTournamentList();
            }
        } catch (e) {
            console.error('Ошибка автообновления:', e);
        }
    }, 30000);
}

document.addEventListener('visibilitychange', () => {
    if (!document.hidden) {
        const section = document.getElementById('section-tournaments');
        if (section && !section.classList.contains('hidden') && currentDate) {
            loadTournaments(currentDate);
        }
    }
});

window.addEventListener('focus', () => {
    const section = document.getElementById('section-tournaments');
    if (section && !section.classList.contains('hidden') && currentDate) {
        loadTournaments(currentDate);
    }
});

document.addEventListener('click', event => {
    if (!cityDropdownOpen) return;

    const dropdown = document.getElementById('tournament-city-dropdown');

    if (dropdown && !dropdown.contains(event.target)) {
        cityDropdownOpen = false;
        renderTournamentList();
    }
});

function getAllTournaments() {
    return tournamentsCache.flatMap(group => group.tournaments || []);
}

function findTournament(id) {
    const numericId = Number(id);

    return getAllTournaments().find(
        tournament => Number(tournament.id) === numericId
    );
}

function getSelectedCityLabel() {
    return CITY_OPTIONS.find(city => city.value === selectedCity)?.label
        || 'Все города';
}

function getCityTournamentCount(city) {
    if (city === 'ALL') {
        return getAllTournaments().length;
    }

    const group = tournamentsCache.find(item => item.city === city);
    return group?.tournaments?.length || 0;
}

function toggleCityDropdown() {
    cityDropdownOpen = !cityDropdownOpen;
    renderTournamentList();
}

function selectTournamentCity(city) {
    selectedCity = city;
    cityDropdownOpen = false;
    expandedTournamentId = null;
    renderTournamentList();
}

function buildCityDropdown() {
    return `
        <div class="relative mb-4" id="tournament-city-dropdown">
            <button
                type="button"
                onclick="event.stopPropagation(); toggleTournamentCityDropdown()"
                class="w-full flex items-center justify-between gap-3 px-4 py-3 rounded-xl
                       bg-white/[0.04] border border-white/10 hover:bg-white/[0.07]
                       transition-colors text-left"
            >
                <span class="flex flex-col gap-0.5">
                    <span class="text-xs text-zinc-500">Город турниров</span>
                    <span class="text-sm font-semibold text-zinc-100">
                        ${getSelectedCityLabel()}
                    </span>
                </span>

                <span class="flex items-center gap-2">
                    <span class="text-xs text-zinc-500">
                        ${getCityTournamentCount(selectedCity)} турниров
                    </span>

                    <svg
                        class="w-4 h-4 text-zinc-400 transition-transform ${cityDropdownOpen ? 'rotate-180' : ''}"
                        viewBox="0 0 24 24"
                        fill="none"
                        stroke="currentColor"
                        stroke-width="2"
                    >
                        <polyline points="6 9 12 15 18 9"/>
                    </svg>
                </span>
            </button>

            ${cityDropdownOpen ? `
                <div class="absolute z-30 top-full left-0 right-0 mt-2 p-1.5
                            rounded-xl bg-zinc-900 border border-white/10 shadow-xl">

                    ${CITY_OPTIONS.map(city => {
                        const count = getCityTournamentCount(city.value);
                        const isSelected = selectedCity === city.value;

                        return `
                            <button
                                type="button"
                                onclick="event.stopPropagation(); selectTournamentCity('${city.value}')"
                                class="w-full flex items-center justify-between px-3 py-2.5
                                       rounded-lg text-sm transition-colors
                                       ${isSelected
                                           ? 'bg-indigo-500/15 text-indigo-300'
                                           : 'text-zinc-300 hover:bg-white/[0.06]'}"
                            >
                                <span>${city.label}</span>

                                <span class="flex items-center gap-2">
                                    <span class="text-xs text-zinc-500">${count}</span>

                                    ${isSelected ? `
                                        <svg class="w-4 h-4" viewBox="0 0 24 24"
                                             fill="none" stroke="currentColor"
                                             stroke-width="2">
                                            <polyline points="20 6 9 17 4 12"/>
                                        </svg>
                                    ` : ''}
                                </span>
                            </button>
                        `;
                    }).join('')}

                </div>
            ` : ''}
        </div>
    `;
}

function getVisibleGroups() {
    if (selectedCity === 'ALL') {
        return tournamentsCache.filter(
            group => group.tournaments && group.tournaments.length > 0
        );
    }

    return tournamentsCache.filter(
        group => group.city === selectedCity
    );
}

function updateExpandedCard() {
    if (!expandedTournamentId) return;

    const t = findTournament(expandedTournamentId);
    if (!t) return;

    const card = document.getElementById(`tournament-card-${expandedTournamentId}`);
    if (!card) return;

    const players = parsePlayers(t.players);
    const statuses = ['started', 'finished', 'cancelled', 'processed', 'broken'];

    statuses.forEach(key => {
        const statusEl = document.getElementById(
            `status-${key}-${expandedTournamentId}`
        );

        if (statusEl) {
            if (t[key]) {
                statusEl.classList.add('checked');
                statusEl.textContent = '✓';
            } else {
                statusEl.classList.remove('checked');
                statusEl.textContent = '';
            }
        }
    });

    const playersCount = document.querySelector(
        `#tournament-card-${expandedTournamentId} .tournament-card-meta`
    );

    if (playersCount) {
        playersCount.textContent = `Игроков: ${players.length} • ${t.link || ''}`;
    }

    const playersList = document.querySelector(
        `#tournament-card-${expandedTournamentId} .tournament-players-list`
    );

    if (playersList) {
        playersList.innerHTML = renderPlayersList(players);
    }

    const badge = document.querySelector(
        `#tournament-card-${expandedTournamentId} .badge`
    );

    if (badge) {
        badge.className = `badge ${getStatusBadge(t)}`;
        badge.textContent = getStatusLabel(t);
    }
}

function renderTournamentList() {
    const container = document.getElementById('tournamentList');
    if (!container) return;

    const allTournaments = getAllTournaments();

    if (allTournaments.length === 0) {
        container.innerHTML = `
            ${buildCityDropdown()}
            <p class="text-center text-zinc-500 py-8">
                Нет турниров на эту дату
            </p>
        `;
        return;
    }

    const groups = getVisibleGroups();

    const tournamentsCount = groups.reduce(
        (sum, group) => sum + group.tournaments.length,
        0
    );

    let content = '';

    if (tournamentsCount === 0) {
        content = `
            <p class="text-center text-zinc-500 py-8">
                В этом городе нет турниров на выбранную дату
            </p>
        `;
    } else {
        content = groups.map(group => {
            const city = CITY_OPTIONS.find(
                item => item.value === group.city
            );

            const cityName = city?.label || group.city;

            return `
                <section class="tournament-city-group mb-5">

                    ${selectedCity === 'ALL' ? `
                        <div class="flex items-center justify-between mb-3
                                    pb-2 border-b border-white/10">
                            <h3 class="text-sm font-semibold text-zinc-200">
                                ${cityName}
                            </h3>

                            <span class="text-xs text-zinc-500">
                                ${group.tournaments.length}
                            </span>
                        </div>
                    ` : ''}

                    <div class="space-y-2">
                        ${group.tournaments.map(t => buildTournamentCard(t)).join('')}
                    </div>

                </section>
            `;
        }).join('');
    }

    container.innerHTML = `
        ${buildCityDropdown()}

        <div class="flex items-center justify-between mb-3">
            <span class="text-xs text-zinc-500">
                ${getSelectedCityLabel()}
            </span>

            <span class="text-xs text-zinc-500">
                ${tournamentsCount} ${getTournamentWord(tournamentsCount)}
            </span>
        </div>

        ${content}
    `;
}

function getTournamentWord(count) {
    const remainder10 = count % 10;
    const remainder100 = count % 100;

    if (remainder10 === 1 && remainder100 !== 11) return 'турнир';
    if (remainder10 >= 2 && remainder10 <= 4 &&
        (remainder100 < 12 || remainder100 > 14)) {
        return 'турнира';
    }

    return 'турниров';
}

function buildTournamentCard(t) {
    const numericId = Number(t.id);
    const isExpanded = expandedTournamentId === numericId;
    const players = parsePlayers(t.players);

    return `
        <div class="tournament-card ${isExpanded ? 'expanded' : ''}"
             id="tournament-card-${numericId}">

            <div class="tournament-card-header"
                 onclick="toggleTournamentExpand('${numericId}')">

                <div class="tournament-card-time">${t.time || '—'}</div>
                <div class="tournament-card-date">${formatDate(t.date)}</div>

                <span class="badge ${getStatusBadge(t)}">
                    ${getStatusLabel(t)}
                </span>

                <svg class="tournament-card-arrow" width="14" height="14"
                     viewBox="0 0 24 24" fill="none"
                     stroke="currentColor" stroke-width="2">
                    <polyline points="6 9 12 15 18 9"/>
                </svg>
            </div>

            <div class="tournament-card-meta">
                Игроков: ${players.length} • ${t.link || ''}
            </div>

            ${isExpanded ? buildExpandedView(t, players, numericId) : ''}
        </div>
    `;
}

function buildExpandedView(t, players, numericId) {
    return `
        <div class="tournament-card-expanded">

            <div class="tournament-card-link">${t.link || '—'}</div>

            <div class="tournament-card-section-title">Дата и время</div>

            <div class="flex items-center gap-2 mb-3">
                <input id="tournament-date-${numericId}"
                       type="date"
                       value="${t.date || ''}"
                       class="input w-auto">

                <input id="tournament-time-${numericId}"
                       type="text"
                       value="${t.time || ''}"
                       class="input w-24"
                       placeholder="Время">
            </div>

            <div class="tournament-card-section-title">Статусы</div>

            <div class="tournament-status-grid">
                ${buildStatusBox('started', 'Начат', t.started, numericId)}
                ${buildStatusBox('finished', 'Завершён', t.finished, numericId)}
                ${buildStatusBox('cancelled', 'Отменён', t.cancelled, numericId)}
                ${buildStatusBox('processed', 'Обработан', t.processed, numericId)}
                ${buildStatusBox('broken', 'Битый', t.broken, numericId)}
            </div>

            <div class="tournament-card-section-title">
                Участники (${players.length})
            </div>

            <div class="tournament-players-list">
                ${renderPlayersList(players)}
            </div>

            <button class="btn btn-indigo save-btn"
                    onclick="saveTournament('${numericId}')">
                Сохранить
            </button>

        </div>
    `;
}

function renderPlayersList(players) {
    if (!players || players.length === 0) {
        return '<span class="text-xs text-zinc-500">Нет данных</span>';
    }

    return players.map(p => {
        if (typeof p === 'object' && p !== null) {
            const name = (p.name || '—').replace(/"/g, '');
            const earned = Number(p.earned ?? 0);

            return `<span class="player-badge player-badge-earned">
                        <span class="player-badge-name">${name}</span>
                        <span class="player-badge-earned-value">${formatMoney(earned)}</span>
                    </span>`;
        }

        return `<span class="player-badge">${String(p).replace(/"/g, '')}</span>`;
    }).join('');
}

function buildStatusBox(key, label, value, id) {
    return `
        <div class="status-item" onclick="toggleStatus('${key}', '${id}')">
            <span class="status-checkbox ${value ? 'checked' : ''}"
                  id="status-${key}-${id}">
                ${value ? '✓' : ''}
            </span>

            <span class="status-label ${value ? 'active' : ''}">
                ${label}
            </span>
        </div>
    `;
}

function parsePlayers(playersRaw) {
    if (!playersRaw) return [];

    if (Array.isArray(playersRaw)) return playersRaw;

    if (typeof playersRaw === 'string') {
        try {
            const parsed = JSON.parse(playersRaw);
            return Array.isArray(parsed) ? parsed : [];
        } catch (e) {
            return [];
        }
    }

    return [];
}

export function toggleStatus(key, id) {
    const el = document.getElementById(`status-${key}-${id}`);
    if (!el) return;

    el.classList.toggle('checked');
    el.textContent = el.classList.contains('checked') ? '✓' : '';

    const t = findTournament(id);
    if (t) {
        t[key] = el.classList.contains('checked');
    }
}

export function toggleTournamentExpand(id) {
    const numericId = Number(id);

    expandedTournamentId =
        expandedTournamentId === numericId ? null : numericId;

    renderTournamentList();
}

export async function saveTournament(id) {
    const numericId = Number(id);

    const date = document.getElementById(`tournament-date-${numericId}`)?.value;
    const time = document.getElementById(`tournament-time-${numericId}`)?.value;

    const t = findTournament(numericId);
    if (!t) return;

    const payload = {
        date: date || t.date,
        time: time || t.time,
        started: t.started,
        finished: t.finished,
        cancelled: t.cancelled,
        processed: t.processed,
        broken: t.broken
    };

    try {
        await AdminAPI.updateTournament(numericId, payload);

        if (date) t.date = date;
        if (time) t.time = time;

        const timeEl = document.querySelector(
            `#tournament-card-${numericId} .tournament-card-time`
        );

        const dateEl = document.querySelector(
            `#tournament-card-${numericId} .tournament-card-date`
        );

        if (timeEl) timeEl.textContent = time || t.time;
        if (dateEl) dateEl.textContent = formatDate(date || t.date);

    } catch (e) {
        alert('Ошибка сохранения');
    }
}

function getStatusLabel(t) {
    if (t.broken) return 'Битый';
    if (t.cancelled) return 'Отменён';
    if (t.finished) return 'Завершён';
    if (t.started) return 'Идёт';
    return 'Ожидание';
}

function getStatusBadge(t) {
    if (t.broken) return 'badge-broken';
    if (t.cancelled) return 'badge-inactive';
    if (t.finished) return 'badge-active';
    if (t.started) return 'badge-admin';
    return 'badge-neutral';
}

function formatDate(dateStr) {
    if (!dateStr) return '';

    const d = new Date(dateStr);

    return d.toLocaleDateString('ru-RU', {
        day: 'numeric',
        month: 'long',
        year: 'numeric'
    });
}

function formatMoney(value) {
    const n = Number(value) || 0;
    return n.toLocaleString('ru-RU') + ' ₽';
}

window.loadTournaments = loadTournaments;
window.saveTournament = saveTournament;
window.toggleTournamentExpand = toggleTournamentExpand;
window.toggleStatus = toggleStatus;
window.toggleTournamentCityDropdown = toggleCityDropdown;
window.selectTournamentCity = selectTournamentCity;
