const roomCode = sessionStorage.getItem('roomCode');
const currentUsername = "SPECTATOR";

document.getElementById('headerRoomCode').innerText = roomCode;
document.getElementById('headerPlayerName').innerText = currentUsername;

let gameState = null;

function renderStageBadge(state) {
    const stageBadge = document.getElementById('stageBadge');
    if (!stageBadge) return;

    const stage = state?.stage || 'MAIN_PHASE';
    stageBadge.textContent = stage;

    if (stage === 'VOTING') {
        stageBadge.className = 'text-[10px] px-2 py-0.5 rounded border font-bold tracking-wider bg-rose-500/20 text-rose-300 border-rose-500/60 animate-pulse';
    } else {
        stageBadge.className = 'text-[10px] px-2 py-0.5 rounded border font-bold tracking-wider bg-emerald-500/10 text-emerald-400 border-emerald-500/30';
    }
}

function renderVotesBadgeHtml(player, state) {
    const voters = Array.isArray(player?.votesFromPlayers) ? player.votesFromPlayers : [];
    const voteCount = voters.length;
    const isVoting = state?.stage === 'VOTING';

    if (!isVoting && voteCount === 0) {
        return '';
    }

    const circlesHtml = voters.map(voterSlot => {
        const voterPlayer = state?.players?.[voterSlot - 1];
        const voterName = voterPlayer ? voterPlayer.nickname : `Slot #${voterSlot}`;
        return `
                <span title="Vote from ${voterName} (Slot #${voterSlot})"
                      class="inline-flex items-center justify-center w-5 h-5 rounded-full text-[10px] font-bold bg-rose-500/25 text-rose-200 border border-rose-400/80 shadow-[0_0_8px_rgba(244,63,94,0.35)]">
                    ${voterSlot}
                </span>
            `;
    }).join('');

    return `
            <div class="mt-1.5 pt-1.5 border-t border-slate-800/90 flex items-center justify-between gap-1.5">
                <div class="flex items-center flex-wrap gap-1 min-h-[20px]">
                    ${circlesHtml || `<span class="text-[10px] text-slate-500 italic">No votes</span>`}
                </div>
                <span class="text-[10px] font-bold px-1.5 py-0.5 rounded bg-rose-950/80 text-rose-300 border border-rose-500/40 shrink-0">
                    ${voteCount}V
                </span>
            </div>
        `;
}

