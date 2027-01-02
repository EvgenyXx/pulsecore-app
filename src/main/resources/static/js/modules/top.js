
import { API } from '../core/api.js';
import { state } from '../core/state.js';
import { capitalizeName } from '../core/utils.js';
import { checkSubscription, subBlockHtml } from './subscription-block.js';

const LEAGUES = ['A', 'B', 'C', 'D', 'SUPER_LEAGUE'];

const LABELS = {
    A: 'A',
    B: 'B',
    C: 'C',
    D: 'D',
    SUPER_LEAGUE: 'SL'
};

const CITY_CODES = {
    PITER: 'SPB',
    ROSTOV: 'RND',
    ORENBURG: 'ORB',
    SARANSK: 'SRN',
    USSURIYSK: 'USS'
};

const CITIES = [
    { code: '', label: 'Все города' },
    { code: 'PITER', label: 'Питер', badge: 'SPB' },
    { code: 'ROSTOV', label: 'Ростов', badge: 'RND' },
    { code: 'ORENBURG', label: 'Оренбург', badge: 'ORB' },
    { code: 'SARANSK', label: 'Саранск', badge: 'SRN' },
    { code: 'USSURIYSK', label: 'Уссурийск', badge: 'USS' }
];

let isExpanded = false;
let activeDetailId = null;
let isCityFetched = false;
let isCityDropdownOpen = false;
let leaderboardPeriodLoadError = false;
let leaderboardPeriodSaving = false;
let isLeaderboardPeriodMenuOpen = false;
let isLeaderboardPeriodEditing = false;

window.toggleCityDropdown = function(event) {
    if (event) event.stopPropagation();

    const dropdown = document.getElementById('cityDropdown');
    if (!dropdown) return;

    isCityDropdownOpen = !isCityDropdownOpen;
    dropdown.classList.toggle('show', isCityDropdownOpen);

    if (isCityDropdownOpen) {
        setTimeout(() => {
            window.addEventListener('click', closeCityDropdownOnClickOutside);
        }, 10);
    } else {
        window.removeEventListener('click', closeCityDropdownOnClickOutside);
    }
};

function closeCityDropdownOnClickOutside(e) {
    const container = document.getElementById('cityDropdownContainer');

    if (container && !container.contains(e.target)) {
        const dropdown = document.getElementById('cityDropdown');

        if (dropdown) {
            dropdown.classList.remove('show');
        }

        isCityDropdownOpen = false;
        window.removeEventListener('click', closeCityDropdownOnClickOutside);
    }
}

window.selectCity = function(cityCode) {
    const dropdown = document.getElementById('cityDropdown');

    if (dropdown) {
        dropdown.classList.remove('show');
    }

    isCityDropdownOpen = false;
    window.removeEventListener('click', closeCityDropdownOnClickOutside);

    state.currentCity = cityCode;
    activeDetailId = null;

    const btnText = document.querySelector('#cityBtnText');

    if (btnText) {
        const city = CITIES.find(c => c.code === cityCode);
        btnText.textContent = city ? city.label : 'Все города';
    }

    if (dropdown) {
        const items = dropdown.querySelectorAll('.city-dropdown-item');

        items.forEach(item => {
            const itemCode = item.getAttribute('data-code');
            const checkContainer = item.querySelector('.check-container');

            if (itemCode === cityCode) {
                item.classList.add('selected');

                if (checkContainer) {
                    checkContainer.innerHTML = `
                        <svg class="w-4 h-4 text-indigo-500" viewBox="0 0 24 24"
                             fill="none" stroke="currentColor" stroke-width="2.5">
                            <polyline points="20 6 9 17 4 12"></polyline>
                        </svg>`;
                }
            } else {
                item.classList.remove('selected');

                if (checkContainer) {
                    checkContainer.innerHTML = '<div class="w-4"></div>';
                }
            }
        });
    }

    refreshTopListOnly(state.currentLeague);
};

window.toggleTopInfoSheet = function() {
    const overlay = document.getElementById('topInfoSheetOverlay');

    if (overlay) {
        overlay.classList.toggle('open');
        document.body.style.overflow =
            overlay.classList.contains('open') ? 'hidden' : '';
    }
};

function showLeaderboardPeriodError(message) {
    const error = document.getElementById('leaderboardPeriodError');

    if (!error) return;

    error.textContent = message;
    error.classList.remove('hidden');
}

function clearLeaderboardPeriodError() {
    const error = document.getElementById('leaderboardPeriodError');

    if (!error) return;

    error.textContent = '';
    error.classList.add('hidden');
}

function setLeaderboardPeriodButtonsDisabled(disabled) {
    const applyButton = document.getElementById('applyLeaderboardPeriodBtn');
    const editButton = document.getElementById('editLeaderboardPeriodBtn');
    const deleteButton = document.getElementById('deleteLeaderboardPeriodBtn');
    const cancelButton = document.getElementById('cancelLeaderboardPeriodBtn');
    const triggerButton = document.getElementById('leaderboardPeriodTrigger');

    if (applyButton) applyButton.disabled = disabled;
    if (editButton) editButton.disabled = disabled;
    if (deleteButton) deleteButton.disabled = disabled;
    if (cancelButton) cancelButton.disabled = disabled;
    if (triggerButton) triggerButton.disabled = disabled;
}

