import { API } from '../core/api.js';
import { state } from '../core/state.js';
import { formatDateShort, capitalizeName } from '../core/utils.js';

let currentPage = 0;
let isLastPage = false;
let isLoading = false;
let scrollContainer = null;

const MONTHS_RU = [
    'Январь', 'Февраль', 'Март', 'Апрель', 'Май', 'Июнь',
    'Июль', 'Август', 'Сентябрь', 'Октябрь', 'Ноябрь', 'Декабрь'
];

const WEEKDAYS_RU = ['Пн', 'Вт', 'Ср', 'Чт', 'Пт', 'Сб', 'Вс'];

const CITY_HALLS = [
    { id: 'rostov', name: 'Ростов', scene: 'rostov', halls: ['№10', '№11'] },
    { id: 'orenburg', name: 'Оренбург', scene: 'orenburg', halls: ['№20', '№21'] },
    { id: 'piter', name: 'Питер', scene: 'piter', halls: ['№3', '№4', '№8', '№9'] },
    { id: 'ussuriysk', name: 'Уссурийск', scene: 'ussuriysk', halls: ['№5'] },
    { id: 'saransk', name: 'Саранск', scene: 'saransk', halls: ['№1','№2','№6','№7'] }
];

const ALL_HALLS = CITY_HALLS.flatMap(city => city.halls);

let calendarExpanded = localStorage.getItem('lineupsCalendarExpanded') === 'true';

export function loadHallsUIState() {
    const collapsed = localStorage.getItem('hallsCheckboxesCollapsed') === 'true';
    const allSelected = localStorage.getItem('hallsAllSelected') === 'true';
    return { collapsed, allSelected };
}

export function saveHallsUIState(collapsed, allSelected) {
    localStorage.setItem('hallsCheckboxesCollapsed', collapsed);
    localStorage.setItem('hallsAllSelected', allSelected);
}

export async function loadSelectedHalls() {
    try {
        const response = await API.getHalls();
        if (response) {
            state.selectedHalls = response.halls
                ? response.halls.split(',').map(hall => hall.trim()).filter(Boolean)
                : [];
        }
    } catch (error) {
        console.error('Ошибка загрузки выбранных залов:', error);
    }
}

export async function saveSelectedHalls() {
    const checkboxes = document.querySelectorAll(
        '#hallsCheckboxes input[data-hall]:checked'
    );

    state.selectedHalls = Array.from(checkboxes, checkbox => checkbox.value);
    const hallsString = state.selectedHalls.join(', ');

    try {
        await API.saveHalls(hallsString);
        closeHallsSheet();
        await refreshLineupsOnly();
    } catch (error) {
        console.error('Ошибка сохранения залов:', error);
    }
}

function toIsoDate(date) {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
}

function getInitialCalendarDate() {
    if (state.hallsDate) {
        const parts = state.hallsDate.split('-');
        if (parts.length === 3) {
            return new Date(Number(parts[0]), Number(parts[1]) - 1, Number(parts[2]));
        }
    }

    const today = new Date();
    today.setHours(0, 0, 0, 0);
    return today;
}

function getWeekDates(activeDate) {
    const dayOfWeek = activeDate.getDay();
    const diffToMonday = (dayOfWeek + 6) % 7;
    const monday = new Date(activeDate);

    monday.setDate(activeDate.getDate() - diffToMonday);
    monday.setHours(0, 0, 0, 0);

    return Array.from({ length: 7 }, (_, index) => {
        const date = new Date(monday);
        date.setDate(monday.getDate() + index);
        return date;
    });
}

