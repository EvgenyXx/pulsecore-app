// js/compare/salary-card.js

function formatMoney(amount) {
    if (amount == null) return '0 ₽';
    return Number(amount).toLocaleString('ru-RU', { maximumFractionDigits: 0 }) + ' ₽';
}

function formatMoneyNoSign(amount) {
    if (amount == null) return '0';
    return Number(amount).toLocaleString('ru-RU', { maximumFractionDigits: 0 });
}

function formatPercent(val) {
    return val != null ? Number(val).toFixed(1) + '%' : '0%';
}

function formatSignedMoney(amount) {
    if (amount == null) return '0 ₽';
    const num = Number(amount);
    const sign = num > 0 ? '+' : (num < 0 ? '-' : '');
    return sign + Math.abs(num).toLocaleString('ru-RU', { maximumFractionDigits: 0 }) + ' ₽';
}

function renderPlacesColumn(p1, p2) {
    const rows = [
        { cls: 'place-first',  a: p1.firstPlaces ?? 0,  b: p2.firstPlaces ?? 0 },
        { cls: 'place-second', a: p1.secondPlaces ?? 0, b: p2.secondPlaces ?? 0 },
        { cls: 'place-third',  a: p1.thirdPlaces ?? 0,  b: p2.thirdPlaces ?? 0 },
        { cls: 'place-fourth', a: p1.fourthPlaces ?? 0, b: p2.fourthPlaces ?? 0 },
    ];

    return `
        <div style="
            display: flex;
            flex-direction: column;
            gap: 10px;
            width: 100%;
        ">
            ${rows.map(r => `
                <div style="
                    display: grid;
                    grid-template-columns: 1fr auto 1fr;
                    align-items: center;
                    gap: 0;
                    width: 100%;
                ">
                    <div style="
                        text-align: left;
                        padding-left: 6px;
                        font-size: 16px;
                        font-weight: 750;
                        color: #fff;
                        font-variant-numeric: tabular-nums;
                    ">
                        ${r.a}
                    </div>

                    <div class="rd-place-item ${r.cls}" style="
                        display: flex;
                        align-items: center;
                        justify-content: center;
                        width: 38px;
                        height: 38px;
                        padding: 2px;
                        min-height: 0;
                        border-radius: 9px;
                    ">
                        <span class="rd-place-number" style="
                            width: 24px;
                            height: 28px;
                        "></span>
                    </div>

                    <div style="
                        text-align: right;
                        padding-right: 6px;
                        font-size: 16px;
                        font-weight: 750;
                        color: #fff;
                        font-variant-numeric: tabular-nums;
                    ">
                        ${r.b}
                    </div>
                </div>
            `).join('')}
        </div>
    `;
}

window.toggleMethodologySheet = function() {
    const overlay = document.getElementById('methodologySheetOverlay');
    if (overlay) {
        overlay.classList.toggle('open');
    }
};

export function renderSalaryH2HCard(data) {
    if (!data || !data.player1 || !data.player2) {
        return `<div class="h2h-card p-6 text-center"><p class="text-zinc-400 text-sm">Нет данных для сравнения</p></div>`;
    }

    const { player1: p1, player2: p2 } = data;

    const p1MoreMoney = (p1.amountDiff ?? 0) > 0;
    const p2MoreMoney = (p2.amountDiff ?? 0) > 0;

    return `
        <div class="h2h-card salary-mode" style="height: auto; padding: 12px 12px 16px 12px;">
            
            <!-- СТЕКЛЯННАЯ ШАПКА -->
            <div class="h2h-glass-header" style="margin-bottom: 12px; padding: 16px; border-radius: 16px;">
                <div class="h2h-players" style="margin-bottom: 0; align-items: flex-start; gap: 8px;">
                    
                    <div class="h2h-player" style="text-align: left; min-width: 0; flex: 1; display: flex; flex-direction: column; align-items: flex-start;">
                        <p class="h2h-player-name" style="color: #ffffff; font-size: 16px; font-weight: 600; margin-bottom: 4px; line-height: 1.2; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; width: 100%;">${p1.name}</p>
                        <div><span class="h2h-league-badge">Лига ${p1.league || '?'}</span></div>
                        
                        <p class="h2h-player-wins" style="font-size: 1.4rem; font-weight: 800; color: #fff; line-height: 1.1; margin-top: 8px; white-space: nowrap; text-shadow: 0 0 15px rgba(255,255,255,0.4);">
                            ${formatMoneyNoSign(p1.totalAmount)}
                        </p>
                        
                        <div class="h2h-diff-badge ${p1MoreMoney ? 'win' : 'lose'}">
                            ${formatSignedMoney(p1.amountDiff)}
                        </div>
                    </div>

                    <div class="h2h-vs" style="margin-top: 44px; flex-shrink: 0; width: 30px; display: flex; justify-content: center;">
                        <span class="h2h-vs-text" style="font-size: 1.1rem; color: #a1a1aa; opacity: 0.4; font-weight: 900; font-style: italic;">VS</span>
                    </div>

                    <div class="h2h-player" style="text-align: right; min-width: 0; flex: 1; display: flex; flex-direction: column; align-items: flex-end;">
                        <p class="h2h-player-name" style="color: #ffffff; font-size: 16px; font-weight: 600; margin-bottom: 4px; line-height: 1.2; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; width: 100%;">${p2.name}</p>
                        <div><span class="h2h-league-badge">Лига ${p2.league || '?'}</span></div>
                        
                        <p class="h2h-player-wins" style="font-size: 1.4rem; font-weight: 800; color: #fff; line-height: 1.1; margin-top: 8px; white-space: nowrap; text-shadow: 0 0 15px rgba(255,255,255,0.4);">
                            ${formatMoneyNoSign(p2.totalAmount)}
                        </p>
                        
                        <div class="h2h-diff-badge ${p2MoreMoney ? 'win' : 'lose'}">
                            ${formatSignedMoney(p2.amountDiff)}
                        </div>
                    </div>
                </div>
            </div>

            <!-- ТАБЛИЦА МЕТРИК -->
            <div class="h2h-glass-table" style="margin-bottom: 12px; padding: 4px 16px; border-radius: 16px;">
                <div class="salary-metrics-table" style="margin-bottom: 0;">
                    <div class="salary-metric-row" style="border-bottom: 1px solid rgba(255,255,255,0.06);">
                        <span class="salary-val">${p1.tournamentsCount}</span>
                        <span class="salary-label">Сыграно турниров</span>
                        <span class="salary-val">${p2.tournamentsCount}</span>
                    </div>
                    <div class="salary-metric-row" style="border-bottom: 1px solid rgba(255,255,255,0.06);">
                        <span class="salary-val">${formatMoney(p1.avgAmount)}</span>
                        <span class="salary-label">Средний чек</span>
                        <span class="salary-val">${formatMoney(p2.avgAmount)}</span>
                    </div>
                    <div class="salary-metric-row" style="border-bottom: none;">
                        <span class="salary-val">${formatPercent(p1.winratePercent)}</span>
                        <span class="salary-label">Процент побед</span>
                        <span class="salary-val">${formatPercent(p2.winratePercent)}</span>
                    </div>
                </div>
            </div>

            <!-- МЕСТА -->
            <div class="h2h-glass-table" style="margin-bottom: 0; padding: 12px 14px; border-radius: 16px;">
                <div class="rd-places" style="padding: 0; border-top: none;">
                    ${renderPlacesColumn(p1, p2)}
                </div>
            </div>
        </div>
    `;
}