function updateCustomPeriodHint() {
    const hint = document.getElementById('customLeaderboardPeriodHint');

    if (!hint) return;

    const hasPeriod = Boolean(
        state.leaderboardPeriodStart &&
        state.leaderboardPeriodEnd
    );

    const shouldShow =
        state.currentPeriod === 'custom' &&
        !hasPeriod &&
        !leaderboardPeriodLoadError;

    hint.classList.toggle('hidden', !shouldShow);
}

function updateCustomPeriodPanel() {
    const wrapper = document.getElementById('customLeaderboardPeriod');
    const trigger = document.getElementById('leaderboardPeriodTrigger');
    const triggerLabel = document.getElementById('leaderboardPeriodTriggerLabel');
    const menu = document.getElementById('leaderboardPeriodMenu');
    const summaryActions = document.getElementById('leaderboardPeriodActions');
    const fields = document.getElementById('customLeaderboardPeriodFields');
    const startInput = document.getElementById('topLeaderboardPeriodStart');
    const endInput = document.getElementById('topLeaderboardPeriodEnd');

    if (!wrapper || !trigger || !triggerLabel || !menu) return;

    const isCustom = state.currentPeriod === 'custom';
    const hasPeriod = Boolean(
        state.leaderboardPeriodStart &&
        state.leaderboardPeriodEnd
    );

    wrapper.classList.toggle('hidden', !isCustom);

    if (!isCustom) {
        menu.classList.add('hidden');
        isLeaderboardPeriodMenuOpen = false;
        isLeaderboardPeriodEditing = false;
        return;
    }

    triggerLabel.textContent = hasPeriod
        ? getLeaderboardPeriodLabel()
        : 'Выбрать даты';

    trigger.classList.toggle('has-period', hasPeriod);
    trigger.setAttribute('aria-expanded', String(isLeaderboardPeriodMenuOpen));

    menu.classList.toggle('hidden', !isLeaderboardPeriodMenuOpen);

    if (summaryActions) {
        summaryActions.classList.toggle(
            'hidden',
            !hasPeriod || isLeaderboardPeriodEditing
        );
    }

    if (fields) {
        fields.classList.toggle(
            'hidden',
            hasPeriod && !isLeaderboardPeriodEditing
        );
    }

    if (startInput && !isLeaderboardPeriodEditing) {
        startInput.value = state.leaderboardPeriodStart || '';
    }

    if (endInput && !isLeaderboardPeriodEditing) {
        endInput.value = state.leaderboardPeriodEnd || '';
    }

    const menuTitle = document.getElementById('leaderboardPeriodMenuTitle');

    if (menuTitle) {
        if (!hasPeriod) {
            menuTitle.textContent = 'Выбери диапазон дат';
        } else if (isLeaderboardPeriodEditing) {
            menuTitle.textContent = 'Изменить период';
        } else {
            menuTitle.textContent = 'Период рейтинга';
        }
    }

    clearLeaderboardPeriodError();
}

window.toggleLeaderboardPeriodMenu = function(event) {
    if (event) event.stopPropagation();

    if (state.currentPeriod !== 'custom') return;

    isLeaderboardPeriodMenuOpen = !isLeaderboardPeriodMenuOpen;

    if (isLeaderboardPeriodMenuOpen) {
        isLeaderboardPeriodEditing = !(
            state.leaderboardPeriodStart &&
            state.leaderboardPeriodEnd
        );
    } else {
        isLeaderboardPeriodEditing = false;
    }

    updateCustomPeriodPanel();

    if (isLeaderboardPeriodMenuOpen) {
        setTimeout(() => {
            window.addEventListener(
                'click',
                closeLeaderboardPeriodMenuOnClickOutside
            );
        }, 10);
    } else {
        window.removeEventListener(
            'click',
            closeLeaderboardPeriodMenuOnClickOutside
        );
    }
};

function closeLeaderboardPeriodMenuOnClickOutside(event) {
    const wrapper = document.getElementById('customLeaderboardPeriod');

    if (wrapper && !wrapper.contains(event.target)) {
        isLeaderboardPeriodMenuOpen = false;
        isLeaderboardPeriodEditing = false;

        updateCustomPeriodPanel();

        window.removeEventListener(
            'click',
            closeLeaderboardPeriodMenuOnClickOutside
        );
    }
}

window.editLeaderboardPeriod = function(event) {
    if (event) event.stopPropagation();

    const startInput = document.getElementById('topLeaderboardPeriodStart');
    const endInput = document.getElementById('topLeaderboardPeriodEnd');

    if (!startInput || !endInput) return;

    isLeaderboardPeriodEditing = true;
    isLeaderboardPeriodMenuOpen = true;

    startInput.value = state.leaderboardPeriodStart || '';
    endInput.value = state.leaderboardPeriodEnd || '';

    updateCustomPeriodPanel();

    startInput.focus();
};