function renderCalendarStrip(activeIso) {
    const activeDate = activeIso
        ? new Date(`${activeIso}T00:00:00`)
        : getInitialCalendarDate();

    const year = activeDate.getFullYear();
    const month = activeDate.getMonth();
    const todayIso = toIsoDate(new Date());

    const topHtml = `
        <div class="cal-top">
            <button type="button" class="cal-nav" onclick="shiftCalendarMonth(-1)" aria-label="Предыдущий месяц">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><polyline points="15 18 9 12 15 6"/></svg>
            </button>
            <button type="button" class="cal-month cal-month-btn" onclick="toggleCalendarExpand()" aria-label="Развернуть календарь">
                <span>${MONTHS_RU[month]} ${year}</span>
                <svg class="cal-chevron ${calendarExpanded ? 'expanded' : ''}" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><polyline points="6 9 12 15 18 9"/></svg>
            </button>
            <button type="button" class="cal-nav" onclick="shiftCalendarMonth(1)" aria-label="Следующий месяц">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><polyline points="9 18 15 12 9 6"/></svg>
            </button>
            <button type="button" class="halls-filter-btn" onclick="openHallsSheet()" aria-label="Выбрать города">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polygon points="22 3 2 3 10 12.46 10 19 14 21 14 12.46 22 3"/></svg>
            </button>
        </div>
    `;

    const weekDates = getWeekDates(activeDate);
    let weekHtml = '<div class="cal-week-row">';

    WEEKDAYS_RU.forEach((weekday, index) => {
        const date = weekDates[index];
        const iso = toIsoDate(date);
        const isActive = iso === activeIso;
        const isToday = iso === todayIso;
        const weekendClass = index >= 5 ? ' weekend' : '';
        let className = `cal-day${weekendClass}`;

        if (isActive) className += ' active';
        if (isToday) className += ' today';

        weekHtml += `
            <button type="button" class="${className}" onclick="switchHallsDate('${iso}')">
                <span class="cal-wd">${weekday}</span>
                <span class="cal-num">${date.getDate()}</span>
            </button>
        `;
    });

    weekHtml += '</div>';

    if (!calendarExpanded) {
        return topHtml + weekHtml;
    }

    const firstDay = new Date(year, month, 1);
    const daysInMonth = new Date(year, month + 1, 0).getDate();
    const startWeekday = (firstDay.getDay() + 6) % 7;
    const previousMonthLastDate = new Date(year, month, 0).getDate();
    const cells = [];

    for (let index = startWeekday - 1; index >= 0; index--) {
        cells.push({
            date: new Date(year, month - 1, previousMonthLastDate - index),
            otherMonth: true
        });
    }

    for (let day = 1; day <= daysInMonth; day++) {
        cells.push({ date: new Date(year, month, day), otherMonth: false });
    }

    const totalCells = Math.ceil(cells.length / 7) * 7;
    let nextMonthDay = 1;

    while (cells.length < totalCells) {
        cells.push({
            date: new Date(year, month + 1, nextMonthDay++),
            otherMonth: true
        });
    }

    let gridHtml = '<div class="cal-weekdays">';

    WEEKDAYS_RU.forEach((weekday, index) => {
        gridHtml += `<span class="cal-weekday${index >= 5 ? ' weekend' : ''}">${weekday}</span>`;
    });

    gridHtml += '</div><div class="cal-grid">';

    cells.forEach(cell => {
        const iso = toIsoDate(cell.date);
        const isActive = iso === activeIso;
        const isToday = iso === todayIso;
        let className = 'cal-day';

        if (cell.otherMonth) className += ' other';
        if (isActive) className += ' active';
        if (isToday) className += ' today';

        gridHtml += `
            <button type="button" class="${className}" onclick="switchHallsDate('${iso}')">
                <span>${cell.date.getDate()}</span>
            </button>
        `;
    });

    gridHtml += '</div>';
    return topHtml + gridHtml;
}

export function toggleCalendarExpand() {
    calendarExpanded = !calendarExpanded;
    localStorage.setItem('lineupsCalendarExpanded', calendarExpanded);

    const container = document.getElementById('lineupsCalendar');
    if (container) {
        container.classList.toggle('collapsed', !calendarExpanded);
        container.innerHTML = renderCalendarStrip(state.hallsDate);
    }
}

export function shiftCalendarMonth(delta) {
    const base = getInitialCalendarDate();
    const targetMonth = new Date(base.getFullYear(), base.getMonth() + delta, 1);
    const targetDay = Math.min(
        base.getDate(),
        new Date(targetMonth.getFullYear(), targetMonth.getMonth() + 1, 0).getDate()
    );
    const targetDate = new Date(targetMonth.getFullYear(), targetMonth.getMonth(), targetDay);

    state.calendarMonth = toIsoDate(targetDate);
    state.hallsDate = toIsoDate(targetDate);

    const container = document.getElementById('lineupsCalendar');
    if (container) {
        container.innerHTML = renderCalendarStrip(state.hallsDate);
    }

    refreshLineupsOnly();
}

export function switchHallsDate(date) {
    if (!date) return;

    state.hallsDate = date;
    state.calendarMonth = date;

    const container = document.getElementById('lineupsCalendar');
    if (container) {
        container.innerHTML = renderCalendarStrip(date);
    }

    refreshLineupsOnly();
}

