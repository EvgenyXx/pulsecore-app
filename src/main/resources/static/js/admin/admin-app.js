
// js/admin/admin-app.js

import { AdminAPI } from './admin-api.js';
import {
    searchPlayers, selectPlayer, togglePlayerRole, deletePlayerTournaments,
    resyncPlayerTournaments, deletePlayerAccount, updatePlayer, togglePlayerStatus,
    giveSub, giveSubCustom, removeSub, enableSub,
    loadSubscriptionsOverview, refreshSubscriptionsOverview,
    createPlayer
} from './admin-players.js';
import { loadCurrentPrices, updatePrices } from './admin-prices.js';
import { adminCalculate } from './admin-calculate.js';
import { sendBroadcast } from './admin-broadcast.js';
import { loadPageStats } from './admin-stats.js';
import { loadTournaments, toggleTournamentExpand, toggleStatus, saveTournament } from './admin-tournaments.js';
import { loadSchedulerStatus, toggleScheduler } from './admin-scheduler.js';
import { loadLastLogin, loadLastLoginPrev, loadLastLoginNext } from './admin-last-login.js';

window.searchPlayers = searchPlayers;
window.selectPlayer = selectPlayer;
window.togglePlayerRole = togglePlayerRole;
window.deletePlayerTournaments = deletePlayerTournaments;
window.resyncPlayerTournaments = resyncPlayerTournaments;
window.deletePlayerAccount = deletePlayerAccount;
window.updatePlayer = updatePlayer;
window.togglePlayerStatus = togglePlayerStatus;
window.giveSub = giveSub;
window.giveSubCustom = giveSubCustom;
window.removeSub = removeSub;
window.enableSub = enableSub;
window.loadSubscriptionsOverview = loadSubscriptionsOverview;
window.refreshSubscriptionsOverview = refreshSubscriptionsOverview;
window.createPlayer = createPlayer;
window.loadCurrentPrices = loadCurrentPrices;
window.updatePrices = updatePrices;
window.adminCalculate = adminCalculate;
window.sendBroadcast = sendBroadcast;
window.loadPageStats = loadPageStats;
window.loadTournaments = loadTournaments;
window.toggleTournamentExpand = toggleTournamentExpand;
window.toggleStatus = toggleStatus;
window.saveTournament = saveTournament;
window.loadSchedulerStatus = loadSchedulerStatus;
window.toggleScheduler = toggleScheduler;
window.loadLastLogin = loadLastLogin;
window.loadLastLoginPrev = loadLastLoginPrev;
window.loadLastLoginNext = loadLastLoginNext;
window.logout = logout;
window.showSection = showSection;
window.showAdminSection = showAdminSection;
window.toggleAdminSheet = toggleAdminSheet;
window.closeAdminSheet = closeAdminSheet;
window.toggleSubmenu = toggleSubmenu;
window.selectAction = selectAction;
window.openAccordion = openAccordion;
window.toggleAccordion = toggleAccordion;

function getTodayString() {
    const d = new Date();
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
}

function showSection(section) {
    const sections = ['players', 'subscriptions', 'tournaments', 'scheduler', 'stats'];

    sections.forEach(name => {
        document.getElementById(`section-${name}`)
            ?.classList.toggle('hidden', name !== section);
    });

    document.querySelectorAll('.nav-item').forEach(item => {
        item.classList.remove('active');
    });

    const navId = {
        players: 'nav-players',
        calculate: 'nav-players',
        broadcast: 'nav-players',
        'last-login': 'nav-players',
        subscriptions: 'nav-subscriptions',
        'sub-manage': 'nav-subscriptions',
        prices: 'nav-subscriptions',
        tournaments: 'nav-tournaments',
        scheduler: 'nav-tournaments',
        stats: 'nav-stats'
    }[section];

    if (navId) {
        document.getElementById(navId)?.classList.add('active');
    }

    if (section === 'tournaments') {
        const dateInput = document.getElementById('tournamentDateInput');
        const today = getTodayString();

        if (dateInput && !dateInput.value) {
            dateInput.value = today;
        }

        loadTournaments(dateInput?.value || today);
    }

    if (section === 'scheduler') {
        loadSchedulerStatus();
    }

    if (section === 'stats') {
        loadPageStats();
    }
}

