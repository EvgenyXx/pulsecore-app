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
const WEEKDAYS_RU = ['Вс', 'Пн', 'Вт', 'Ср', 'Чт', 'Пт', 'Сб'];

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
        const r = await API.getHalls();
        if (r) {
            state.selectedHalls = r.halls ? r.halls.split(',').map(h => h.trim()).filter(h => h) : [];
        }
    } catch (e) {}
}

export async function saveSelectedHalls() {
    const checkboxes = document.querySelectorAll('#hallsCheckboxes input[type="checkbox"]:checked');
    state.selectedHalls = Array.from(checkboxes).map(cb => cb.value);
    const hallsStr = state.selectedHalls.join(', ');
    try {
        await API.saveHalls(hallsStr);
        closeHallsSheet();
        await refreshLineupsOnly();
    } catch (e) {}
}

function toIsoDate(d) {
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${y}-${m}-${day}`;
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
    const diffToMonday = dayOfWeek === 0 ? -6 : 1 - dayOfWeek;
    const monday = new Date(activeDate);
    monday.setDate(activeDate.getDate() + diffToMonday);
    monday.setHours(0, 0, 0, 0);

    const days = [];
    for (let i = 0; i < 7; i++) {
        const d = new Date(monday);
        d.setDate(monday.getDate() + i);
        days.push(d);
    }
    return days;
}

function renderCalendarStrip(activeIso) {
    const activeDate = activeIso ? new Date(activeIso + 'T00:00:00') : getInitialCalendarDate();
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
            <button type="button" class="halls-filter-btn" onclick="openHallsSheet()" aria-label="Выбрать залы">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polygon points="22 3 2 3 10 12.46 10 19 14 21 14 12.46 22 3"/></svg>
            </button>
        </div>
    `;

    const weekDates = getWeekDates(activeDate);

    let weekHtml = `<div class="cal-week-row">`;
    WEEKDAYS_RU.forEach((w, idx) => {
        const date = weekDates[idx];
        const iso = toIsoDate(date);
        const isActive = iso === activeIso;
        const isToday = iso === todayIso;
        const weekendClass = (idx === 0 || idx === 6) ? ' weekend' : '';
        let cls = `cal-day${weekendClass}`;
        if (isActive) cls += ' active';
        if (isToday) cls += ' today';
        weekHtml += `<button type="button" class="${cls}" onclick="switchHallsDate('${iso}')"><span class="cal-wd">${w}</span><span class="cal-num">${date.getDate()}</span></button>`;
    });
    weekHtml += `</div>`;

    if (!calendarExpanded) {
        return topHtml + weekHtml;
    }

    const firstDay = new Date(year, month, 1);
    const daysInMonth = new Date(year, month + 1, 0).getDate();
    const startWeekday = firstDay.getDay();
    const prevMonthLastDate = new Date(year, month, 0).getDate();

    const cells = [];
    for (let i = startWeekday - 1; i >= 0; i--) {
        cells.push({ date: new Date(year, month - 1, prevMonthLastDate - i), otherMonth: true });
    }
    for (let day = 1; day <= daysInMonth; day++) {
        cells.push({ date: new Date(year, month, day), otherMonth: false });
    }
    const totalCells = Math.ceil(cells.length / 7) * 7;
    let nextDay = 1;
    while (cells.length < totalCells) {
        cells.push({ date: new Date(year, month + 1, nextDay++), otherMonth: true });
    }

    let gridHtml = `<div class="cal-weekdays">`;
    WEEKDAYS_RU.forEach((w, idx) => {
        const weekendClass = (idx === 0 || idx === 6) ? ' weekend' : '';
        gridHtml += `<span class="cal-weekday${weekendClass}">${w}</span>`;
    });
    gridHtml += `</div><div class="cal-grid">`;

    cells.forEach(cell => {
        const iso = toIsoDate(cell.date);
        const isActive = iso === activeIso;
        const isToday = iso === todayIso;
        const dayNum = cell.date.getDate();
        let cls = 'cal-day';
        if (cell.otherMonth) cls += ' other';
        if (isActive) cls += ' active';
        if (isToday) cls += ' today';
        gridHtml += `<button type="button" class="${cls}" onclick="switchHallsDate('${iso}')"><span>${dayNum}</span></button>`;
    });
    gridHtml += `</div>`;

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
    const newDate = new Date(base.getFullYear(), base.getMonth() + delta, 1);
    const day = base.getDate();
    const maxDay = new Date(newDate.getFullYear(), newDate.getMonth() + 1, 0).getDate();
    const clampedDay = Math.min(day, maxDay);
    const target = new Date(newDate.getFullYear(), newDate.getMonth(), clampedDay);

    state.calendarMonth = toIsoDate(target);
    state.hallsDate = toIsoDate(target);

    const container = document.getElementById('lineupsCalendar');
    if (container) container.innerHTML = renderCalendarStrip(state.hallsDate);
    refreshLineupsOnly();
}

export function switchHallsDate(date) {
    if (!date) return;
    state.hallsDate = date;
    state.calendarMonth = date;

    const container = document.getElementById('lineupsCalendar');
    if (container) container.innerHTML = renderCalendarStrip(date);

    refreshLineupsOnly();
}

function renderTypeBadge(type) {
    if (!type) return '';
    const isNew = String(type).toLowerCase().includes('new') || String(type).toLowerCase() === 'four_pl_new';
    return isNew
        ? '<span class="lineup-type-badge lineup-type-new">New</span>'
        : '<span class="lineup-type-badge lineup-type-std">Standard</span>';
}