function renderTypeBadge(type) {
    if (!type) return '';

    const normalizedType = String(type).toLowerCase();
    const isNew = normalizedType.includes('new') || normalizedType === 'four_pl_new';

    return isNew
        ? '<span class="lineup-type-badge lineup-type-new">New</span>'
        : '<span class="lineup-type-badge lineup-type-std">Standard</span>';
}

function renderSingleCard(lineup) {
    const playersArray = (lineup.players || '—')
        .split(',')
        .map(player => capitalizeName(player.trim()))
        .filter(Boolean);

    const playersList = playersArray.length > 0
        ? playersArray.map(player => `<span class="lineup-player-name">${player}</span>`).join('')
        : '<span class="text-zinc-600 text-xs">—</span>';

    const isPlayerInLineup = lineup.player || lineup.inLineup || lineup.isPlayer || false;
    const rowClass = isPlayerInLineup ? 'lineup-card is-player' : 'lineup-card';
    const beam = isPlayerInLineup
        ? '<span class="lineup-beam" aria-hidden="true"></span>'
        : '';
    const typeBadge = renderTypeBadge(lineup.type);
    const dateValue = lineup.date ? formatDateShort(lineup.date) : '—';

    const mlIcon = lineup.link
        ? `<a class="lineup-ml-icon" href="${lineup.link}" target="_blank" rel="noopener" aria-label="Открыть на ML">
               <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                   <path d="M18 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h6"/>
                   <polyline points="15 3 21 3 21 9"/>
                   <line x1="10" y1="14" x2="21" y2="3"/>
               </svg>
           </a>`
        : '';

    return `
        <div class="${rowClass}">
            ${beam}
            ${mlIcon}
            <div class="lineup-date-row">
                <span class="lineup-meta-label">Дата</span>
                <span class="lineup-meta-value">${dateValue}</span>
            </div>
            <div class="lineup-body">
                <div class="lineup-meta">
                    <div class="lineup-meta-row">
                        <span class="lineup-meta-label">Время</span>
                        <span class="lineup-meta-value lineup-time-value">${lineup.time || '??:??'}</span>
                    </div>
                    <div class="lineup-meta-row">
                        <span class="lineup-meta-label">Лига</span>
                        <span class="lineup-meta-value lineup-league-value">${lineup.league || '?'}</span>
                    </div>
                    <div class="lineup-meta-row">
                        <span class="lineup-meta-label">Зал</span>
                        <span class="lineup-meta-value">${lineup.hall}</span>
                    </div>
                    ${typeBadge ? `<div class="lineup-meta-row"><span class="lineup-meta-label">Формат</span>${typeBadge}</div>` : ''}
                </div>
                <div class="lineup-players-wrapper">
                    <div class="lineup-players-column">${playersList}</div>
                </div>
            </div>
        </div>
    `;
}

export async function refreshLineupsOnly() {
    resetPagination();

    const list = document.getElementById('lineupsList');
    if (!list) return;

    list.innerHTML = '<div id="lineupsLoader" style="text-align:center;padding:20px;color:#71717a;font-size:12px;">Загрузка...</div>';

    if (scrollContainer) {
        scrollContainer.scrollTop = 0;
    }

    await loadPage();
}

async function loadPage() {
    if (isLoading || isLastPage) return;

    isLoading = true;

    try {
        const pageData = await API.getMyLineups(state.hallsDate, currentPage, 7);
        const items = pageData.content || [];
        const list = document.getElementById('lineupsList');

        if (list) {
            if (currentPage === 0) {
                list.innerHTML = '';
            }

            const loader = document.getElementById('lineupsLoader');
            if (loader) loader.remove();

            const wrapper = document.createElement('div');
            wrapper.innerHTML = items.map(renderSingleCard).join('');

            requestAnimationFrame(() => {
                requestAnimationFrame(() => {
                    while (wrapper.firstChild) {
                        list.appendChild(wrapper.firstChild);
                    }
                });
            });
        }

        isLastPage = pageData.last !== undefined ? pageData.last : items.length < 7;
        currentPage++;
    } catch (error) {
        console.error('Ошибка загрузки:', error);
    } finally {
        isLoading = false;
    }
}

function resetPagination() {
    currentPage = 0;
    isLastPage = false;
    isLoading = false;
}