window.cancelLeaderboardPeriodEdit = function(event) {
    if (event) event.stopPropagation();

    isLeaderboardPeriodEditing = false;

    if (!state.leaderboardPeriodStart || !state.leaderboardPeriodEnd) {
        isLeaderboardPeriodMenuOpen = false;
        window.removeEventListener(
            'click',
            closeLeaderboardPeriodMenuOnClickOutside
        );
    }

    updateCustomPeriodPanel();
};

window.saveLeaderboardPeriod = async function(event) {
    if (event) event.stopPropagation();

    if (leaderboardPeriodSaving) return;

    const startInput = document.getElementById('topLeaderboardPeriodStart');
    const endInput = document.getElementById('topLeaderboardPeriodEnd');

    if (!startInput || !endInput) return;

    const start = startInput.value;
    const end = endInput.value;

    if (!start || !end) {
        showLeaderboardPeriodError('Укажи дату начала и окончания');
        return;
    }

    if (start > end) {
        showLeaderboardPeriodError(
            'Дата начала не может быть позже даты окончания'
        );
        return;
    }

    leaderboardPeriodSaving = true;
    setLeaderboardPeriodButtonsDisabled(true);

    const applyButton = document.getElementById('applyLeaderboardPeriodBtn');

    if (applyButton) {
        applyButton.textContent = 'Сохранение...';
    }

    clearLeaderboardPeriodError();

    try {
        await API.saveLeaderboardPeriod(start, end);

        state.leaderboardPeriodStart = start;
        state.leaderboardPeriodEnd = end;

        leaderboardPeriodLoadError = false;
        state.currentPeriod = 'custom';

        isLeaderboardPeriodEditing = false;
        isLeaderboardPeriodMenuOpen = false;

        window.removeEventListener(
            'click',
            closeLeaderboardPeriodMenuOnClickOutside
        );

        activeDetailId = null;
        isExpanded = false;

        updatePeriodSwitcher();

        await refreshTopListOnly(state.currentLeague);
    } catch (e) {
        console.error('Не удалось сохранить пользовательский период:', e);
        showLeaderboardPeriodError(
            'Не удалось сохранить период. Попробуй ещё раз.'
        );
    } finally {
        leaderboardPeriodSaving = false;
        setLeaderboardPeriodButtonsDisabled(false);

        if (applyButton) {
            applyButton.textContent = 'Применить';
        }
    }
};

window.deleteLeaderboardPeriod = async function(event) {
    if (event) event.stopPropagation();

    if (leaderboardPeriodSaving) return;

    const deleteButton = document.getElementById('deleteLeaderboardPeriodBtn');

    if (!deleteButton) return;

    leaderboardPeriodSaving = true;
    setLeaderboardPeriodButtonsDisabled(true);
    deleteButton.textContent = 'Удаление...';

    clearLeaderboardPeriodError();

    try {
        await API.deleteLeaderboardPeriod();

        state.leaderboardPeriodStart = '';
        state.leaderboardPeriodEnd = '';

        leaderboardPeriodLoadError = false;
        state.currentPeriod = 'custom';

        isLeaderboardPeriodEditing = true;
        isLeaderboardPeriodMenuOpen = true;

        activeDetailId = null;
        isExpanded = false;

        const startInput = document.getElementById('topLeaderboardPeriodStart');
        const endInput = document.getElementById('topLeaderboardPeriodEnd');

        if (startInput) startInput.value = '';
        if (endInput) endInput.value = '';

        updatePeriodSwitcher();

        await refreshTopListOnly(state.currentLeague);
    } catch (e) {
        console.error('Не удалось удалить пользовательский период:', e);
        showLeaderboardPeriodError(
            'Не удалось удалить период. Попробуй ещё раз.'
        );
    } finally {
        leaderboardPeriodSaving = false;
        setLeaderboardPeriodButtonsDisabled(false);

        if (deleteButton) {
            deleteButton.textContent = 'Удалить';
        }
    }
};

function getLeagueBadge(league) {
    if (!league) return '';

    const label = league === 'SUPER_LEAGUE' ? 'SL' : league;
    return `<span class="league-badge">${label}</span>`;
}

function getCityBadge(city) {
    if (!city) return '';

    const code = CITY_CODES[city] || city.substring(0, 3).toUpperCase();
    return `<span class="city-badge">${code}</span>`;
}

function getRatingClass(rating) {
    if (rating >= 70) return 'rating-high';
    if (rating >= 50) return 'rating-mid';
    return 'rating-low';
}

function getPercentage(value) {
    const number = Number(value);

    if (!Number.isFinite(number)) return 0;

    return Math.min(100, Math.max(0, number));
}

function formatDateShort(date) {
    if (!date) return '';

    const parts = date.split('-');

    if (parts.length !== 3) return date;

    return `${parts[2]}.${parts[1]}.${parts[0]}`;
}

function getLeaderboardPeriodLabel() {
    if (!state.leaderboardPeriodStart || !state.leaderboardPeriodEnd) {
        return '';
    }

    return `${formatDateShort(state.leaderboardPeriodStart)} — ${formatDateShort(state.leaderboardPeriodEnd)}`;
}