function showAdminSection(tabId) {
    const sections = ['players', 'subscriptions', 'tournaments', 'scheduler', 'stats'];

    sections.forEach(name => {
        document.getElementById(`section-${name}`)
            ?.classList.toggle('hidden', name !== tabId);
    });

    document.querySelectorAll('.nav-item').forEach(item => {
        item.classList.remove('active');
    });

    const navId = {
        players: 'nav-players',
        subscriptions: 'nav-subscriptions',
        tournaments: 'nav-tournaments',
        scheduler: 'nav-tournaments',
        stats: 'nav-stats'
    }[tabId];

    if (navId) {
        document.getElementById(navId)?.classList.add('active');
    }

    if (tabId === 'players') {
        openAccordion('acc-players');
    }

    if (tabId === 'tournaments') {
        const subT = document.getElementById('sub-tournaments');
        const subS = document.getElementById('sub-scheduler');

        if (subT) subT.style.display = 'none';
        if (subS) subS.style.display = 'block';

        const seg = document.getElementById('seg-tournaments');

        if (seg) {
            seg.querySelectorAll('.segmented-btn').forEach(button => {
                button.classList.remove('active');
            });

            seg.querySelector('[data-sub="scheduler"]')
                ?.classList.add('active');
        }

        loadSchedulerStatus();
    }

    if (tabId === 'subscriptions') {
        loadCurrentPrices();
    }

    if (tabId === 'stats') {
        loadPageStats();
    }

    window.scrollTo({ top: 0, behavior: 'smooth' });
}

function toggleAdminSheet() {}

function closeAdminSheet() {}

function toggleSubmenu(id) {
    const sub = document.getElementById(id);
    if (!sub) return;

    document.querySelectorAll('.sheet-accordion-body').forEach(body => {
        if (body.id !== id && body.id.startsWith('submenu-mobile')) {
            body.style.display = 'none';

            const otherArrow = document.getElementById(`arrow-${body.id}`);
            if (otherArrow) {
                otherArrow.style.transform = 'rotate(0deg)';
            }
        }
    });

    const isHidden = sub.style.display === 'none' || sub.style.display === '';
    sub.style.display = isHidden ? 'flex' : 'none';

    const arrow = document.getElementById(`arrow-${id}`);

    if (arrow) {
        arrow.style.transform = isHidden ? 'rotate(180deg)' : 'rotate(0deg)';
    }
}

function selectAction(section, accordionId, btn) {
    showSection(section);

    if (accordionId) {
        openAccordion(accordionId);
    }

    document.querySelectorAll('.submenu-btn').forEach(button => {
        button.classList.remove('active');
    });

    if (btn) {
        btn.classList.add('active');
    }

    closeAdminSheet();
}

function openAccordion(id) {
    document.querySelectorAll('.sheet-accordion').forEach(accordion => {
        if (!accordion.closest('.period-sheet')) {
            accordion.style.display = 'none';
        }
    });

    const wrapper = document.getElementById(id)?.closest('.sheet-accordion');

    if (wrapper) {
        wrapper.style.display = '';
    }

    const body = document.getElementById(id);

    if (body) {
        body.style.display = 'block';
    }

    const arrow = document.getElementById(`arrow-${id}`);

    if (arrow) {
        arrow.style.transform = 'rotate(180deg)';
    }

    if (id === 'acc-last-login') {
        loadLastLogin(0);
    }

    if (id === 'acc-subs-overview') {
        loadSubscriptionsOverview();
    }
}

function toggleAccordion(id) {
    const body = document.getElementById(id);
    const arrow = document.getElementById(`arrow-${id}`);

    if (!body) return;

    document.querySelectorAll('.sheet-accordion-body').forEach(item => {
        if (item.id !== id) {
            item.style.display = 'none';
        }
    });

    body.style.display =
        body.style.display === 'none' || body.style.display === ''
            ? 'block'
            : 'none';

    if (arrow) {
        arrow.style.transform =
            body.style.display === 'block'
                ? 'rotate(180deg)'
                : 'rotate(0deg)';
    }

    if (id === 'acc-last-login' && body.style.display === 'block') {
        loadLastLogin(0);
    }

    if (id === 'acc-subs-overview' && body.style.display === 'block') {
        loadSubscriptionsOverview();
    }
}

async function logout() {
    await AdminAPI.logout();
    window.location.replace('/');
}

async function init() {
    try {
        const user = await AdminAPI.getMe();

        if (!user || !user.admin) {
            window.location.href = '/dashboard';
            return;
        }
    } catch (e) {
        window.location.href = '/';
        return;
    }

    showAdminSection('players');
}

document.addEventListener('DOMContentLoaded', init);