function bindScroll() {
    scrollContainer = document.getElementById('hallsScrollArea');
    if (!scrollContainer) return;

    scrollContainer.addEventListener('scroll', () => {
        if (scrollContainer.scrollHeight - scrollContainer.scrollTop <= scrollContainer.clientHeight + 100) {
            loadPage();
        }
    });
}

window.openHallsSheet = function() {
    const overlay = document.getElementById('hallsSheetOverlay');

    if (overlay) {
        document.body.appendChild(overlay);
        overlay.classList.add('open');
    }

    const bottomTab = document.getElementById('bottomTab');
    if (bottomTab) bottomTab.style.display = 'none';
};

window.closeHallsSheet = function() {
    const overlay = document.getElementById('hallsSheetOverlay');
    if (overlay) overlay.classList.remove('open');

    const bottomTab = document.getElementById('bottomTab');
    if (bottomTab) bottomTab.style.display = '';
};

export function toggleHallsCheckboxes() {}

function updateCityCounter(cityId) {
    const city = CITY_HALLS.find(item => item.id === cityId);
    if (!city) return;

    const selectedCount = city.halls.filter(hall => {
        const checkbox = document.querySelector(
            `#hallsCheckboxes input[data-hall][value="${hall}"]`
        );
        return checkbox && checkbox.checked;
    }).length;

    const counter = document.querySelector(`[data-city-counter="${cityId}"]`);
    if (counter) {
        counter.textContent = `${selectedCount}/${city.halls.length}`;
    }
}

function updateCityCheckbox(cityId) {
    const city = CITY_HALLS.find(item => item.id === cityId);
    if (!city) return;

    const selectedCount = city.halls.filter(hall => {
        const checkbox = document.querySelector(
            `#hallsCheckboxes input[data-hall][value="${hall}"]`
        );
        return checkbox && checkbox.checked;
    }).length;

    const cityCheckbox = document.querySelector(
        `#hallsCheckboxes input[data-city="${cityId}"]`
    );

    if (cityCheckbox) {
        cityCheckbox.checked = selectedCount === city.halls.length;
        cityCheckbox.indeterminate = selectedCount > 0 && selectedCount < city.halls.length;
        cityCheckbox.closest('.hall-city-select')?.classList.toggle(
            'partial',
            selectedCount > 0 && selectedCount < city.halls.length
        );
    }
}

function updateAllHallsCheckbox() {
    const allCheckbox = document.getElementById('allHallsCheckbox');
    if (!allCheckbox) return;

    const hallCheckboxes = document.querySelectorAll(
        '#hallsCheckboxes input[data-hall]'
    );

    allCheckbox.checked = Array.from(hallCheckboxes).every(checkbox => checkbox.checked);
    allCheckbox.indeterminate = Array.from(hallCheckboxes).some(checkbox => checkbox.checked)
        && !allCheckbox.checked;
}

export function handleHallChange(checkbox, cityId) {
    checkbox.parentElement.classList.toggle('selected', checkbox.checked);
    updateCityCounter(cityId);
    updateCityCheckbox(cityId);
    updateAllHallsCheckbox();
}

export function handleCityChange(checkbox, cityId) {
    const city = CITY_HALLS.find(item => item.id === cityId);
    if (!city) return;

    city.halls.forEach(hall => {
        const hallCheckbox = document.querySelector(
            `#hallsCheckboxes input[data-hall][value="${hall}"]`
        );

        if (hallCheckbox) {
            hallCheckbox.checked = checkbox.checked;
            hallCheckbox.closest('.hall-checkbox-card')?.classList.toggle(
                'selected',
                checkbox.checked
            );
        }
    });

    updateCityCounter(cityId);
    updateCityCheckbox(cityId);
    updateAllHallsCheckbox();
}

export function toggleAllHalls() {
    const allCheckbox = document.getElementById('allHallsCheckbox');
    if (!allCheckbox) return;

    const selectAll = allCheckbox.checked;
    const hallCheckboxes = document.querySelectorAll(
        '#hallsCheckboxes input[data-hall]'
    );

    hallCheckboxes.forEach(checkbox => {
        checkbox.checked = selectAll;
        checkbox.closest('.hall-checkbox-card')?.classList.toggle('selected', selectAll);
    });

    CITY_HALLS.forEach(city => {
        updateCityCounter(city.id);
        updateCityCheckbox(city.id);
    });

    allCheckbox.indeterminate = false;
}

