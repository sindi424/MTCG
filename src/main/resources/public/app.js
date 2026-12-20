// Simple frontend for the MTCG server, no framework, just fetch + DOM.

let currentPlayer = localStorage.getItem('player');
let selectedForDeck = new Set();

const $ = (id) => document.getElementById(id);

function escapeHtml(text) {
    return String(text).replace(/[&<>"']/g, c => ({
        '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
    }[c]));
}

async function api(method, path, body) {
    const headers = {'Content-Type': 'application/json'};
    if (currentPlayer) {
        headers['Authorization'] = `Bearer ${currentPlayer}-mtcgToken`;
    }
    const res = await fetch(path, {
        method,
        headers,
        body: body === undefined ? undefined : JSON.stringify(body)
    });
    const data = await res.json().catch(() => null);
    if (!res.ok) {
        throw new Error(data && data.error ? data.error : `Request failed (${res.status})`);
    }
    return data;
}

function showMessage(text, type = 'info') {
    const box = $('message');
    box.textContent = text;
    box.className = type;
    clearTimeout(showMessage.timer);
    showMessage.timer = setTimeout(() => box.className = '', 4000);
}

// wraps a click handler so errors from the server end up in the message box
function handle(fn) {
    return async (event) => {
        if (event) event.preventDefault();
        try {
            await fn(event);
        } catch (e) {
            showMessage(e.message, 'error');
        }
    };
}

function cardHtml(card, extraClass = '', badge = '') {
    return `
        <div class="card ${card.element} ${extraClass}" data-id="${escapeHtml(card.id)}">
            ${badge ? `<span class="badge">${badge}</span>` : ''}
            <div class="name">${escapeHtml(card.name)}</div>
            <div class="type">${card.element} ${card.type}</div>
            <div class="damage">${card.damage}</div>
        </div>`;
}

function renderCards(container, cards, emptyText) {
    container.innerHTML = cards.length
        ? cards.map(c => cardHtml(c)).join('')
        : `<p class="empty">${emptyText}</p>`;
}

/* ---------- players ---------- */

async function loadPlayers() {
    const users = await api('GET', '/users');

    if (!users.some(u => u.username === currentPlayer)) {
        currentPlayer = users.length ? users[0].username : null;
    }

    $('player-select').innerHTML = users.length
        ? users.map(u => `<option ${u.username === currentPlayer ? 'selected' : ''}>${escapeHtml(u.username)}</option>`).join('')
        : '<option disabled selected>no players yet</option>';

    const others = users.filter(u => u.username !== currentPlayer);
    const lastOpponent = $('opponent-select').value;
    $('opponent-select').innerHTML = others.length
        ? others.map(u => `<option ${u.username === lastOpponent ? 'selected' : ''}>${escapeHtml(u.username)}</option>`).join('')
        : '<option disabled selected>add another player first</option>';

    const me = users.find(u => u.username === currentPlayer);
    $('player-info').textContent = me ? `${me.coins} coins · Elo ${me.elo}` : '';

    renderScoreboard(users);
}

function selectPlayer(name) {
    currentPlayer = name;
    localStorage.setItem('player', name);
    selectedForDeck.clear();
    refresh();
}

/* ---------- collection & deck ---------- */

async function loadCollection() {
    if (!currentPlayer) {
        renderCards($('deck'), [], 'Add a player to start.');
        renderCards($('cards'), [], '');
        return;
    }

    const [cards, deals] = await Promise.all([api('GET', '/cards'), api('GET', '/tradings')]);
    const offered = new Set(deals.map(d => d.card.id));
    const deck = cards.filter(c => c.inDeck);

    renderCards($('deck'), deck, 'No deck yet. Pick 4 cards below.');

    if (selectedForDeck.size === 0) {
        deck.forEach(c => selectedForDeck.add(c.id));
    }

    $('cards').innerHTML = cards.length
        ? cards.map(c => cardHtml(c,
            'clickable' + (selectedForDeck.has(c.id) ? ' selected' : ''),
            offered.has(c.id) ? '⇄' : (c.inDeck ? '★' : ''))).join('')
        : '<p class="empty">No cards yet, go buy a package in the shop.</p>';

    // cards for the trading form: not in deck and not offered already
    const tradeable = cards.filter(c => !c.inDeck && !offered.has(c.id));
    $('deal-card').innerHTML = tradeable.length
        ? tradeable.map(c => `<option value="${escapeHtml(c.id)}">${escapeHtml(c.name)} (${c.damage})</option>`).join('')
        : '<option disabled selected>no tradeable cards</option>';

    updateDeckButton();
}

function updateDeckButton() {
    const button = $('save-deck');
    button.textContent = `Save deck (${selectedForDeck.size}/4)`;
    button.disabled = selectedForDeck.size !== 4;
}

$('cards').addEventListener('click', (event) => {
    const card = event.target.closest('.card');
    if (!card) return;

    const id = card.dataset.id;
    if (selectedForDeck.has(id)) {
        selectedForDeck.delete(id);
        card.classList.remove('selected');
    } else if (selectedForDeck.size < 4) {
        selectedForDeck.add(id);
        card.classList.add('selected');
    }
    updateDeckButton();
});

$('save-deck').addEventListener('click', handle(async () => {
    await api('PUT', '/deck', [...selectedForDeck]);
    showMessage('Deck saved');
    await loadCollection();
}));