function renderGameState(state) {
    if (!state) return;

    renderStageBadge(state);

    if (state.catastropheDescription) {
        document.querySelector('.grid.grid-cols-1.sm\\:grid-cols-3 > div:nth-child(1) p').innerText = state.catastropheDescription;
    }
    if (state.bunkerDescription) {
        document.querySelector('.grid.grid-cols-1.sm\\:grid-cols-3 > div:nth-child(2) p').innerText = state.bunkerDescription;
    }
    if (state.bunkerInventory) {
        document.querySelector('.grid.grid-cols-1.sm\\:grid-cols-3 > div:nth-child(3) p').innerText = state.bunkerInventory;
    }

    const grid = document.getElementById('playersGrid');
    if (!grid) return;
    grid.innerHTML = '';

    const players = state.players || [];

    for (let i = 0; i < 12; i++) {
        const slotNumber = i + 1; // Порядковый номер карточки (1-12)
        const player = players[i] || null;
        const isOccupied = !!player;
        const nickname = player ? player.nickname : `SLOT #${slotNumber}`;
        const isMe = player && player.nickname === currentUsername;
        const isAlive = player ? player.isAlive : true;

        const renderTraitItem = (traitObj, fallbackName) => {
            if (!isOccupied || !traitObj) {
                return `<div class="text-slate-600 italic text-xs py-1 truncate">${fallbackName}</div>`;
            }

            if (!isMe && !traitObj.isOpen) {
                return `<div class="text-slate-600 italic text-xs py-1 truncate">???</div>`;
            }

            if (isMe) {
                const isOpenToAll = traitObj.isOpen;
                const statusBadge = isOpenToAll
                    ? `<span class="text-[9px] text-emerald-400 font-normal shrink-0 ml-1" title="Видно всем"><i class="fa-solid fa-eye"></i></span>`
                    : `<span class="text-[9px] text-amber-500 font-normal shrink-0 ml-1" title="Видно только вам"><i class="fa-solid fa-lock"></i></span>`;

                return `
                    <div class="flex items-start justify-between text-white text-xs py-1" title="${traitObj.value}">
                        <span class="break-words leading-tight">${traitObj.value}</span>
                        ${statusBadge}
                    </div>
                `;
            }

            return `<div class="text-white font-medium text-xs py-1 break-words leading-tight" title="${traitObj.value}">${traitObj.value}</div>`;
        };

        const renderHealthWithScore = (healthObj, scoreObj) => {
            if (!isOccupied) {
                return `<div class="text-slate-600 italic text-xs py-1 truncate">Health</div>`;
            }

            const canShowHealth = Boolean(healthObj) && (isMe || Boolean(healthObj.isOpen));
            const canShowScore = Boolean(scoreObj)
                && scoreObj.value !== undefined
                && scoreObj.value !== null
                && String(scoreObj.value) !== ''
                && (isMe || Boolean(scoreObj.isOpen));

            const healthTextHtml = canShowHealth
                ? `<span class="text-white ${isMe ? '' : 'font-medium'} break-words leading-tight" title="${healthObj.value}">${healthObj.value}</span>`
                : `<span class="text-slate-600 italic leading-tight">???</span>`;

            const scoreText = canShowScore ? `${scoreObj.value}%` : '';
            const scoreBadgeHtml = canShowScore
                ? `<span class="text-[11px] font-bold text-rose-400 bg-rose-950/60 border border-rose-500/40 px-1.5 py-0.2 rounded shrink-0 ml-1" title="Disease severity: ${scoreText}">${scoreText}</span>`
                : '';

            const combinedTitle = [
                canShowHealth ? healthObj.value : null,
                canShowScore ? `Health score: ${scoreText}` : null
            ].filter(Boolean).join(' — ');

            return `
                <div class="flex items-start justify-between gap-1 text-xs py-1" title="${combinedTitle}">
                    <div class="flex items-baseline flex-wrap gap-1 min-w-0">
                        ${healthTextHtml}
                        ${scoreBadgeHtml}
                    </div>
                </div>
            `;
        };

        const getHeaderTraitValue = (traitObj, fallback) => {
            if (!isOccupied || !traitObj) return fallback;
            if (!isMe && !traitObj.isOpen) return `???`;
            return traitObj.value;
        };

        const sexVal = getHeaderTraitValue(player ? player.sex : null, 'Gender');
        const ageVal = getHeaderTraitValue(player ? player.age : null, 'Age');
        const bioVal = getHeaderTraitValue(player ? player.biology : null, 'Biology');

        const card = document.createElement('div');
        card.className = `relative overflow-hidden bg-slate-900/95 border rounded p-2.5 flex flex-col justify-between ${
            isOccupied
                ? (isAlive
                    ? (isMe ? 'border-amber-500 shadow-[0_0_15px_rgba(245,158,11,0.2)]' : 'border-emerald-500/70')
                    : 'border-rose-900/60 opacity-60 bg-rose-950/20')
                : 'border-slate-800/80 opacity-40'
        }`;

        const exiledStampHtml = (!isAlive && isOccupied) ? `
            <div class="absolute inset-0 flex items-center justify-center z-10 pointer-events-none">
                <div class="border-4 border-rose-500/80 text-rose-500 font-black text-xl sm:text-2xl px-3 py-1 uppercase tracking-widest rotate-[-12deg] shadow-[0_0_15px_rgba(244,63,94,0.3)] bg-slate-950/80 backdrop-blur-[1px]">
                    EXILED
                </div>
            </div>
        ` : '';

        const traits = player ? player : {};
        const votesHtml = isOccupied ? renderVotesBadgeHtml(player, state) : '';

        card.innerHTML = `
            ${exiledStampHtml}
            <div class="border-b border-slate-800 pb-1.5 mb-1.5 shrink-0">
                <div class="flex items-center justify-between gap-1">
                    <div class="flex items-center space-x-1.5 min-w-0">
                        <span class="text-[10px] font-bold font-mono px-1.5 py-0.5 rounded border shrink-0 ${
            isMe
                ? 'bg-amber-500/20 text-amber-400 border-amber-500/40'
                : (isOccupied ? 'bg-emerald-500/20 text-emerald-400 border-emerald-500/40' : 'bg-slate-800 text-slate-500 border-slate-700')
        }">
                            ${slotNumber}
                        </span>
                        <span class="text-xs sm:text-sm font-bold ${isOccupied ? (isAlive ? (isMe ? 'text-amber-400' : 'text-white') : 'text-rose-400 line-through') : 'text-slate-600'} truncate">
                            ${nickname} ${isMe ? '(YOU)' : ''}
                        </span>
                    </div>
                    <span class="text-[9px] px-1.5 py-0.5 rounded uppercase font-semibold shrink-0 ${
            isOccupied
                ? (isAlive ? 'bg-emerald-500/20 text-emerald-300 border border-emerald-500/30' : 'bg-rose-500/20 text-rose-300 border border-rose-500/30')
                : 'text-slate-600'
        }">
                        ${isOccupied ? (isAlive ? 'Alive' : 'Dead') : 'Empty'}
                    </span>
                </div>
                ${isOccupied ? `
                <div class="flex items-center flex-wrap gap-1.5 mt-1 text-[11px] text-slate-300 font-mono">
                    <span class="bg-slate-950 px-1.5 py-0.5 rounded border border-slate-800"><i class="fa-solid fa-venus-mars mr-1 text-emerald-500"></i>${sexVal}</span>
                    <span class="bg-slate-950 px-1.5 py-0.5 rounded border border-slate-800"><i class="fa-solid fa-cake-candles mr-1 text-emerald-500"></i>${ageVal} yrs</span>
                    <span class="bg-slate-950 px-1.5 py-0.5 rounded border border-slate-800"><i class="fa-solid fa-dna mr-1 text-emerald-500"></i>${bioVal}</span>
                </div>
                ${votesHtml}` : ''}
            </div>

            <div class="grid grid-cols-2 gap-2 text-xs flex-1">
                <div class="flex flex-col bg-slate-950/80 p-2 rounded border border-slate-800 justify-between space-y-1">
                    ${renderTraitItem(traits.profession, 'Profession')}
                    ${renderHealthWithScore(traits.health, traits.healthScore)}
                    ${renderTraitItem(traits.hobby, 'Hobby')}
                    ${renderTraitItem(traits.phobia, 'Phobia')}
                </div>

                <div class="flex flex-col bg-slate-950/80 p-2 rounded border border-slate-800 justify-between space-y-1">
                    ${renderTraitItem(traits.baggage, 'Baggage')}
                    ${renderTraitItem(traits.factOne, 'Fact 1')}
                    ${renderTraitItem(traits.factTwo, 'Fact 2')}
                </div>
            </div>
        `;
        grid.appendChild(card);
    }
}

