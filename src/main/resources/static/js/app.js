
import {API} from './core/api.js';
import {state} from './core/state.js';
import {formatMoney, capitalizeName} from './core/utils.js';
import {loadDashboardWidgets, goHome, highlightNav} from './dashboard/dashboard.js';
import {loadTopWeek, switchLeague, switchPeriod} from './modules/top.js';
import {
    loadSelectedHalls, loadHallsContent, switchHallsDate, toggleAllHalls, toggleHallsCheckboxes, saveSelectedHalls
} from './modules/lineup.js';
import {
    executeSum, saveEarningsStartDate, openEditTournamentModal, closeEditTournamentModal, saveTournamentEdit, changePage
} from './modules/sum.js';
import {checkSubscription, subBlockHtml} from './modules/subscription-block.js';
import {toggleSumHelp} from './modules/sum-help-sheet.js';

window.goHome = goHome;
window.showAction = showAction;
window.switchLeague = switchLeague;
window.switchPeriod = switchPeriod;
window.executeSum = executeSum;
window.saveEarningsStartDate = saveEarningsStartDate;
window.openEditTournamentModal = openEditTournamentModal;
window.closeEditTournamentModal = closeEditTournamentModal;
window.saveTournamentEdit = saveTournamentEdit;
window.changePage = changePage;
window.switchHallsDate = switchHallsDate;
window.toggleAllHalls = toggleAllHalls;
window.toggleHallsCheckboxes = toggleHallsCheckboxes;
window.saveSelectedHalls = saveSelectedHalls;
window.logout = logout;
window.toggleTheme = toggleTheme;
window.toggleSumHelp = toggleSumHelp;

window.loadDashboardWidgets = loadDashboardWidgets;
window.loadTopWeek = loadTopWeek;
window.loadSelectedHalls = loadSelectedHalls;

function escapeHtml(value) {
    return String(value ?? '').replace(/[&<>"']/g, char => ({
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#39;'
    })[char]);
}

function renderLastResult(result) {
    if (!result) return '';

    const amount = formatMoney(result.amount);
    const date = escapeHtml(result.date || 'Дата не указана');

    const place = result.place != null
        ? `<span class="last-result-badge last-result-place">${escapeHtml(result.place)} место</span>`
        : '';

    const league = result.league
        ? `<span class="last-result-badge last-result-league">Лига ${escapeHtml(result.league)}</span>`
        : '';

    const editButton = result.resultId != null
        ? `
            <button
                type="button"
                class="last-result-edit text-xs text-zinc-400 hover:text-white transition-colors"
                data-result-id="${escapeHtml(result.resultId)}"
                data-date="${escapeHtml(result.date || '')}"
                data-amount="${escapeHtml(result.amount)}"
            >
                Редактировать
            </button>
        `
        : '';

    return `
        <div class="apple-card last-result-card">
            <div class="flex items-center justify-between w-full gap-3">
                <div class="last-result-caption">Последний результат</div>
                ${editButton}
            </div>

            <div class="last-result-amount">${amount}</div>

            <div class="last-result-meta">
                <div class="last-result-badges">
                    ${place}
                    ${league}
                </div>

                <span class="last-result-date">
                    <svg width="13" height="13" viewBox="0 0 24 24"
                         fill="none" stroke="currentColor" stroke-width="1.8"
                         stroke-linecap="round" stroke-linejoin="round"
                         aria-hidden="true">
                        <rect x="3" y="4" width="18" height="17" rx="2"/>
                        <path d="M16 2v4M8 2v4M3 10h18"/>
                    </svg>
                    ${date}
                </span>
            </div>
        </div>
    `;
}

function updateLastResultCard() {
    const container = document.querySelector('.sum-menu');
    if (!container) return;

    container.innerHTML = renderLastResult(state.lastResult);

    container.querySelector('.last-result-edit')?.addEventListener('click', event => {
        const button = event.currentTarget;

        openEditTournamentModal(
            button.dataset.resultId,
            button.dataset.date,
            Number(button.dataset.amount)
        );
    });
}

document.addEventListener('pulsecore:last-result-updated', updateLastResultCard);