function cityIllustration(scene) {
    const scenes = {
        rostov: `
            <path d="M6 54 L32 22 L58 54" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linejoin="round"/>
            <path d="M14 54 L32 32 L50 54" fill="none" stroke="currentColor" stroke-width="1.4" stroke-linejoin="round" opacity=".7"/>
            <path d="M4 54 H60" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
            <path d="M4 62 H60" stroke="currentColor" stroke-width="1.2" opacity=".5"/>
            <path d="M8 62 V54 M56 62 V54" stroke="currentColor" stroke-width="1.4" opacity=".7"/>
            <path d="M0 66 Q30 60 64 66" fill="none" stroke="currentColor" stroke-width="1.2" opacity=".4"/>
        `,
        orenburg: `
            <path d="M32 14 V54" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"/>
            <path d="M32 14 L26 22 L32 20 L38 22 Z" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linejoin="round"/>
            <path d="M22 54 V34 H42 V54" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round"/>
            <path d="M22 34 L32 26 L42 34" fill="none" stroke="currentColor" stroke-width="1.4" stroke-linejoin="round" opacity=".7"/>
            <path d="M10 54 V44 H22 M42 44 H54 V54" fill="none" stroke="currentColor" stroke-width="1.4" opacity=".7"/>
            <path d="M4 54 H60" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
            <path d="M18 54 V48 M46 54 V48" stroke="currentColor" stroke-width="1.2" opacity=".6"/>
        `,
        piter: `
            <path d="M32 8 V54" stroke="currentColor" stroke-width="2.4" stroke-linecap="round"/>
            <path d="M32 8 L29 14 L32 12 L35 14 Z" fill="none" stroke="currentColor" stroke-width="1.4"/>
            <path d="M24 54 V30 H40 V54" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round"/>
            <path d="M24 30 L32 20 L40 30" fill="none" stroke="currentColor" stroke-width="1.4" stroke-linejoin="round" opacity=".7"/>
            <path d="M12 54 V40 H24 M40 40 H52 V54" fill="none" stroke="currentColor" stroke-width="1.4" opacity=".7"/>
            <path d="M8 54 V46 M56 54 V46" stroke="currentColor" stroke-width="1.2" opacity=".6"/>
            <path d="M4 54 H60" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
        `,
        ussuriysk: `
            <path d="M6 56 L20 30 L34 56" fill="none" stroke="currentColor" stroke-width="2" stroke-linejoin="round"/>
            <path d="M30 56 L44 30 L58 56" fill="none" stroke="currentColor" stroke-width="2" stroke-linejoin="round"/>
            <path d="M18 56 V44 M46 56 V44" stroke="currentColor" stroke-width="1.4" opacity=".7"/>
            <path d="M4 56 H60" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
            <path d="M22 40 Q32 34 42 40" fill="none" stroke="currentColor" stroke-width="1.2" opacity=".5"/>
            <circle cx="32" cy="24" r="4" fill="none" stroke="currentColor" stroke-width="1.2" opacity=".6"/>
        `,
        saransk: `
            <path d="M32 10 V54" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"/>
            <path d="M32 10 L28 16 L32 14 L36 16 Z" fill="none" stroke="currentColor" stroke-width="1.4"/>
            <path d="M22 54 V32 H42 V54" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round"/>
            <path d="M22 32 L32 22 L42 32" fill="none" stroke="currentColor" stroke-width="1.4" stroke-linejoin="round" opacity=".7"/>
            <path d="M12 54 V42 H22 M42 42 H52 V54" fill="none" stroke="currentColor" stroke-width="1.4" opacity=".7"/>
            <path d="M16 54 V48 M48 54 V48" stroke="currentColor" stroke-width="1.2" opacity=".6"/>
            <path d="M4 54 H60" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
        `
    };

    const cityScene = scene || 'rostov';

    return `
        <svg class="hall-city-illustration" viewBox="0 0 64 70" fill="none" aria-hidden="true">
            ${scenes[cityScene]}
        </svg>
    `;
}

