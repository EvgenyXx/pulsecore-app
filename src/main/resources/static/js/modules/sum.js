import {API} from '../core/api.js';
import {state} from '../core/state.js';
import {formatMoney} from '../core/utils.js';
import {loadDashboardWidgets} from '../dashboard/dashboard.js';

let tournamentListExpanded = false;
let pageScrollY = 0;
let pageScrollLocked = false;
let originalBodyStyles = {};
let closeTimer = null;

function lockPageScroll() {
    if (pageScrollLocked) return;

    pageScrollY = window.scrollY;

    originalBodyStyles = {
        position: document.body.style.position,
        top: document.body.style.top,
        width: document.body.style.width,
        overflow: document.body.style.overflow
    };

    document.body.style.position = 'fixed';
    document.body.style.top = `-${pageScrollY}px`;
    document.body.style.width = '100%';
    document.body.style.overflow = 'hidden';

    document.body.classList.add('sum-list-open');

    pageScrollLocked = true;
}

function unlockPageScroll() {
    if (!pageScrollLocked) return;

    document.body.style.position = originalBodyStyles.position;
    document.body.style.top = originalBodyStyles.top;
    document.body.style.width = originalBodyStyles.width;
    document.body.style.overflow = originalBodyStyles.overflow;

    document.body.classList.remove('sum-list-open');

    window.scrollTo(0, pageScrollY);
    pageScrollLocked = false;
}

export function openEditTournamentModal(id, date, amount) {
    state.editingTournamentResultId = id;
    document.getElementById('editTournamentInfo').textContent = `${date} · ${formatMoney(amount)}`;
    document.getElementById('editTournamentAmount').value = amount;
    document.getElementById('editTournamentError').classList.add('hidden');
    document.getElementById('editTournamentModal').classList.remove('hidden');
}

export function closeEditTournamentModal() {
    document.getElementById('editTournamentModal').classList.add('hidden');
}

export async function saveTournamentEdit() {
    const amount = parseFloat(document.getElementById('editTournamentAmount').value);

    if (!state.editingTournamentResultId || !Number.isFinite(amount)) return;

    try {
        await API.updateResult(state.editingTournamentResultId, amount, 0);

        closeEditTournamentModal();

        await loadDashboardWidgets();

        document.dispatchEvent(new Event('pulsecore:last-result-updated'));

        const actionPage = document.getElementById('actionPage');

        if (actionPage && !actionPage.classList.contains('hidden')) {
            await executeSum();
        }
    } catch (e) {
        console.error('Ошибка сохранения:', e);
        const error = document.getElementById('editTournamentError');

        if (error) {
            error.textContent = 'Не удалось сохранить изменения';
            error.classList.remove('hidden');
        }
    }
}

export function changePage(page) {
    state.currentSumPage = page;
    executeSum();
}

export async function saveEarningsStartDate() {
    const startInput = document.getElementById('dateStart');
    const message = document.getElementById('sumError');
    const startDate = startInput?.value;

    if (!startDate) {
        message.textContent = 'Выберите дату начала';
        message.classList.remove('hidden', 'text-emerald-400');
        message.classList.add('text-red-400');
        return;
    }

    try {
        await API.updateEarningsStartDate(startDate);

        message.textContent = 'Дата начала отчёта сохранена';
        message.classList.remove('hidden', 'text-red-400');
        message.classList.add('text-emerald-400');

        state.currentSumPage = 0;
        await executeSum();
    } catch (e) {
        console.error('Ошибка сохранения даты начала:', e);

        message.textContent = 'Не удалось сохранить дату начала';
        message.classList.remove('hidden', 'text-emerald-400');
        message.classList.add('text-red-400');
    }
}

export async function clearEarningsStartDate() {
    const startInput = document.getElementById('dateStart');
    const message = document.getElementById('sumError');

    if (startInput) {
        if (startInput._flatpickr) {
            startInput._flatpickr.clear();
        } else {
            startInput.value = '';
        }
    }

    try {
        await API.updateEarningsStartDate(null);

        if (message) {
            message.textContent = 'Дата начала отчёта сброшена';
            message.classList.remove('hidden', 'text-red-400');
            message.classList.add('text-emerald-400');
        }

        state.currentSumPage = 0;
        await executeSum();
    } catch (e) {
        console.error('Ошибка сброса даты начала:', e);

        if (message) {
            message.textContent = 'Не удалось сбросить дату начала';
            message.classList.remove('hidden', 'text-emerald-400');
            message.classList.add('text-red-400');
        }
    }
}

window.clearEarningsStartDate = clearEarningsStartDate;