async function showAction(action) {
    const homePage = document.getElementById('homePage');
    const actionPage = document.getElementById('actionPage');
    const content = document.getElementById('actionContent');
    const title = document.getElementById('actionTitle');

    highlightNav('nav-' + action);

    homePage.style.display = 'none';
    actionPage.classList.remove('hidden');
    actionPage.style.display = 'block';
    actionPage.style.opacity = '1';

    if (action === 'halls') {
        title.innerHTML = `
<!--            <h2 class="action-title-3d" data-text="Расписание турниров">Расписание турниров</h2>-->
        `;
        content.innerHTML = '';
        loadHallsContent();
    } else if (action === 'sum') {
        title.innerHTML = `
<!--            <h2 class="action-title-3d" data-text="Cash"></h2>-->
        `;

        const hasSub = await checkSubscription();
        if (!hasSub) {
            content.innerHTML = subBlockHtml();
            return;
        }

        state.currentSumPage = 0;

        content.innerHTML = `
            <div class="sum-menu space-y-2">
                ${renderLastResult(state.lastResult)}
            </div>

            <div id="sumCalculator" class="mt-4"></div>
            <p id="sumError" class="text-red-400 text-xs mt-3 hidden"></p>
            <div id="actionResult" class="mt-4"></div>
        `;

        updateLastResultCard();

        window.showSumCalculator();
    }
}

function formatSumPeriodDate(value) {
    if (!value) return '—';

    const parts = value.split('-');
    if (parts.length !== 3) return value;

    return `${parts[2]}.${parts[1]}.${parts[0]}`;
}

function updateSumPeriodLabel() {
    const start = document.getElementById('dateStart')?.value;
    const end = document.getElementById('dateEnd')?.value;
    const label = document.getElementById('sumPeriodValue');

    if (!label) return;

    if (!start && !end) {
        label.textContent = 'Выберите период';
        return;
    }

    label.textContent = `${formatSumPeriodDate(start)} — ${formatSumPeriodDate(end)}`;
}

window.toggleSumPeriod = function () {
    const content = document.getElementById('sumPeriodContent');
    const toggle = document.getElementById('sumPeriodToggle');
    const arrow = document.getElementById('sumPeriodArrow');

    if (!content || !toggle || !arrow) return;

    const isExpanded = toggle.getAttribute('aria-expanded') === 'true';

    toggle.setAttribute('aria-expanded', String(!isExpanded));
    content.hidden = isExpanded;
    arrow.classList.toggle('expanded', !isExpanded);
};

window.showSumCalculator = function () {
    const calc = document.getElementById('sumCalculator');
    if (!calc) return;

    calc.classList.remove('hidden');

    calc.innerHTML = `
        <div class="flex items-center gap-2 mb-3">
            <h3 class="text-lg font-semibold text-white"></h3>

            <button
                type="button"
                onclick="toggleSumHelp(event)"
                class="sum-help-trigger"
                aria-label="Как пользоваться подсчётом суммы"
                title="Как пользоваться"
                aria-haspopup="dialog"
            >
                ?
            </button>
        </div>

        <div class="apple-card sum-period-card">
            <button
                id="sumPeriodToggle"
                type="button"
                class="sum-period-toggle"
                onclick="toggleSumPeriod()"
                aria-expanded="false"
                aria-controls="sumPeriodContent"
            >
                <span class="sum-period-heading">
                    <span class="sum-period-title">Период расчёта</span>
                    <span id="sumPeriodValue" class="sum-period-value">Загрузка периода...</span>
                </span>

                <svg id="sumPeriodArrow" class="sum-period-arrow" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <polyline points="6 9 12 15 18 9"/>
                </svg>
            </button>

            <div id="sumPeriodContent" class="sum-period-content" hidden>
                <div class="sum-period-fields">
                    <div class="sum-period-field">
                        <label for="dateStart">Дата с</label>
                        <input id="dateStart" type="text" class="flatpickr-input" placeholder="Выберите дату">
                    </div>

                    <div class="sum-period-field">
                        <label for="dateEnd">Дата по</label>
                        <input id="dateEnd" type="text" class="flatpickr-input" placeholder="Выберите дату">
                    </div>
                </div>

                <div class="sum-period-actions">
                    <button onclick="executeSum()" class="apple-save-btn" type="button">
                        Рассчитать
                    </button>

                    <button onclick="saveEarningsStartDate()" class="apple-save-btn" type="button">
                        Сохранить дату начала отчёта
                    </button>
                </div>
            </div>
        </div>
    `;

    flatpickr('#dateStart', {
        locale: 'ru',
        dateFormat: 'Y-m-d',
        maxDate: 'today',
        onChange: updateSumPeriodLabel
    });

    flatpickr('#dateEnd', {
        locale: 'ru',
        dateFormat: 'Y-m-d',
        maxDate: 'today',
        onChange: updateSumPeriodLabel
    });

    document.getElementById('dateStart').addEventListener('change', updateSumPeriodLabel);
    document.getElementById('dateEnd').addEventListener('change', updateSumPeriodLabel);

    const result = document.getElementById('actionResult');

    if (result) {
        const observer = new MutationObserver(() => {
            updateSumPeriodLabel();
        });

        observer.observe(result, {
            childList: true,
            subtree: true
        });
    }

    executeSum();
};