function renderCityCard(city) {
    const selectedCount = city.halls.filter(hall => state.selectedHalls.includes(hall)).length;
    const isCitySelected = selectedCount === city.halls.length;
    const hallsLabel = city.halls.map(hall => hall.replace('№', '')).join(', ');

    return `
        <section class="hall-city-card hall-city-card-${city.scene}">
            <div class="hall-city-art">${cityIllustration(city.scene)}</div>
            <div class="hall-city-content">
                <div class="hall-city-header">
                    <div class="hall-city-title-group">
                        <h4 class="hall-city-name">${city.name}</h4>
                        <span class="hall-city-halls-label">Залы: ${hallsLabel}</span>
                    </div>
                    <label class="hall-city-select" title="Выбрать весь город">
                        <input type="checkbox" data-city="${city.id}"
                               ${isCitySelected ? 'checked' : ''}
                               onchange="handleCityChange(this, '${city.id}')">
                        <span class="hall-city-select-check" aria-hidden="true">
                            <svg width="14" height="14" viewBox="0 0 24 24" fill="none"
                                 stroke="currentColor" stroke-width="3.2" stroke-linecap="round"
                                 stroke-linejoin="round"><polyline points="20 6 9 17 4 12"/></svg>
                        </span>
                    </label>
                </div>
            </div>
            <div class="hall-city-halls">
                ${city.halls.map(hall => {
                    const checked = state.selectedHalls.includes(hall);
                    return `
                        <label class="hall-checkbox-card ${checked ? 'selected' : ''}">
                            <input type="checkbox" data-hall value="${hall}" ${checked ? 'checked' : ''}
                                   onchange="handleHallChange(this, '${city.id}')">
                            <span class="hall-checkbox-label">${hall}</span>
                            <span class="hall-checkbox-check" aria-hidden="true">
                                <svg width="13" height="13" viewBox="0 0 24 24" fill="none"
                                     stroke="currentColor" stroke-width="3" stroke-linecap="round"
                                     stroke-linejoin="round"><polyline points="20 6 9 17 4 12"/></svg>
                            </span>
                        </label>
                    `;
                }).join('')}
            </div>
        </section>
    `;
}

export async function loadHallsContent() {
    const container = document.getElementById('actionContent');
    if (!container) return;

    container.innerHTML = '';
    await loadSelectedHalls();

    if (!state.hallsDate) {
        state.hallsDate = toIsoDate(new Date());
    }

    const allSelected = state.selectedHalls.length === ALL_HALLS.length;
    container.innerHTML = `
        <div class="halls-main-container">
            <div class="lineups-calendar ${calendarExpanded ? '' : 'collapsed'}" id="lineupsCalendar">
                ${renderCalendarStrip(state.hallsDate)}
            </div>
            <div class="halls-scroll-area" id="hallsScrollArea">
                <div id="lineupsList"></div>
            </div>
        </div>
        <div class="halls-sheet-overlay" id="hallsSheetOverlay"
             onclick="if(event.target===this)closeHallsSheet()">
            <div class="halls-sheet" onclick="event.stopPropagation()">
                <div class="halls-sheet-handle"></div>
                <div class="hall-sheet-toolbar">
                    <div class="hall-sheet-description">
                        <span class="hall-sheet-description-title">Выберите города</span>
                        <span class="hall-sheet-description-subtitle">Будут показаны турниры из выбранных городов</span>
                    </div>
                    <label class="hall-select-all" onclick="event.stopPropagation()">
                        <input type="checkbox" id="allHallsCheckbox" ${allSelected ? 'checked' : ''}
                               onchange="toggleAllHalls()">
                        <span>Все</span>
                    </label>
                </div>
                <div class="hall-city-groups" id="hallsCheckboxes">
                    ${CITY_HALLS.map(renderCityCard).join('')}
                </div>
                <button type="button" onclick="saveSelectedHalls()" class="apple-save-btn">Применить</button>
            </div>
        </div>
    `;

    bindScroll();

    if (state.selectedHalls.length > 0) {
        await refreshLineupsOnly();
    } else {
        document.getElementById('lineupsList').innerHTML = `
            <div class="text-center py-8 text-gray-500">
                <span class="text-2xl">📭</span>
                <p class="text-xs">Выберите залы</p>
            </div>
        `;
    }
}

window.switchHallsDate = switchHallsDate;
window.shiftCalendarMonth = shiftCalendarMonth;
window.toggleCalendarExpand = toggleCalendarExpand;
window.toggleAllHalls = toggleAllHalls;
window.handleHallChange = handleHallChange;
window.handleCityChange = handleCityChange;
window.saveSelectedHalls = saveSelectedHalls;