/* ---------- shop ---------- */

async function loadShop() {
    const info = await api('GET', '/packages');
    $('package-count').textContent = info.available;
}

$('create-package').addEventListener('click', handle(async () => {
    await api('POST', '/packages');
    showMessage('New package added to the shop');
    await loadShop();
}));

$('buy-package').addEventListener('click', handle(async () => {
    const cards = await api('POST', '/transactions/packages');
    $('opened-title').hidden = false;
    renderCards($('opened'), cards, '');
    showMessage('Package bought!');
    await Promise.all([loadShop(), loadPlayers(), loadCollection()]);
}));

/* ---------- battle ---------- */

function battleHtml(battle) {
    const opponent = battle.player1 === currentPlayer ? battle.player2 : battle.player1;
    let outcome = '<span>Draw</span>';
    if (battle.winner === currentPlayer) outcome = '<span class="win">Won</span>';
    else if (battle.winner) outcome = '<span class="loss">Lost</span>';
    return `${outcome} vs ${escapeHtml(opponent)} (${battle.rounds} rounds)`;
}

async function loadHistory() {
    if (!currentPlayer) return;
    const battles = await api('GET', '/battles');
    $('history').innerHTML = battles.length
        ? battles.map(b => `<li>${battleHtml(b)}</li>`).join('')
        : '<li class="empty">No battles yet</li>';
}

$('fight').addEventListener('click', handle(async () => {
    const opponent = $('opponent-select').value;
    const result = await api('POST', '/battles', {opponent});

    $('battle-result').innerHTML = `
        <h3>${battleHtml(result)}</h3>
        <div class="log">${result.log.map(escapeHtml).join('\n')}</div>`;

    await Promise.all([loadPlayers(), loadHistory()]);
}));

/* ---------- trading ---------- */

async function loadDeals() {
    if (!currentPlayer) return;
    const deals = await api('GET', '/tradings');

    $('deals').innerHTML = deals.length ? deals.map(d => {
        const mine = d.owner === currentPlayer;
        const action = mine
            ? `<button data-delete="${escapeHtml(d.id)}">Remove</button>`
            : `<button data-trade="${escapeHtml(d.id)}">Trade</button>`;
        return `<tr>
            <td>${escapeHtml(d.owner)}${mine ? ' (you)' : ''}</td>
            <td>${escapeHtml(d.card.name)} (${d.card.damage})</td>
            <td>${d.requiredType.toLowerCase()}, min ${d.minimumDamage} dmg</td>
            <td>${action}</td>
        </tr>`;
    }).join('') : '<tr><td colspan="4" class="empty">No deals right now</td></tr>';
}

$('deals').addEventListener('click', handle(async (event) => {
    const button = event.target.closest('button');
    if (!button) return;

    if (button.dataset.delete) {
        await api('DELETE', `/tradings/${button.dataset.delete}`);
        showMessage('Deal removed');
    } else if (button.dataset.trade) {
        const options = [...$('deal-card').options].filter(o => !o.disabled);
        if (!options.length) throw new Error('You have no card you could give');

        const list = options.map((o, i) => `${i + 1}: ${o.textContent}`).join('\n');
        const choice = prompt(`Which card do you give?\n${list}`, '1');
        if (choice === null) return;
        const picked = options[Number(choice) - 1];
        if (!picked) throw new Error('Invalid choice');

        await api('POST', `/tradings/${button.dataset.trade}`, picked.value);
        showMessage('Trade done!');
    }
    await Promise.all([loadDeals(), loadCollection()]);
}));

$('deal-form').addEventListener('submit', handle(async () => {
    await api('POST', '/tradings', {
        cardToTrade: $('deal-card').value,
        type: $('deal-type').value,
        minimumDamage: Number($('deal-damage').value)
    });
    showMessage('Deal created');
    await Promise.all([loadDeals(), loadCollection()]);
}));

/* ---------- scoreboard ---------- */

function renderScoreboard(users) {
    $('scores').innerHTML = users.map((u, i) => `
        <tr${u.username === currentPlayer ? ' style="font-weight:bold"' : ''}>
            <td>${i + 1}</td>
            <td>${escapeHtml(u.username)}</td>
            <td>${u.elo}</td>
            <td>${u.wins}</td>
            <td>${u.losses}</td>
            <td>${u.draws}</td>
            <td>${u.coins}</td>
        </tr>`).join('');
}

/* ---------- setup ---------- */

$('player-select').addEventListener('change', (e) => selectPlayer(e.target.value));

$('new-player-form').addEventListener('submit', handle(async () => {
    const name = $('new-player-name').value.trim();
    const user = await api('POST', '/users', {username: name});
    $('new-player-name').value = '';
    showMessage(`Welcome ${user.username}! You start with ${user.coins} coins.`);
    selectPlayer(user.username);
}));

document.querySelectorAll('nav button').forEach(button => {
    button.addEventListener('click', () => {
        document.querySelectorAll('nav button, .tab').forEach(el => el.classList.remove('active'));
        button.classList.add('active');
        $(button.dataset.tab).classList.add('active');
    });
});

async function refresh() {
    try {
        await loadPlayers();
        await Promise.all([loadCollection(), loadShop(), loadHistory(), loadDeals()]);
    } catch (e) {
        showMessage(e.message, 'error');
    }
}

refresh();