window.showReportForm = function () {
    document.querySelector('.sum-menu')?.classList.add('hidden');
    document.getElementById('actionResult').innerHTML = '';

    import('/js/modules/scheduled-report.js').then(m => {
        const calc = document.getElementById('sumCalculator');
        if (calc) calc.classList.add('hidden');

        document.getElementById('actionResult').innerHTML = `
            <button onclick="backToSumButtons()" class="flex items-center gap-2 text-zinc-400 hover:text-white text-sm mb-4 transition-colors">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="15 18 9 12 15 6"/></svg> Назад
            </button>
        ` + m.renderReportForm();

        flatpickr('#reportDateStart', {locale: 'ru', dateFormat: 'Y-m-d'});
        flatpickr('#reportDateEnd', {locale: 'ru', dateFormat: 'Y-m-d'});
        flatpickr('#reportScheduledDate', {locale: 'ru', dateFormat: 'Y-m-d', minDate: 'today'});
    });
};

window.backToSumButtons = function () {
    document.querySelector('.sum-menu')?.classList.remove('hidden');
    document.getElementById('sumCalculator').classList.remove('hidden');
    document.getElementById('actionResult').innerHTML = '';
};

async function logout() {
    await API.logout();
    window.location.replace('/');
}

function toggleTheme() {
    const html = document.documentElement;
    const current = html.getAttribute('data-theme') || 'dark';
    const next = current === 'dark' ? 'ocean' : 'dark';

    html.setAttribute('data-theme', next);

    fetch('/api/player/me/theme', {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        credentials: 'same-origin',
        body: JSON.stringify({theme: next})
    }).catch(() => {
    });
}

// ============ PUSH ============

const SW_TIMEOUT = 3000;

function swReadyWithTimeout() {
    return Promise.race([navigator.serviceWorker.ready, new Promise((_, rej) => setTimeout(() => rej(new Error('SW timeout')), SW_TIMEOUT))]);
}

async function checkPushStatus() {
    const container = document.getElementById('pushToggleContainer');
    if (!container) return;

    if (!('serviceWorker' in navigator) || !('PushManager' in window)) {
        container.style.display = '';
        return;
    }

    try {
        const reg = await swReadyWithTimeout();

        if (!reg.pushManager) {
            container.style.display = '';
            return;
        }

        const sub = await reg.pushManager.getSubscription();
        container.style.display = sub ? 'none' : '';
    } catch (e) {
        console.warn('Push check:', e.message);
        container.style.display = '';
    }
}

window.checkPushStatus = checkPushStatus;

async function togglePush() {
    const toggle = document.getElementById('pushToggle');
    if (!toggle) return;

    if (toggle.checked) {
        const ok = await enablePushNotifications();

        if (!ok) {
            toggle.checked = false;
        } else {
            document.getElementById('pushToggleContainer')?.remove();
        }
    } else {
        await disablePushNotifications();
    }
}

window.togglePush = togglePush;

