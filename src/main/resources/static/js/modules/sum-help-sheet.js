
const OVERLAY_ID = 'sumHelpOverlay';
const OPEN_CLASS = 'is-open';
const BODY_LOCK_CLASS = 'sum-help-open';

let previousActiveElement = null;

function createSheet() {
    const overlay = document.createElement('div');

    overlay.id = OVERLAY_ID;
    overlay.className = 'sum-help-overlay';

    overlay.innerHTML = `
        <div class="sum-help-backdrop" data-sum-help-close></div>

        <section
            class="sum-help-sheet"
            role="dialog"
            aria-modal="true"
            aria-labelledby="sumHelpTitle"
            tabindex="-1"
        >
            <div class="sum-help-handle" aria-hidden="true">
                <span></span>
            </div>

            <header class="sum-help-header">
                <h3 id="sumHelpTitle">Как пользоваться</h3>

                <button
                    type="button"
                    class="sum-help-close"
                    aria-label="Закрыть"
                    data-sum-help-close
                >
                    &times;
                </button>
            </header>

            <div class="sum-help-body">
                <p>
                    <strong>1. Выберите начальную дату</strong><br>
                    Укажите дату, с которой хотите считать свой заработок.
                    При открытии подсчёта суммы вы сразу увидите все результаты
                    с этой даты по сегодняшний день.
                </p>

                <p>
                    <strong>2. Хотите посмотреть заработок за другой период?</strong><br>
                    Выберите даты «Дата с» и «Дата по» и нажмите
                    «Рассчитать». Вы увидите заработок за выбранный период.
                    Сохранённая начальная дата при этом не изменится.
                </p>

                <p>
                    <strong>3. Хотите изменить начальную дату?</strong><br>
                    Выберите новую дату и нажмите
                    «Сохранить дату начала отчёта».
                    При следующих открытиях подсчёта суммы результаты
                    будут отображаться уже с новой даты по сегодняшний день.
                </p>

                <p>
                    <strong>Важно:</strong> кнопка «Рассчитать» не сохраняет
                    новую начальную дату. Для этого используйте кнопку
                    «Сохранить дату начала отчёта».
                </p>
            </div>
        </section>
    `;

    overlay.addEventListener('click', handleOverlayClick);

    return overlay;
}

function handleOverlayClick(event) {
    if (event.target.closest('[data-sum-help-close]')) {
        closeSumHelp();
    }
}

function handleKeydown(event) {
    if (event.key === 'Escape') {
        closeSumHelp();
    }
}

function openSumHelp() {
    let overlay = document.getElementById(OVERLAY_ID);

    if (!overlay) {
        overlay = createSheet();
        document.body.append(overlay);
    }

    previousActiveElement = document.activeElement;

    document.body.classList.add(BODY_LOCK_CLASS);
    document.addEventListener('keydown', handleKeydown);

    requestAnimationFrame(() => {
        overlay.classList.add(OPEN_CLASS);

        overlay.querySelector('.sum-help-close')?.focus();
    });
}

function closeSumHelp() {
    const overlay = document.getElementById(OVERLAY_ID);

    if (!overlay || !overlay.classList.contains(OPEN_CLASS)) {
        return;
    }

    overlay.classList.remove(OPEN_CLASS);
    document.body.classList.remove(BODY_LOCK_CLASS);
    document.removeEventListener('keydown', handleKeydown);

    if (previousActiveElement instanceof HTMLElement) {
        previousActiveElement.focus();
    }

    previousActiveElement = null;
}

export function toggleSumHelp(event) {
    event?.stopPropagation();

    const overlay = document.getElementById(OVERLAY_ID);

    if (overlay?.classList.contains(OPEN_CLASS)) {
        closeSumHelp();
        return;
    }

    openSumHelp();
}