window.toggleTournamentMatches = async function (resultId, el) {
    const container = el.querySelector('.matches-container');
    if (!container) return;

    if (!container.classList.contains('hidden')) {
        container.classList.add('hidden');
        return;
    }

    try {
        const response = await fetch(`/api/tournament/matches/by-result/${resultId}`, {
            credentials: 'same-origin'
        });

        if (!response.ok) throw new Error('HTTP ' + response.status);

        const matches = await response.json();
        const reversedMatches = [...matches].reverse();

        const slides = [];
        for (let i = 0; i < reversedMatches.length; i += 2) {
            slides.push(reversedMatches.slice(i, i + 2));
        }

        container.innerHTML = `
            <div class="matches-divider"></div>
            <div class="matches-carousel">
                ${slides.map((slide, slideIndex) => `
                    <div class="carousel-slide">
                        ${slide.map((m, i) => {
                            const winnerName = m.winnerName || m.winnerShortName;
                            const p1Name = m.player1Name || m.player1ShortName;
                            const p2Name = m.player2Name || m.player2ShortName;
                            const isPlayer1Winner = winnerName === p1Name;
                            const isPlayer2Winner = winnerName === p2Name;

                            const rawScore = m.score || '—';
                            const parts = rawScore.split(':');
                            const s1 = parts[0] || '—';
                            const s2 = parts[1] || '—';

                            return `
                                <div class="carousel-match-card" style="animation-delay: ${slideIndex * 50 + i * 25}ms">
                                    <div class="carousel-match-stage">${getStageLabel(m.stage)}</div>
                                    <div class="carousel-match-players">
                                        <div class="carousel-player-row ${isPlayer1Winner ? 'winner' : ''}">
                                            <span class="c-name">${p1Name}</span>
                                            <span class="c-score">${s1}</span>
                                        </div>
                                        <div class="carousel-player-row ${isPlayer2Winner ? 'winner' : ''}">
                                            <span class="c-name">${p2Name}</span>
                                            <span class="c-score">${s2}</span>
                                        </div>
                                    </div>
                                </div>
                            `;
                        }).join('')}
                    </div>
                `).join('')}
            </div>
        `;

        container.classList.remove('hidden');
    } catch (e) {
        console.error('Ошибка загрузки матчей:', e);
        container.innerHTML = '<p class="text-zinc-500 text-sm p-3">Не удалось загрузить матчи</p>';
        container.classList.remove('hidden');
    }
};

function getStageLabel(stage) {
    if (!stage) return 'Группа';

    switch (stage.toUpperCase()) {
        case 'GROUP': return 'Группа';
        case 'SEMIFINAL': return '1/2 финала';
        case 'THIRD_PLACE': return 'За 3-е место';
        case 'FINAL': return 'Финал';
        case 'TOP_MESH_1': return 'Верхняя 1';
        case 'TOP_MESH_2': return 'Верхняя 2';
        case 'TOP_MESH_3': return 'Верхняя 3';
        case 'LOWER_MESH_1': return 'Нижняя 1';
        case 'LOWER_MESH_2': return 'Нижняя 2';
        case 'LOWER_MESH_3': return 'Нижняя 3';
        default: return stage;
    }
}

window.toggleSumTournamentList = function () {
    const overlay = document.getElementById('sumTournamentOverlay');
    if (!overlay) return;

    if (tournamentListExpanded) {
        window.closeSumTournamentList();
        return;
    }

    if (closeTimer) {
        clearTimeout(closeTimer);
        closeTimer = null;
    }

    tournamentListExpanded = true;
    lockPageScroll();

    overlay.classList.remove('hidden');

    requestAnimationFrame(() => {
        overlay.classList.add('is-open');
    });
};

window.closeSumTournamentList = function () {
    const overlay = document.getElementById('sumTournamentOverlay');

    tournamentListExpanded = false;
    unlockPageScroll();

    if (!overlay) return;

    overlay.classList.remove('is-open');

    if (closeTimer) clearTimeout(closeTimer);

    closeTimer = setTimeout(() => {
        overlay.classList.add('hidden');
        closeTimer = null;
    }, 300);
};

document.addEventListener('keydown', event => {
    if (event.key === 'Escape' && tournamentListExpanded) {
        window.closeSumTournamentList();
    }
});