function renderSingleCard(l) {
    const playersArray = (l.players || '—')
        .split(',')
        .map(p => capitalizeName(p.trim()))
        .filter(p => p);

    const playersList = playersArray.length > 0
        ? playersArray.map(p => `<span class="lineup-player-name">${p}</span>`).join('')
        : '<span class="text-zinc-600 text-xs">—</span>';

    const isPlayerInLineup = l.player || l.inLineup || l.isPlayer || false;
    const rowClass = isPlayerInLineup ? 'lineup-card is-player' : 'lineup-card';
    const beam = isPlayerInLineup ? '<span class="lineup-beam" aria-hidden="true"></span>' : '';
    const typeBadge = renderTypeBadge(l.type);
    const dateValue = l.date ? formatDateShort(l.date) : '—';

    const mlIcon = l.link
        ? `<a class="lineup-ml-icon" href="${l.link}" target="_blank" rel="noopener" aria-label="Открыть на ML">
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
                        <span class="lineup-meta-value lineup-time-value">${l.time || '??:??'}</span>
                    </div>
                    <div class="lineup-meta-row">
                        <span class="lineup-meta-label">Лига</span>
                        <span class="lineup-meta-value lineup-league-value">${l.league || '?'}</span>
                    </div>
                    <div class="lineup-meta-row">
                        <span class="lineup-meta-label">Зал</span>
                        <span class="lineup-meta-value">${l.hall}</span>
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

    list.innerHTML = '<div id="lineupsLoader" style="text-align:center; padding: 20px; color:#71717a; font-size:12px;">Загрузка...</div>';

    if (scrollContainer) scrollContainer.scrollTop = 0;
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
            if (currentPage === 0) list.innerHTML = '';
            const loader = document.getElementById('lineupsLoader');
            if (loader) loader.remove();

            let chunkHtml = '';
            items.forEach(l => { chunkHtml += renderSingleCard(l); });

            const wrapper = document.createElement('div');
            wrapper.innerHTML = chunkHtml;

            requestAnimationFrame(() => {
                requestAnimationFrame(() => {
                    while (wrapper.firstChild) list.appendChild(wrapper.firstChild);
                });
            });
        }

        isLastPage = pageData.last !== undefined ? pageData.last : (items.length < 7);
        currentPage++;
    } catch (e) {
        console.error('Ошибка загрузки:', e);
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

export function toggleAllHalls() {
    const allCheckbox = document.getElementById('allHallsCheckbox');
    const checkboxes = document.querySelectorAll('#hallsCheckboxes input[type="checkbox"]');
    const selectAll = allCheckbox.checked;
    checkboxes.forEach(cb => { cb.checked = selectAll; cb.parentElement.classList.toggle('selected', selectAll); });
}

export async function loadHallsContent() {
    const c = document.getElementById('actionContent');
    c.innerHTML = '';

    await loadSelectedHalls();

    if (!state.hallsDate) {
        state.hallsDate = toIsoDate(new Date());
    }

    let allHalls = [];
    try {
        const data = await API.getAllLineups(state.hallsDate);
        allHalls = data.sort();
    } catch (e) {}

    let html = '<div class="halls-main-container">';

    html += `<div class="lineups-calendar ${calendarExpanded ? '' : 'collapsed'}" id="lineupsCalendar">${renderCalendarStrip(state.hallsDate)}</div>`;

    html += `<div class="halls-scroll-area" id="hallsScrollArea">
        <div id="lineupsList"></div>
    </div>`;

    html += `</div>`;

    html += `<div class="halls-sheet-overlay" id="hallsSheetOverlay" onclick="if(event.target===this)closeHallsSheet()">
        <div class="halls-sheet" onclick="event.stopPropagation()">
            <div class="halls-sheet-handle"></div>
            <h3 class="halls-sheet-title">Выберите залы</h3>
            <div class="flex items-center justify-end mb-3">
                <label class="hall-select-all" onclick="event.stopPropagation()">
                    <input type="checkbox" id="allHallsCheckbox" ${state.selectedHalls.length === allHalls.length ? 'checked' : ''} onchange="toggleAllHalls()" class="accent-indigo-500 w-4 h-4">
                    <span class="text-xs text-zinc-300 select-none">Выбрать все</span>
                </label>
            </div>
            <div class="grid grid-cols-2 gap-2" id="hallsCheckboxes">`;
    allHalls.forEach(hall => {
        const checked = state.selectedHalls.includes(hall);
        html += `<label class="hall-checkbox-card ${checked ? 'selected' : ''}"><input type="checkbox" value="${hall}" ${checked ? 'checked' : ''} onchange="this.parentElement.classList.toggle('selected', this.checked)"><span class="text-sm text-white">${hall}</span></label>`;
    });
    html += `</div>
            <button onclick="saveSelectedHalls()" class="apple-save-btn">Применить</button>
        </div>
    </div>`;

    c.innerHTML = html;

    bindScroll();
    if (state.selectedHalls.length > 0) {
        await refreshLineupsOnly();
    } else {
        document.getElementById('lineupsList').innerHTML = '<div class="text-center py-8 text-gray-500"><span class="text-2xl">📭</span><p class="text-xs">Выберите залы</p></div>';
    }
}

window.switchHallsDate = switchHallsDate;
window.shiftCalendarMonth = shiftCalendarMonth;
window.toggleCalendarExpand = toggleCalendarExpand;