let ws;

function initWebSocket() {
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
    ws = new WebSocket(`${protocol}//${window.location.host}/ws/game/${roomCode}/${encodeURIComponent(currentUsername)}`);

    ws.onopen = () => {
        const readyRequest = {
            type: "READY_FOR_GAME_START"
        };
        ws.send(JSON.stringify(readyRequest));
    };

    ws.onmessage = (event) => {
        const data = JSON.parse(event.data);
        if (data.type === "GAME_STATE") {
            hideEndgameOverlay();
            if (data.gameState) {
                gameState = data.gameState;
                sessionStorage.setItem('gameState', JSON.stringify(gameState));
                renderGameState(gameState);
            }
        } else if (data.type === "ENDGAME_TEXT_SLIDE") {
            renderEndgameTextSlide(data.slide);
        } else if (data.type === "ENDGAME_IMAGE_SLIDE") {
            renderEndgameImageSlide(data.slide);
        }
    };

    ws.onclose = () => setTimeout(initWebSocket, 2000);
}
let endgameTransitionTimer = null;
let endgameSequenceToken = 0;

function escapeSpectatorHtml(value) {
    return String(value ?? '')
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;');
}

function resolveSpectatorArtUrl(rawUrl) {
    if (!rawUrl || typeof rawUrl !== 'string') return null;
    const trimmed = rawUrl.trim();
    if (!trimmed) return null;
    if (trimmed.startsWith('http://') || trimmed.startsWith('https://') || trimmed.startsWith('/')) {
        return trimmed;
    }
    return `/${trimmed.replace(/^\/+/, '')}`;
}

function hideEndgameOverlay() {
    if (endgameTransitionTimer) {
        clearTimeout(endgameTransitionTimer);
        endgameTransitionTimer = null;
    }
    endgameSequenceToken += 1;

    const overlay = document.getElementById('endgameStageOverlay');
    const cardEl = document.getElementById('endgameSlideCard');
    if (overlay) {
        overlay.classList.add('hidden');
    }
    if (cardEl) {
        cardEl.classList.remove('endgame-slide-leave', 'endgame-slide-enter');
        cardEl.innerHTML = '';
    }
}