export async function executeSum() {
    const startInput = document.getElementById('dateStart');
    const endInput = document.getElementById('dateEnd');
    const err = document.getElementById('sumError');
    const res = document.getElementById('actionResult');

    if (!startInput || !endInput || !err || !res) return;

    const start = startInput.value;
    const end = endInput.value;

    err.classList.add('hidden');

    const params = {
        page: state.currentSumPage,
        size: 20
    };

    if (start) params.start = start;
    if (end) params.end = end;

    try {
        const data = await API.getSum(params);

        if (!start && data.start) {
            startInput._flatpickr
                ? startInput._flatpickr.setDate(data.start, false)
                : startInput.value = data.start;
        }

        if (!end && data.end) {
            endInput._flatpickr
                ? endInput._flatpickr.setDate(data.end, false)
                : endInput.value = data.end;
        }

        if (!data.start) {
            res.innerHTML = `
                <div class="text-center py-8">
                    <p class="text-gray-400">Укажите дату начала отчёта и сохраните её</p>
                </div>
            `;
            return;
        }

        let html = `<div class="apple-card mb-4">
            <div class="grid grid-cols-3 gap-3">
                <div class="sum-stat">
                    <div class="sum-stat-label">Сумма</div>
                    <div class="sum-stat-value gold">${formatMoney(data.sum)}</div>
                </div>
                <div class="sum-stat">
                    <div class="sum-stat-label">Среднее</div>
                    <div class="sum-stat-value blue">${formatMoney(data.average)}</div>
                </div>
                <div class="sum-stat">
                    <div class="sum-stat-label">Турниры</div>
                    <div class="sum-stat-value">${data.count}</div>
                </div>
            </div>
        </div>`;

        const tournaments = data.tournaments || [];

        if (tournaments.length === 0) {
            html += `
                <div class="text-center py-6">
                    <span class="text-3xl">📭</span>
                    <p class="text-gray-400 mt-2">Нет турниров за выбранный период</p>
                </div>
            `;

            res.innerHTML = html;
            return;
        }

        html += `
            <button
                id="sumTournamentListToggle"
                type="button"
                onclick="toggleSumTournamentList()"
                class="apple-save-btn w-full mb-3"
            >
                Показать подробный список
            </button>

            <div
                id="sumTournamentOverlay"
                class="sum-tournament-overlay ${tournamentListExpanded ? 'is-open' : 'hidden'}"
                onclick="if (event.target === this) closeSumTournamentList()"
            >
                <section
                    class="sum-tournament-modal"
                    role="dialog"
                    aria-modal="true"
                    aria-labelledby="sumTournamentModalTitle"
                    onclick="event.stopPropagation()"
                >
                    <header class="sum-tournament-modal-header">
                        <div class="sum-tournament-modal-heading">
                            <h2 id="sumTournamentModalTitle">Все турниры</h2>
                            <span>Подробная история результатов</span>
                        </div>

                        <button
                            type="button"
                            class="sum-tournament-modal-close"
                            aria-label="Закрыть список"
                            onclick="closeSumTournamentList()"
                        >
                            <svg width="20" height="20" viewBox="0 0 24 24"
                                 fill="none" stroke="currentColor"
                                 stroke-width="2" stroke-linecap="round">
                                <path d="M18 6 6 18"/>
                                <path d="m6 6 12 12"/>
                            </svg>
                        </button>
                    </header>

                    <div class="sum-tournament-modal-body">
                        <div class="space-y-1.5">
        `;

        tournaments.forEach((t, i) => {
            const isRemoved = t.hasRemoved === true;
            const removedClass = isRemoved ? ' tour-row-removed' : '';

            html += `
                <div class="apple-card tournament-row${removedClass}" onclick="toggleTournamentMatches(${t.resultId || 0}, this)">
                    <div class="flex items-center justify-between">
                        <div class="flex items-center gap-3">
                            <span class="tournament-number">${state.currentSumPage * 20 + i + 1}</span>
                            <span class="tournament-date">${t.date || '—'}</span>
                            ${isRemoved ? '<span class="removed-badge">снятие</span>' : ''}
                        </div>
                        <div class="flex items-center gap-3">
                            <span class="tournament-amount">${formatMoney(t.amount)}</span>
                            <button onclick="event.stopPropagation(); openEditTournamentModal(${t.resultId || 0},'${t.date || ''}',${t.amount})" class="edit-btn">
                                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/><path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 4 1-4 9.5-9.5z"/></svg>
                            </button>
                        </div>
                    </div>
                    <div class="matches-container hidden"></div>
                </div>`;
        });

        html += `
                        </div>
                    </div>
        `;

        if (data.totalPages > 1) {
            html += `
                    <footer class="sum-tournament-modal-footer">
                        <button
                            onclick="changePage(${state.currentSumPage - 1})"
                            ${state.currentSumPage === 0 ? 'disabled' : ''}
                            class="pagination-btn"
                        >
                            Назад
                        </button>

                        <span class="pagination-info">
                            ${state.currentSumPage + 1} / ${data.totalPages}
                        </span>

                        <button
                            onclick="changePage(${state.currentSumPage + 1})"
                            ${state.currentSumPage >= data.totalPages - 1 ? 'disabled' : ''}
                            class="pagination-btn"
                        >
                            Вперёд
                        </button>
                    </footer>
            `;
        }

        html += `
                </section>
            </div>
        `;

        res.innerHTML = html;

        if (tournamentListExpanded) {
            lockPageScroll();
        }
    } catch (e) {
        console.error('Ошибка загрузки суммы:', e);
        res.innerHTML = '<p class="text-red-400 text-center py-6">Ошибка соединения</p>';
    }
}