async function enablePushNotifications() {
    if (!('serviceWorker' in navigator) || !('PushManager' in window)) {
        alert('Браузер не поддерживает push-уведомления');
        return false;
    }

    if (Notification.permission === 'denied') {
        alert('Уведомления запрещены. Разрешите их в настройках браузера для этого сайта.');
        return false;
    }

    if (Notification.permission !== 'granted') {
        const permission = await Notification.requestPermission();
        if (permission !== 'granted') {
            return false;
        }
    }

    try {
        const reg = await navigator.serviceWorker.register('/sw.js');
        await swReadyWithTimeout();

        const vapidKey = await API.getVapidKey();
        const sub = await reg.pushManager.subscribe({
            userVisibleOnly: true, applicationServerKey: urlB64ToUint8Array(vapidKey)
        });

        const subJson = sub.toJSON();

        await API.subscribePush({
            endpoint: subJson.endpoint, p256dh: subJson.keys.p256dh, auth: subJson.keys.auth
        });

        return true;
    } catch (e) {
        console.error('Push subscribe error:', e);
        return false;
    }
}

async function disablePushNotifications() {
    try {
        const reg = await swReadyWithTimeout();
        const sub = await reg.pushManager.getSubscription();

        if (sub) {
            await sub.unsubscribe();
            await API.unsubscribePush({endpoint: sub.endpoint});
        }
    } catch (e) {
    }
}

function urlB64ToUint8Array(base64String) {
    const padding = '='.repeat((4 - base64String.length % 4) % 4);
    const base64 = (base64String + padding).replace(/-/g, '+').replace(/_/g, '/');
    const rawData = window.atob(base64);
    const outputArray = new Uint8Array(rawData.length);

    for (let i = 0; i < rawData.length; ++i) {
        outputArray[i] = rawData.charCodeAt(i);
    }

    return outputArray;
}

// ============ INIT ============

async function init() {
    try {
        const res = await fetch('/api/player/me', {credentials: 'same-origin'});
        if (!res.ok) throw new Error('Not authenticated');

        const data = await res.json();

        state.playerId = data.id;
        state.playerName = data.name || '';
        state.isAdmin = data.admin || false;

        if (data.admin) {
            document.getElementById('nav-admin')?.classList.remove('hidden');
            document.getElementById('mobile-nav-admin')?.classList.remove('hidden');
        }

        if (data.theme) {
            document.documentElement.setAttribute('data-theme', data.theme);
        }

        if ('serviceWorker' in navigator) {
            try {
                await navigator.serviceWorker.register('/sw.js');
            } catch (e) {
                console.warn('SW register failed:', e);
            }
        }

        await Promise.all([loadDashboardWidgets(), loadTopWeek(null), loadSelectedHalls()]);

        const {initDashboardRouter} = await import('./modules/dashboard-router.js');
        initDashboardRouter();

        checkPushStatus();
    } catch (e) {
        console.error('Init error:', e);
    }
}

// ============ PULL-TO-REFRESH ============

// const ptr = document.getElementById('ptrIndicator');
// let ptrStartX = 0;
// let ptrStartY = 0;
// let ptrTriggered = false;
//
// document.addEventListener('touchstart', e => {
//     if (window.scrollY <= 5) {
//         ptrStartX = e.touches[0].clientX;
//         ptrStartY = e.touches[0].clientY;
//         ptrTriggered = false;
//     }
// }, { passive: true });
//
// document.addEventListener('touchmove', e => {
//     if (ptrTriggered || ptrStartY === 0 || window.scrollY > 5) return;
//
//     const dy = e.touches[0].clientY - ptrStartY;
//     const dx = Math.abs(e.touches[0].clientX - ptrStartX);
//
//     if (dy > 60 && dy > dx) {
//         ptrTriggered = true;
//         ptr.innerHTML = '<span class="spinner-sm"></span> Обновление...';
//         ptr.classList.add('active');
//     }
// }, { passive: true });
//
// document.addEventListener('touchend', () => {
//     if (ptrTriggered) {
//         loadDashboardWidgets();
//         loadTopWeek(state.currentLeague);
//         setTimeout(() => {
//             ptr.innerHTML = '✓ Обновлено';
//             ptr.classList.add('done');
//             setTimeout(() => ptr.classList.remove('active', 'done'), 1200);
//         }, 500);
//     }
//
//     ptrStartX = 0;
//     ptrStartY = 0;
// });

export {init};