function presentEndgameSlide(tagText, innerHtml) {
    const overlay = document.getElementById('endgameStageOverlay');
    const tagEl = document.getElementById('endgameSlideTypeTag');
    const cardEl = document.getElementById('endgameSlideCard');
    if (!overlay || !cardEl) return;

    if (endgameTransitionTimer) {
        clearTimeout(endgameTransitionTimer);
        endgameTransitionTimer = null;
    }

    const token = ++endgameSequenceToken;
    const isAlreadyVisible = !overlay.classList.contains('hidden') && cardEl.innerHTML.trim() !== '';

    const mountNewSlide = () => {
        if (token !== endgameSequenceToken) return;
        if (tagEl) tagEl.textContent = tagText;
        overlay.classList.remove('hidden');

        cardEl.classList.remove('endgame-slide-leave', 'endgame-slide-enter');
        cardEl.innerHTML = innerHtml;
        void cardEl.offsetWidth;
        cardEl.classList.add('endgame-slide-enter');
    };

    if (!isAlreadyVisible) {
        mountNewSlide();
        return;
    }

    cardEl.classList.remove('endgame-slide-enter');
    cardEl.classList.add('endgame-slide-leave');

    endgameTransitionTimer = setTimeout(() => {
        mountNewSlide();
    }, 260);
}

function renderEndgameTextSlide(slide) {
    if (!slide) return;
    const title = escapeSpectatorHtml(slide.title);
    const description = escapeSpectatorHtml(slide.description);

    presentEndgameSlide(
        'CHRONICLE',
        `
        <div class="max-w-3xl mx-auto text-center sm:text-left space-y-4 sm:space-y-5 py-2 sm:py-4">
            <div class="endgame-stagger-1 text-[11px] uppercase tracking-[0.28em] text-emerald-400/80 font-mono">
                // ARCHIVE RECORD
            </div>
            <h2 class="endgame-stagger-1 text-2xl sm:text-4xl font-bold text-amber-300 tracking-wide leading-tight">
                ${title}
            </h2>
            <div class="endgame-stagger-2 h-px w-24 bg-gradient-to-r from-emerald-500/70 via-amber-400/50 to-transparent mx-auto sm:mx-0"></div>
            <p class="endgame-stagger-3 text-sm sm:text-lg text-slate-200 leading-relaxed whitespace-pre-line font-sans">
                ${description}
            </p>
        </div>
        `
    );
}

function renderEndgameImageSlide(slide) {
    if (!slide) return;
    const imgSrc = resolveSpectatorArtUrl(slide.imageURL);
    const name = escapeSpectatorHtml(slide.name);
    const description = escapeSpectatorHtml(slide.description);
    const epilogue = escapeSpectatorHtml(slide.epilogue);

    const portraitBlock = imgSrc
        ? `
        <div class="lg:col-span-5 flex flex-col items-center justify-center">
            <div class="w-full max-w-[260px] sm:max-w-xs lg:max-w-full aspect-square rounded-xl overflow-hidden border-2 border-amber-500/50 bg-slate-950 shadow-[0_0_30px_rgba(245,158,11,0.2)]">
                <img src="${escapeSpectatorHtml(imgSrc)}"
                     alt="${name}"
                     onerror="this.classList.add('hidden'); this.nextElementSibling.classList.remove('hidden');"
                     class="w-full h-full object-cover endgame-art-enter">
                <div class="hidden w-full h-full flex items-center justify-center text-slate-500 text-xs">
                    PORTRAIT UNAVAILABLE
                </div>
            </div>
        </div>
        `
        : '';

    const textColClass = imgSrc ? 'lg:col-span-7' : 'lg:col-span-12 max-w-3xl mx-auto';

    presentEndgameSlide(
        'SURVIVOR DOSSIER',
        `
        <div class="grid grid-cols-1 lg:grid-cols-12 gap-5 sm:gap-7 items-center">
            ${portraitBlock}
            <div class="${textColClass} space-y-3 sm:space-y-4">
                <div class="endgame-stagger-1 text-[11px] uppercase tracking-[0.24em] text-amber-400/80 font-mono">
                    // FATE OF SURVIVOR
                </div>
                <h2 class="endgame-stagger-1 text-2xl sm:text-3xl font-bold text-white tracking-wide">
                    ${name}
                </h2>
                <p class="endgame-stagger-2 text-xs sm:text-base text-emerald-300/90 font-medium leading-snug font-sans">
                    ${description}
                </p>
                <div class="endgame-stagger-3 bg-slate-950/90 border border-slate-800 rounded-xl p-3 sm:p-4">
                    <span class="block text-[10px] font-bold uppercase tracking-wider text-amber-400 mb-1.5 font-mono">
                        Epilogue
                    </span>
                    <p class="text-xs sm:text-base text-slate-200 leading-relaxed whitespace-pre-line font-sans">
                        ${epilogue}
                    </p>
                </div>
            </div>
        </div>
        `
    );
}
(function startWebSocketConnection() {
    initWebSocket();
})();