function updatePeriodSwitcher() {
    const slider = document.querySelector('.period-slider');

    if (slider) {
        let position = 0;

        if (state.currentPeriod === 'month') {
            position = 1;
        } else if (state.currentPeriod === 'year') {
            position = 2;
        } else if (state.currentPeriod === 'custom') {
            position = 3;
        }

        slider.className = `period-slider pos-${position}`;
    }

    document.querySelectorAll('.period-pill').forEach(pill => {
        pill.classList.remove('active');
    });

    const activePill = document.querySelector(
        `.period-pill[data-period="${state.currentPeriod}"]`
    );

    if (activePill) {
        activePill.classList.add('active');
    }

    updateCustomPeriodPanel();
    updateCustomPeriodHint();
}

async function loadSavedLeaderboardPeriod() {
    try {
        const period = await API.getLeaderboardPeriod();

        state.leaderboardPeriodStart = period?.start || '';
        state.leaderboardPeriodEnd = period?.end || '';

        leaderboardPeriodLoadError = false;
    } catch (e) {
        console.error('Не удалось загрузить пользовательский период:', e);

        state.leaderboardPeriodStart = '';
        state.leaderboardPeriodEnd = '';

        leaderboardPeriodLoadError = true;
    }
}

export async function loadTopWeek(league) {
    const panel = document.getElementById('topWeekPanel');

    if (!panel) return;

    const hasSub = await checkSubscription();

    if (!hasSub) {
        panel.innerHTML = subBlockHtml();
        return;
    }

    if (!isCityFetched && !state.currentCity) {
        isCityFetched = true;

        try {
            const res = await fetch('/api/player/me', {
                credentials: 'same-origin'
            });

            if (res.ok) {
                const me = await res.json();

                if (me.city) {
                    state.currentCity = me.city;
                }
            }
        } catch (e) {
            console.warn('Не удалось получить город из профиля', e);
        }
    }

    await loadSavedLeaderboardPeriod();

    state.currentLeague = league;

    if (state.currentCity === undefined) {
        state.currentCity = '';
    }

    const activeCity = CITIES.find(
        c => c.code === (state.currentCity || '')
    ) || CITIES[0];

    let activeLeagueIndex = league === null
        ? 0
        : LEAGUES.indexOf(league) + 1;

    if (activeLeagueIndex < 0) {
        activeLeagueIndex = 0;
    }

    let html = `
        <div class="top-header-row">
            <div class="top-header-info">
                <div class="w-10 h-10 rounded-xl bg-gradient-to-br from-amber-400/20 to-amber-600/10 flex items-center justify-center flex-shrink-0">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none"
                         stroke="#fbbf24" stroke-width="2">
                        <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/>
                    </svg>
                </div>

                <button onclick="toggleTopInfoSheet()"
                        class="flex items-center justify-center w-5 h-5 rounded-full bg-white/10 hover:bg-white/20 text-zinc-400 hover:text-white transition-colors text-[10px] font-bold ml-1"
                        aria-label="Информация">?</button>
            </div>

            <div id="customLeaderboardPeriod"
                 class="custom-leaderboard-period hidden">

                <button id="leaderboardPeriodTrigger"
                        type="button"
                        class="leaderboard-period-trigger"
                        onclick="toggleLeaderboardPeriodMenu(event)"
                        aria-haspopup="true"
                        aria-expanded="false">
                    <svg class="leaderboard-period-trigger-icon"
                         viewBox="0 0 24 24" fill="none"
                         stroke="currentColor" stroke-width="1.8"
                         stroke-linecap="round" stroke-linejoin="round">
                        <rect x="3" y="5" width="18" height="16" rx="2"/>
                        <path d="M16 3v4M8 3v4M3 11h18"/>
                    </svg>

                    <span id="leaderboardPeriodTriggerLabel">
                        Выбрать даты
                    </span>

                    <svg class="leaderboard-period-trigger-chevron"
                         viewBox="0 0 24 24" fill="none"
                         stroke="currentColor" stroke-width="2"
                         stroke-linecap="round" stroke-linejoin="round">
                        <polyline points="6 9 12 15 18 9"/>
                    </svg>
                </button>

                <div id="leaderboardPeriodMenu"
                     class="leaderboard-period-menu hidden">

                    <div class="leaderboard-period-menu-header">
                        <span id="leaderboardPeriodMenuTitle">
                            Выбери диапазон дат
                        </span>

                        <button type="button"
                                class="leaderboard-period-menu-close"
                                onclick="toggleLeaderboardPeriodMenu(event)"
                                aria-label="Закрыть">
                            <svg viewBox="0 0 24 24" fill="none"
                                 stroke="currentColor" stroke-width="2"
                                 stroke-linecap="round" stroke-linejoin="round">
                                <path d="m18 6-12 12M6 6l12 12"/>
                            </svg>
                        </button>
                    </div>

                    <div id="leaderboardPeriodActions"
                         class="leaderboard-period-actions hidden">

                        <button id="editLeaderboardPeriodBtn"
                                type="button"
                                class="leaderboard-period-menu-action"
                                onclick="editLeaderboardPeriod(event)">
                            <svg viewBox="0 0 24 24" fill="none"
                                 stroke="currentColor" stroke-width="1.8"
                                 stroke-linecap="round" stroke-linejoin="round">
                                <path d="M12 20h9"/>
                                <path d="M16.5 3.5a2.12 2.12 0 0 1 3 3L8 18l-4 1 1-4Z"/>
                            </svg>
                            Изменить даты
                        </button>

                        <button id="deleteLeaderboardPeriodBtn"
                                type="button"
                                class="leaderboard-period-menu-action danger"
                                onclick="deleteLeaderboardPeriod(event)">
                            <svg viewBox="0 0 24 24" fill="none"
                                 stroke="currentColor" stroke-width="1.8"
                                 stroke-linecap="round" stroke-linejoin="round">
                                <path d="M3 6h18"/>
                                <path d="M8 6V4h8v2"/>
                                <path d="m19 6-1 14H6L5 6"/>
                                <path d="M10 11v5M14 11v5"/>
                            </svg>
                            Удалить период
                        </button>
                    </div>

                    <div id="customLeaderboardPeriodFields"
                         class="custom-leaderboard-period-fields">

                        <div class="custom-period-input">
                            <label for="topLeaderboardPeriodStart">Начало</label>
                            <input id="topLeaderboardPeriodStart"
                                   type="date">
                        </div>

                        <div class="custom-period-input">
                            <label for="topLeaderboardPeriodEnd">Окончание</label>
                            <input id="topLeaderboardPeriodEnd"
                                   type="date">
                        </div>

                        <p id="leaderboardPeriodError"
                           class="custom-leaderboard-period-error hidden"></p>

                        <div class="leaderboard-period-form-actions">
                            <button id="cancelLeaderboardPeriodBtn"
                                    type="button"
                                    class="leaderboard-period-cancel"
                                    onclick="cancelLeaderboardPeriodEdit(event)">
                                Отмена
                            </button>

                            <button id="applyLeaderboardPeriodBtn"
                                    type="button"
                                    class="custom-period-apply-inline"
                                    onclick="saveLeaderboardPeriod(event)">
                                Применить
                            </button>
                        </div>
                    </div>
                </div>
            </div>

            <div class="relative" id="cityDropdownContainer">
                <button onclick="toggleCityDropdown(event)" class="city-selector-btn">
                    <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none"
                         stroke="currentColor" stroke-width="2"
                         stroke-linecap="round" stroke-linejoin="round">
                        <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"></path>
                        <circle cx="12" cy="10" r="3"></circle>
                    </svg>
                    <span id="cityBtnText">${activeCity.label}</span>
                    <svg class="w-3 h-3 text-zinc-500 transition-transform"
                         viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <polyline points="6 9 12 15 18 9"/>
                    </svg>
                </button>

                <div id="cityDropdown" class="city-dropdown">
                    ${CITIES.map(c => `
                        <div class="city-dropdown-item ${state.currentCity === c.code ? 'selected' : ''}"
                             data-code="${c.code}" onclick="selectCity('${c.code}')">
                            <span class="city-name">${c.label}</span>
                            <div class="flex items-center gap-2">
                                ${c.badge ? `<span class="city-option-badge">${c.badge}</span>` : ''}
                                <div class="check-container">
                                    ${state.currentCity === c.code
                                        ? `<svg class="w-4 h-4 text-indigo-500" viewBox="0 0 24 24"
                                               fill="none" stroke="currentColor" stroke-width="2.5">
                                               <polyline points="20 6 9 17 4 12"></polyline>
                                           </svg>`
                                        : '<div class="w-4"></div>'}
                                </div>
                            </div>
                        </div>
                    `).join('')}
                </div>
            </div>
        </div>

        <div class="period-switcher mb-1">
            <div class="period-slider"></div>

            <span class="period-pill"
                  data-period="week"
                  onclick="switchPeriod('week')">Неделя</span>

            <span class="period-pill"
                  data-period="month"
                  onclick="switchPeriod('month')">Месяц</span>

            <span class="period-pill"
                  data-period="year"
                  onclick="switchPeriod('year')">Год</span>

            <span class="period-pill period-pill-custom"
                  data-period="custom"
                  onclick="switchPeriod('custom')">Свой</span>
        </div>

        <div class="league-switcher mb-5">
            <div class="league-slider pos-${activeLeagueIndex}"></div>

            <span class="league-pill ${league === null ? 'active' : ''}"
                  data-league="null"
                  onclick="switchLeague(null)">Все</span>
    `;

    LEAGUES.forEach(l => {
        const isActive = l === league;
        const isMy = l === state.primaryLeague;

        html += `
            <span class="league-pill ${isActive ? 'active' : ''} ${isMy ? 'my' : ''}"
                  data-league="${l}"
                  onclick="switchLeague('${l}')">${LABELS[l]}</span>`;
    });

    html += '</div>';

    html += `
        <div id="customLeaderboardPeriodHint"
             class="hidden mt-3 mb-5 rounded-xl border border-cyan-400/20 bg-cyan-400/[0.06] px-3 py-3 text-center">
            <div class="flex items-center justify-center gap-2 mb-1">
                <svg class="w-4 h-4 text-cyan-300 flex-shrink-0"
                     viewBox="0 0 24 24" fill="none"
                     stroke="currentColor" stroke-width="1.8"
                     stroke-linecap="round" stroke-linejoin="round">
                    <rect x="3" y="5" width="18" height="16" rx="2"/>
                    <path d="M16 3v4M8 3v4M3 11h18"/>
                </svg>
                <span class="text-[13px] font-semibold text-zinc-200">
                    Здесь можно установить свои даты
                </span>
            </div>
            <p class="text-[11px] leading-relaxed text-zinc-400">
                Пока период не установлен. Нажми «Выбрать даты» выше,
                чтобы задать начало и окончание рейтинга.
            </p>
        </div>

        <div id="topWeekWrapper" class="top-list-wrapper">
            <div id="topWeekList" class="top-list-container"></div>
        </div>

        <div id="myPositionBlock" class="my-position-block hidden">
            <div class="my-position-label">Твоя позиция</div>
            <div id="myPositionCard"></div>
        </div>

        <div id="topToggleWrapper" class="mt-4 hidden">
            <button id="topToggleBtn"
                    class="top-toggle-btn-full"
                    onclick="toggleTopList()">
                Показать всех
            </button>
        </div>`;

    panel.innerHTML = html;

    const list = document.getElementById('topWeekList');

    if (list && !list.dataset.bound) {
        list.dataset.bound = 'true';
        list.addEventListener('click', handleCardClick);
    }

    isExpanded = false;
    activeDetailId = null;
    isLeaderboardPeriodMenuOpen = false;
    isLeaderboardPeriodEditing = false;

    updatePeriodSwitcher();

    await refreshTopListOnly(league);
}

export function switchLeague(league) {
    state.currentLeague = league;

    const activeIndex = league === null
        ? 0
        : LEAGUES.indexOf(league) + 1;

    const slider = document.querySelector('.league-slider');

    if (slider) {
        slider.className = `league-slider pos-${activeIndex}`;
    }

    document.querySelectorAll('.league-pill').forEach(pill => {
        pill.classList.remove('active');
    });

    const key = league === null ? 'null' : league;

    document.querySelectorAll('.league-pill').forEach(pill => {
        if (pill.getAttribute('data-league') === key) {
            pill.classList.add('active');
        }
    });

    activeDetailId = null;

    refreshTopListOnly(league);
}

export function switchPeriod(period) {
    state.currentPeriod = period;

    activeDetailId = null;
    isExpanded = false;

    if (period !== 'custom') {
        isLeaderboardPeriodMenuOpen = false;
        isLeaderboardPeriodEditing = false;

        window.removeEventListener(
            'click',
            closeLeaderboardPeriodMenuOnClickOutside
        );
    }

    updatePeriodSwitcher();

    refreshTopListOnly(state.currentLeague);
}

async function refreshTopListOnly(league) {
    const container = document.getElementById('topWeekList');
    const toggleWrapper = document.getElementById('topToggleWrapper');
    const toggleBtn = document.getElementById('topToggleBtn');
    const myPosBlock = document.getElementById('myPositionBlock');
    const myPosCard = document.getElementById('myPositionCard');

    if (!container) return;

    const period = state.currentPeriod.toUpperCase();

    if (period === 'CUSTOM' && leaderboardPeriodLoadError) {
        container.innerHTML = `
            <div class="custom-period-empty">
                <p>Не удалось загрузить период</p>
                <span>Попробуй обновить страницу</span>
            </div>`;

        if (toggleWrapper) toggleWrapper.classList.add('hidden');
        if (myPosBlock) myPosBlock.classList.add('hidden');

        container.classList.remove('expanded');
        container.classList.add('collapsed');

        return;
    }

    if (period === 'CUSTOM' &&
        (!state.leaderboardPeriodStart || !state.leaderboardPeriodEnd)) {

        container.innerHTML = '';

        if (toggleWrapper) toggleWrapper.classList.add('hidden');
        if (myPosBlock) myPosBlock.classList.add('hidden');

        container.classList.remove('expanded');
        container.classList.add('collapsed');

        return;
    }

    if (period === 'CUSTOM' &&
        state.leaderboardPeriodStart > state.leaderboardPeriodEnd) {

        container.innerHTML = `
            <div class="custom-period-empty">
                <p>Проверь сохранённые даты</p>
                <span>Начало периода не может быть позже окончания</span>
            </div>`;

        if (toggleWrapper) toggleWrapper.classList.add('hidden');
        if (myPosBlock) myPosBlock.classList.add('hidden');

        container.classList.remove('expanded');
        container.classList.add('collapsed');

        return;
    }

    let periodLabel = '7 дней';

    if (period === 'MONTH') {
        periodLabel = '30 дней';
    } else if (period === 'YEAR') {
        periodLabel = '365 дней';
    } else if (period === 'CUSTOM') {
        periodLabel = getLeaderboardPeriodLabel();
    }

    try {
        let data;

        if (period === 'CUSTOM') {
            data = await API.getTopCustom(
                league,
                state.currentCity || null
            );
        } else {
            data = await API.getTop(
                period,
                league,
                state.currentCity || null
            );
        }

        const currentPlayerName = state.playerName || '';
        const fullList = data.all || data.top5 || [];

        let html = '';

        if (fullList.length === 0) {
            html = `
                <div class="text-center py-10">
                    <p class="text-[13px] text-zinc-500 mt-3">
                        Нет данных за ${periodLabel}
                    </p>
                </div>`;

            if (toggleWrapper) toggleWrapper.classList.add('hidden');
            if (myPosBlock) myPosBlock.classList.add('hidden');
        } else {
            if (toggleWrapper) {
                toggleWrapper.classList.toggle(
                    'hidden',
                    fullList.length <= 5
                );
            }

            fullList.forEach((p, i) => {
                const name = capitalizeName(p.name || '');
                const isMe = currentPlayerName &&
                    name.toLowerCase() === currentPlayerName.toLowerCase();

                const position = i + 1;
                const isFirst = position === 1;

                const leagueBadge = getLeagueBadge(p.primaryLeague);
                const showCity = !state.currentCity && p.city;
                const cityBadge = showCity ? getCityBadge(p.city) : '';

                const strengthRating = getPercentage(p.strengthRating);
                const ratingClass = getRatingClass(strengthRating);

                const isHiddenClass =
                    (!isExpanded && position > 5) ? 'hidden-item' : '';

                const detailJson = p.detailPeriod
                    ? JSON.stringify(p.detailPeriod)
                    : '';

                const safeDetails = detailJson.replace(/"/g, '&quot;');

                html += `
                    <details class="rank-card-details hof-item ${isMe ? 'mine' : ''} ${isFirst ? 'first' : ''} ${isHiddenClass}"
                             data-pos="${position}"
                             data-details="${safeDetails}"
                             data-player-id="${p.playerId || ''}"
                             data-no-swipe="true">
                        <summary class="rank-card ${ratingClass}"
                                 style="--strength: ${strengthRating}%;">
                            <div class="rank-number">${position}</div>

                            <div class="flex-1 min-w-0">
                                <div class="flex items-center justify-between gap-2">
                                    <span class="text-[15px] font-medium text-white truncate">
                                        ${name}
                                    </span>

                                    <div class="rank-meta flex items-center gap-2">
                                        <span class="rank-strength">${strengthRating}%</span>
                                        ${leagueBadge}
                                        ${cityBadge}
                                    </div>
                                </div>
                            </div>
                        </summary>

                        <div class="rank-details-wrapper"></div>
                    </details>`;
            });

            if (myPosBlock && myPosCard) {
                if (data.playerPosition > 5 && !isExpanded) {
                    myPosBlock.classList.remove('hidden');

                    const myBadge = data.playerLeague
                        ? getLeagueBadge(data.playerLeague)
                        : '';

                    const myCityBadge = (!state.currentCity && data.playerCity)
                        ? getCityBadge(data.playerCity)
                        : '';

                    myPosCard.innerHTML = `
                        <div class="rank-card mine" data-no-swipe="true">
                            <div class="rank-number">${data.playerPosition}</div>

                            <div class="flex-1 min-w-0">
                                <div class="flex items-center justify-between gap-2">
                                    <span class="text-[15px] font-medium text-white truncate">
                                        ${currentPlayerName || 'Игрок'}
                                    </span>

                                    <div class="rank-meta">
                                        ${myBadge}
                                        ${myCityBadge}
                                    </div>
                                </div>
                            </div>
                        </div>`;
                } else {
                    myPosBlock.classList.add('hidden');
                }
            }
        }

        container.innerHTML = html;

        if (isExpanded) {
            container.classList.add('expanded');
            container.classList.remove('collapsed');

            if (toggleBtn) {
                toggleBtn.textContent = 'Свернуть';
            }
        } else {
            container.classList.add('collapsed');
            container.classList.remove('expanded');

            if (toggleBtn) {
                toggleBtn.textContent = 'Показать всех';
            }
        }

    } catch (e) {
        console.error('Ошибка загрузки рейтинга игроков:', e);

        container.innerHTML = `
            <div class="text-center py-10">
                <p class="text-[13px] text-red-400">Ошибка загрузки</p>
            </div>`;

        if (toggleWrapper) toggleWrapper.classList.add('hidden');
        if (myPosBlock) myPosBlock.classList.add('hidden');
    }
}

function renderAvgDiff(diff) {
    if (diff == null || !Number.isFinite(Number(diff))) return '';

    const value = Number(diff);
    const absValue = Math.abs(value);

    const abs = absValue >= 10
        ? String(Math.round(absValue))
        : absValue.toFixed(1);

    if (value > 0) {
        return `<span class="rd-avg-diff up">▲ +${abs}%</span>`;
    }

    if (value < 0) {
        return `<span class="rd-avg-diff down">▼ -${abs}%</span>`;
    }

    return `<span class="rd-avg-diff same">= 0%</span>`;
}

function handleCardClick(e) {
    const summary = e.target.closest('.rank-card');

    if (!summary) return;

    const detailsEl = summary.parentElement;
    const wrapper = detailsEl.querySelector('.rank-details-wrapper');

    if (!detailsEl.open) {
        e.preventDefault();
        detailsEl.open = true;

        const detailJson = detailsEl.getAttribute('data-details');

        if (!detailJson || detailJson === '""') return;

        const data = JSON.parse(detailJson);

        const winrate = getPercentage(data.winrate);
        const firstPlaces = data.firstPlaces || 0;
        const secondPlaces = data.secondPlaces || 0;
        const thirdPlaces = data.thirdPlaces || 0;
        const fourthPlaces = data.fourthPlaces || 0;

        wrapper.innerHTML = `
            <div class="rd-grid">
                <div class="rd-item">
                    <span class="rd-label">ТУРНИРЫ</span>
                    <span class="rd-value">${data.tournaments || 0}</span>
                </div>

                <div class="rd-item">
                    <span class="rd-label">ЗАРАБОТАЛ</span>
                    <span class="rd-value text-emerald-400">
                        ${(data.totalAmount || 0).toLocaleString()} ₽
                    </span>
                </div>

                <div class="rd-item">
                    <span class="rd-label">СРЕДНИЙ ЧЕК</span>
                    <span class="rd-value rd-value-with-diff">
                        <span>${(data.averageAmount || 0).toLocaleString()} ₽</span>
                        ${renderAvgDiff(data.leagueAvgDiffPercent)}
                    </span>
                </div>

                <div class="rd-item">
                    <span class="rd-label">МАТЧИ</span>
                    <span class="rd-value">${data.matchesCount || 0}</span>
                </div>

                <div class="rd-item">
                    <span class="rd-label">ПОБЕДЫ</span>
                    <span class="rd-value text-emerald-400">${data.wins || 0}</span>
                </div>

                <div class="rd-item">
                    <span class="rd-label">ПОРАЖЕНИЯ</span>
                    <span class="rd-value text-red-400">${data.loses || 0}</span>
                </div>
            </div>

            <div class="rd-winrate">
                <div class="rd-winrate-header">
                    <span class="rd-label">ВИНРЕЙТ ПО МАТЧАМ</span>
                    <span class="rd-winrate-value">${winrate}%</span>
                </div>

                <div class="rd-winrate-track">
                    <div class="rd-winrate-fill" style="width: ${winrate}%"></div>
                </div>
            </div>

            <div class="rd-places">
                <div class="rd-places-title">ЗАНЯТЫЕ МЕСТА</div>

                <div class="rd-places-grid">
                    <div class="rd-place-item place-first">
                        <span class="rd-place-number">1</span>
                        <span class="rd-place-count">${firstPlaces}</span>
                    </div>

                    <div class="rd-place-item place-second">
                        <span class="rd-place-number">2</span>
                        <span class="rd-place-count">${secondPlaces}</span>
                    </div>

                    <div class="rd-place-item place-third">
                        <span class="rd-place-number">3</span>
                        <span class="rd-place-count">${thirdPlaces}</span>
                    </div>

                    <div class="rd-place-item place-fourth">
                        <span class="rd-place-number">4</span>
                        <span class="rd-place-count">${fourthPlaces}</span>
                    </div>
                </div>
            </div>`;

        document.querySelectorAll('.rank-card-details').forEach(el => {
            if (el !== detailsEl) {
                el.open = false;
            }
        });

        const container = document.getElementById('topWeekList');

        if (container) {
            container.classList.remove('collapsed');
            container.classList.add('expanded');
        }
    }
}

window.toggleTopList = function() {
    const container = document.getElementById('topWeekList');
    const btn = document.getElementById('topToggleBtn');
    const myPosBlock = document.getElementById('myPositionBlock');

    if (!container || !btn) return;

    document.querySelectorAll('.rank-card-details').forEach(el => {
        el.open = false;
    });

    if (container.classList.contains('collapsed')) {
        isExpanded = true;

        container.classList.remove('collapsed');
        container.classList.add('expanded');

        btn.textContent = 'Свернуть';

        container.querySelectorAll('.hidden-item').forEach(el => {
            el.classList.remove('hidden-item');
        });

        if (myPosBlock) {
            myPosBlock.classList.add('hidden');
        }

    } else {
        isExpanded = false;

        container.classList.remove('expanded');
        container.classList.add('collapsed');

        btn.textContent = 'Показать всех';

        container.scrollTo({
            top: 0,
            behavior: 'smooth'
        });

        setTimeout(() => {
            const items = container.querySelectorAll('.hof-item');

            items.forEach(el => {
                const pos = parseInt(el.getAttribute('data-pos'), 10);

                if (pos > 5) {
                    el.classList.add('hidden-item');
                }
            });

            refreshTopListOnly(state.currentLeague);
        }, 400);
    }
};

window.loadTopWeek = loadTopWeek;
window.switchLeague = switchLeague;
window.switchPeriod = switchPeriod;
