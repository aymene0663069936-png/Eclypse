    //  CALCUL DU SCORE  (source de vérité unique = back-end)
    //
    //  Score de base              :  1000 pts
    //  Bonus paires CONTRAINTE    :   +50  par paire
    //  Bonus premier coup         :   +100 pts
    //  Bonus sous temps           :   +150 pts (temps > 50% du total)
    //  Bonus sans aide            :   +200 pts
    //  Bonus zéro bombe (N4+)     :   +100 pts
    //  ──────────
    //  Pénalités :
    //    -50  par mauvaise tentative finale
    //    -50  par bombe touchée  ← lu depuis la BD (fiable)
    //    -150 si temps écoulé
    //  Aides (multiplicatives) :
    //    INDICE      → × 0.90
    //    ELIMINATION → × 0.80
    //    REVELATION  → × 0.50
    // 
    //SCORE TOTAL CLASSEMENT :
    //Somme des champs scoreGagne de chaque PartieSauvegardee.
    //scoreGagne est mis à jour à chaque WON et préservé lors
    //d'un restart → le score total reflète toujours le dernier
    //score validé par niveau, sans perdre les autres niveaux.
 
 

const GameEngine = (() => {

    
    //  ÉTAT INTERNE
    

    const NIVEAU = window.GAME_CONFIG.niveauNumero;

    let tempsRestant  = window.GAME_CONFIG.tempsLimite;
    const tempsTotal  = window.GAME_CONFIG.tempsTotal || window.GAME_CONFIG.tempsLimite;
    const TOTAL_PAIRES = window.GAME_CONFIG.totalPaires || 3;

    let score = window.GAME_CONFIG.scoreInitial > 0
                ? window.GAME_CONFIG.scoreInitial
                : 1000;

    let chances             = window.GAME_CONFIG.chances;
    let tentativesMauvaises = window.GAME_CONFIG.tentativesMauvaises || 0;
    let bombesTouchees      = window.GAME_CONFIG.bombesTouchees      || 0;

    let carteEnAttente      = null;
    let pairesDecouvertes   = [];   // liste des pairId (int) trouvés
    let aidesUtilisees      = [];
    let reponseSelectionnee = null;
    let timerInterval       = null;
    let enPause             = false;
    let partieTerminee      = false;
    let aideUtilisee        = false;
    let autoSaveInterval    = null;
    let answersLocked       = true;
    let pairCheckInProgress = false;

    let CARTES = [];



    //  SYSTÈME SON

    let audioCtx = null;
    let soundEnabled = localStorage.getItem('eclypse_sound') !== 'false';

    function getAudioCtx() {
        if (!audioCtx) {
            audioCtx = new (window.AudioContext || window.webkitAudioContext)();
        }
        if (audioCtx.state === 'suspended') audioCtx.resume();
        return audioCtx;
    }

    function playSound(type) {
        if (!soundEnabled) return;
        try {
            const ctx = getAudioCtx();
            const now = ctx.currentTime;

            if (type === 'click') {
                const osc = ctx.createOscillator(), gain = ctx.createGain();
                osc.connect(gain); gain.connect(ctx.destination);
                osc.type = 'sine';
                osc.frequency.setValueAtTime(520, now);
                osc.frequency.exponentialRampToValueAtTime(380, now + 0.06);
                gain.gain.setValueAtTime(0.18, now);
                gain.gain.exponentialRampToValueAtTime(0.001, now + 0.08);
                osc.start(now); osc.stop(now + 0.08);
            } else if (type === 'match') {
                [440, 550, 660].forEach((freq, i) => {
                    const o = ctx.createOscillator(), g = ctx.createGain();
                    o.connect(g); g.connect(ctx.destination);
                    o.type = 'sine';
                    o.frequency.setValueAtTime(freq, now + i * 0.1);
                    g.gain.setValueAtTime(0.15, now + i * 0.1);
                    g.gain.exponentialRampToValueAtTime(0.001, now + i * 0.1 + 0.15);
                    o.start(now + i * 0.1); o.stop(now + i * 0.1 + 0.15);
                });
            } else if (type === 'error') {
                const osc = ctx.createOscillator(), gain = ctx.createGain();
                osc.connect(gain); gain.connect(ctx.destination);
                osc.type = 'sawtooth';
                osc.frequency.setValueAtTime(280, now);
                osc.frequency.exponentialRampToValueAtTime(140, now + 0.25);
                gain.gain.setValueAtTime(0.14, now);
                gain.gain.exponentialRampToValueAtTime(0.001, now + 0.28);
                osc.start(now); osc.stop(now + 0.28);
            } else if (type === 'bombe') {
                const osc = ctx.createOscillator(), gain = ctx.createGain();
                osc.connect(gain); gain.connect(ctx.destination);
                osc.type = 'square';
                osc.frequency.setValueAtTime(160, now);
                osc.frequency.exponentialRampToValueAtTime(60, now + 0.35);
                gain.gain.setValueAtTime(0.22, now);
                gain.gain.exponentialRampToValueAtTime(0.001, now + 0.4);
                osc.start(now); osc.stop(now + 0.4);
            } else if (type === 'win') {
                [523, 659, 784, 1047].forEach((freq, i) => {
                    const o = ctx.createOscillator(), g = ctx.createGain();
                    o.connect(g); g.connect(ctx.destination);
                    o.type = 'sine';
                    o.frequency.setValueAtTime(freq, now + i * 0.12);
                    g.gain.setValueAtTime(0.18, now + i * 0.12);
                    g.gain.exponentialRampToValueAtTime(0.001, now + i * 0.12 + 0.2);
                    o.start(now + i * 0.12); o.stop(now + i * 0.12 + 0.22);
                });
            } else if (type === 'lose') {
                const osc = ctx.createOscillator(), gain = ctx.createGain();
                osc.connect(gain); gain.connect(ctx.destination);
                osc.type = 'triangle';
                osc.frequency.setValueAtTime(330, now);
                osc.frequency.exponentialRampToValueAtTime(165, now + 0.6);
                gain.gain.setValueAtTime(0.14, now);
                gain.gain.exponentialRampToValueAtTime(0.001, now + 0.65);
                osc.start(now); osc.stop(now + 0.65);
            }
        } catch(e) {}
    }

    function toggleSound() {
        soundEnabled = !soundEnabled;
        localStorage.setItem('eclypse_sound', soundEnabled ? 'true' : 'false');
        const btn = document.getElementById('soundToggleBtn');
        if (btn) {
            btn.textContent = soundEnabled ? '🔊' : '🔇';
            btn.classList.toggle('muted', !soundEnabled);
        }
        if (soundEnabled) playSound('click');
    }


    //  INITIALISATION

    function init() {

        // ── Détection rechargement "rejouer" (URL contient ?t=) ──
        const urlParams = new URLSearchParams(window.location.search);
        const isFreshRestart = urlParams.has('t');
        if (isFreshRestart) {
            window.PAIRES_DECOUVERTES = [];
            window.AIDES_UTILISEES    = [];
            window.GAME_CONFIG.scoreInitial        = 0;
            window.GAME_CONFIG.chances             = 3;
            window.GAME_CONFIG.tentativesMauvaises = 0;
            window.GAME_CONFIG.bombesTouchees      = 0;
            window.GAME_CONFIG.tempsLimite         = window.GAME_CONFIG.tempsTotal;
            score               = 1000;
            chances             = 3;
            tentativesMauvaises = 0;
            bombesTouchees      = 0;
            tempsRestant        = window.GAME_CONFIG.tempsTotal || window.GAME_CONFIG.tempsLimite;
        }

        // Parsing CARTES_DATA 
        try {
            const raw = window.CARTES_DATA;
            if (typeof raw === 'string') {
                CARTES = JSON.parse(raw);
            } else if (Array.isArray(raw)) {
                CARTES = raw;
            } else {
                CARTES = [];
            }
        } catch(e) {
            console.error('Erreur parsing CARTES_DATA:', e);
            CARTES = [];
        }

        //  Restaurer paires découvertes 
        try {
            const rawPaires = window.PAIRES_DECOUVERTES;
            let parsed;
            if (typeof rawPaires === 'string') {
                parsed = JSON.parse(rawPaires);
            } else if (Array.isArray(rawPaires)) {
                parsed = rawPaires;
            } else {
                parsed = [];
            }
            pairesDecouvertes = parsed.map(p => parseInt(p)).filter(p => !isNaN(p));
        } catch(e) {
            pairesDecouvertes = [];
        }

        //  Restaurer aides utilisées 
        try {
            const rawAides = window.AIDES_UTILISEES;
            if (typeof rawAides === 'string') {
                aidesUtilisees = JSON.parse(rawAides);
            } else if (Array.isArray(rawAides)) {
                aidesUtilisees = rawAides;
            } else {
                aidesUtilisees = [];
            }
            aideUtilisee = aidesUtilisees.length > 0;
        } catch(e) {
            aidesUtilisees = [];
        }

        // Construire la grille 
        renderCartes();

        //  Appliquer la classe CSS de grille 
        const grid = document.getElementById('cardGrid');
        if (grid && window.GAME_CONFIG.gridClass) {
            grid.classList.add(window.GAME_CONFIG.gridClass);
        }

        // Générer les dots de paires dynamiquement   
        //  CALCUL DU SCORE  (source de vérité unique = back-end)
    //
    //  Score de base              :  1000 pts
    //  Bonus paires CONTRAINTE    :   +50  par paire
    //  Bonus premier coup         :   +100 pts
    //  Bonus sous temps           :   +150 pts (temps > 50% du total)
    //  Bonus sans aide            :   +200 pts
    //  Bonus zéro bombe (N4+)     :   +100 pts
    //  ──────────
    //  Pénalités :
    //    -50  par mauvaise tentative finale
    //    -50  par bombe touchée  ← lu depuis la BD (fiable)
    //    -150 si temps écoulé
    //  Aides (multiplicatives) :
    //    INDICE      → × 0.90
    //    ELIMINATION → × 0.80
    //    REVELATION  → × 0.50
    // ──────────
        renderPairDots();

        // ── Restaurer paires (sans animation) ─────────────────
        pairesDecouvertes.forEach(pairId => restorePaireDOM(pairId));

        // ── Bouton révélation ─────────────────────────────────
        const btnRev = document.getElementById('btnRevelation');
        if (btnRev && NIVEAU < 3) {
            btnRev.disabled      = true;
            btnRev.title         = 'Disponible à partir du Dossier 03';
            btnRev.style.opacity = '0.35';
            const label = btnRev.querySelector('.aide-penalty');
            if (label) label.textContent = 'N3+ seulement';
        }

        // ── Griser aides déjà utilisées
        aidesUtilisees.forEach(aide => grayOutAide(aide));

        // Afficher chances 
        renderChances();

        // Verrou réponses 
        updateAnswerLock();

        //  Mise à jour score
        updateScoreDisplay();

        //  Démarrer chrono 
        updateTimerDisplay();

        if (tempsRestant <= 0) {
            showTimeoutModal();
            return;
        }
        startTimer();

        // ── Sync bouton son 
        const sBtn = document.getElementById('soundToggleBtn');
        if (sBtn) {
            sBtn.textContent = soundEnabled ? '🔊' : '🔇';
            sBtn.classList.toggle('muted', !soundEnabled);
        }

        // ── Auto-save toutes les 10s 
        autoSaveInterval = setInterval(autoSave, 10000);

        // ── Sauvegarder si fermeture onglet
        window.addEventListener('beforeunload', () => saveProgress());
    }

    function renderPairDots() {
        const container = document.getElementById('pairsDots');
        if (!container) return;
        container.innerHTML = '';
        for (let i = 1; i <= TOTAL_PAIRES; i++) {
            const dot = document.createElement('span');
            dot.className   = 'pair-dot';
            dot.id          = `dot-${i}`;
            dot.textContent = '○';
            container.appendChild(dot);
        }
    }

    function updateAnswerLock() {
        const toutes  = pairesDecouvertes.length >= TOTAL_PAIRES;
        answersLocked = !toutes;

        const overlay  = document.getElementById('answerLockOverlay');
        const section  = document.getElementById('answerSection');
        const progress = document.getElementById('lockProgress');

        if (overlay)  overlay.style.display = toutes ? 'none' : 'flex';
        if (section)  section.classList.toggle('locked', !toutes);

        document.querySelectorAll('.answer-btn').forEach(b => {
            b.disabled = !toutes;
        });

        if (progress) {
            progress.textContent = `${pairesDecouvertes.length} / ${TOTAL_PAIRES} paires`;
        }

        if (toutes) {
            toast('🔓 Toutes les paires ! Sélectionne ta réponse.', 3000);
        }
    }

   
    //  RENDU DE LA GRILLE
    

    function renderCartes() {
        const grid = document.getElementById('cardGrid');
        if (!grid) return;
        grid.innerHTML = '';

        if (!CARTES || CARTES.length === 0) {
            grid.innerHTML = '<p style="color:#888;padding:20px;grid-column:1/-1">Chargement des cartes...</p>';
            return;
        }

        CARTES.forEach(carte => {
            const wrapper = document.createElement('div');
            wrapper.className         = 'card-wrapper';
            wrapper.dataset.id        = carte.id;
            wrapper.dataset.pairId    = carte.pairId !== null && carte.pairId !== undefined ? carte.pairId : '';
            wrapper.dataset.type      = carte.type;
            wrapper.dataset.pos       = carte.position;

            const cardBack = document.createElement('div');
            cardBack.className = 'card-face card-back';
            cardBack.innerHTML = `
                <img class="card-back-img"
                     src="/images/card-back.jpg"
                     alt="Éclypse"
                     onerror="this.style.display='none'">
                <div class="card-back-overlay"></div>
                <div class="card-back-text-over">ÉCLYPSE</div>`;

            const typeLower  = (carte.type || '').toLowerCase();
            const typeLabels = {
                'contrainte' : 'Contrainte',
                'relation'   : 'Relation',
                'elimination': 'Élimination',
                'memoire'    : 'Mémoire',
                'bombe'      : '⚠️ PIÈGE'
            };
            const typeLabel = typeLabels[typeLower] || carte.type;

            const cardFront = document.createElement('div');
            cardFront.className = `card-face card-front type-${typeLower}`;
            cardFront.innerHTML = `
                <div class="card-type-badge">${carte.icone || '📋'}</div>
                <div class="card-type-label">${typeLabel}</div>
                <div class="card-titre">${carte.titreCarte || ''}</div>
                <div class="card-contenu">${carte.contenu || ''}</div>`;

            const inner = document.createElement('div');
            inner.className = 'card-inner';
            inner.appendChild(cardBack);
            inner.appendChild(cardFront);
            wrapper.appendChild(inner);

            wrapper.addEventListener('click', () => handleCardClick(wrapper));
            grid.appendChild(wrapper);
        });
    }

   
    //  LOGIQUE CLIC CARTE
   

    function handleCardClick(wrapper) {
        if (enPause || partieTerminee) return;

        const inner = wrapper.querySelector('.card-inner');

        if (wrapper.classList.contains('card-found'))        return;
        if (wrapper.classList.contains('card-eliminated'))   return;
        if (wrapper.classList.contains('card-pending-hide')) return;
        if (inner.classList.contains('flipped') && wrapper !== carteEnAttente) return;
        if (wrapper === carteEnAttente) return;

        playSound('click');
        inner.classList.add('flipped');

        const type   = wrapper.dataset.type;
        const pairId = wrapper.dataset.pairId;

        // ── BOMBE ─────────────────────────────────────────────
        if (type === 'BOMBE') {
            playSound('bombe');
            handleBombe(wrapper);
            return;
        }

        //  1ÈRE CARTE 
        if (!carteEnAttente) {
            carteEnAttente = wrapper;
            return;
        }

        // 2ÈME CARTE 
        if (pairCheckInProgress) return;
        pairCheckInProgress = true;

        const firstPairId = carteEnAttente.dataset.pairId;
        const firstType   = carteEnAttente.dataset.type;

        const isPaire = pairId && firstPairId &&
                        pairId !== '' && pairId === firstPairId &&
                        type === firstType;

        if (isPaire) {
            //  BONNE PAIRE
            playSound('match');
            const pairIdInt = parseInt(pairId);
            markPaireFound(pairIdInt, true);
            carteEnAttente      = null;
            pairCheckInProgress = false;
            toast(`✅ Paire ${pairIdInt} découverte !`);
            updateAnswerLock();
            setTimeout(() => autoSave(), 500);
        } else {
            //  MAUVAISE PAIRE (de cartes, pas de réponse)
            playSound('error');
            const second = wrapper;
            const first  = carteEnAttente;
            carteEnAttente = null;

            first.classList.add('card-pending-hide');
            second.classList.add('card-pending-hide');

            const grid = document.getElementById('cardGrid');
            if (grid) grid.style.pointerEvents = 'none';

            setTimeout(() => {
                first.querySelector('.card-inner').classList.remove('flipped');
                second.querySelector('.card-inner').classList.remove('flipped');
                first.classList.remove('card-pending-hide');
                second.classList.remove('card-pending-hide');
                if (grid) grid.style.pointerEvents = '';
                pairCheckInProgress = false;
            }, 1200);
        }
    }

    //  Restauration DOM seule (init)
    function restorePaireDOM(pairId) {
        const cardsOfPair = document.querySelectorAll(
            `.card-wrapper[data-pair-id="${pairId}"]`
        );
        cardsOfPair.forEach(w => {
            w.querySelector('.card-inner').classList.add('flipped');
            w.classList.add('card-found');
        });
        const dot = document.getElementById(`dot-${pairId}`);
        if (dot) { dot.textContent = '●'; dot.classList.add('found'); }
    }

    // Marquer une paire comme trouvée (nouveau find)
    function markPaireFound(pairId, animate) {
        if (pairesDecouvertes.includes(pairId)) return;
        pairesDecouvertes.push(pairId);

        const cardsOfPair = document.querySelectorAll(
            `.card-wrapper[data-pair-id="${pairId}"]`
        );

        cardsOfPair.forEach(w => {
            const inner = w.querySelector('.card-inner');
            if (animate) {
                inner.classList.add('flipped');
                setTimeout(() => w.classList.add('card-found'), 300);
            } else {
                inner.classList.add('flipped');
                w.classList.add('card-found');
            }
        });

        const dot = document.getElementById(`dot-${pairId}`);
        if (dot) { dot.textContent = '●'; dot.classList.add('found'); }

        // Bonus +50 pts affiché pour les paires CONTRAINTE 
        //    Ce bonus est UNIQUEMENT VISUEL ici.
        //    Le back recalcule tout à la validation depuis zéro.
        //    On ne comptabilise que les paires CONTRAINTE (cohérent
        //    avec le champ pairesDecouvertes envoyé à validate()).
        if (animate) {
            const cartesDeLaPaire = CARTES.filter(c => parseInt(c.pairId) === pairId);
            const hasContrainte   = cartesDeLaPaire.some(c => c.type === 'CONTRAINTE');
                // BONUS VISUEL +50 (comme bombe -50) 
    score = Math.min(score + 50, 99999);
    updateScoreDisplay();
            updateScoreDisplay();
        }
    }

  
    //  BOMBE
   

    function handleBombe(wrapper) {
        const carteAttendante = carteEnAttente;
        carteEnAttente        = null;
        pairCheckInProgress   = false;
        bombesTouchees++;

        //  Pénalité score visuelle immédiate : -50 
        //    Cohérent avec la règle back : -50 par bombe touchée.
        score = Math.max(0, score - 50);
        updateScoreDisplay();

        wrapper.classList.add('card-bombe-triggered');

        if (carteAttendante) {
            carteAttendante.classList.add('card-pending-hide');
            setTimeout(() => {
                carteAttendante.querySelector('.card-inner').classList.remove('flipped');
                carteAttendante.classList.remove('card-pending-hide');
            }, 1800);
        }

        fetch(`/level/${NIVEAU}/bombe`, {
            method : 'POST',
            headers: { 'Content-Type': 'application/json' },
            body   : JSON.stringify({
                carteId     : parseInt(wrapper.dataset.id),
                tempsRestant: tempsRestant
            })
        })
        .then(r => r.json())
        .then(data => {
            if (data.nouveauTemps !== undefined) {
                tempsRestant = Math.max(0, data.nouveauTemps);
            } else {
                tempsRestant = Math.max(0, tempsRestant - 20);
            }
            // NE PAS re-appliquer scorePenalite ici : déjà fait avant le fetch
            updateTimerDisplay();
        })
        .catch(() => {
            tempsRestant = Math.max(0, tempsRestant - 20);
            updateTimerDisplay();
        });

        const newTime  = Math.max(0, tempsRestant - 20);
        const bombeSub = document.getElementById('bombeSubtitle');
        if (bombeSub) {
            bombeSub.textContent = `Piège activé ! −20 secondes. Temps restant : ${formatTime(newTime)}`;
        }
        showModal('bombeModal');

        setTimeout(() => {
            wrapper.classList.remove('card-bombe-triggered');
            wrapper.querySelector('.card-inner').classList.remove('flipped');
        }, 2500);
    }

    function closeBombeModal() {
        hideModal('bombeModal');
        const grid = document.getElementById('cardGrid');
        if (grid) grid.style.pointerEvents = '';
    }

  
    //  SÉLECTION DE RÉPONSE
   

    function selectAnswer(btn) {
        if (answersLocked) {
            toast('🔒 Trouve toutes les paires d\'abord !', 2000);
            return;
        }
        document.querySelectorAll('.answer-btn').forEach(b => b.classList.remove('selected'));
        btn.classList.add('selected');
        reponseSelectionnee = btn.dataset.value;

        const display = document.getElementById('selectedDisplay');
        if (display) display.innerHTML = `<span class="selected-value">→ ${reponseSelectionnee}</span>`;

        const btnVal = document.getElementById('btnValidate');
        if (btnVal) btnVal.disabled = false;
    }

    // 
    //  VALIDATION DE LA RÉPONSE
    //
    //  Le score final est calculé CÔTÉ BACK (source de vérité).
    //  Le front envoie les données nécessaires au recalcul :
    //    - reponse          : réponse sélectionnée
    //    - tempsRestant     : temps restant au moment du clic
    //    - premierCoup      : vrai si 0 mauvaise tentative finale
    //    - sousTemp         : vrai si tempsRestant > tempsTotal/2
    //    - sansAide         : vrai si aucune aide utilisée
    //    - pairesDecouvertes: nb de paires de type CONTRAINTE trouvées
    //
    //  Le back recalcule depuis 1000 pts avec les mêmes règles,
    //  en lisant bombesTouchees et tentativesMauvaises depuis la BD.
    // 

    function validate() {
        if (!reponseSelectionnee || partieTerminee) return;

        const premierCoup = tentativesMauvaises === 0;
        const sousTemp    = tempsRestant > tempsTotal / 2;
        const sansAide    = !aideUtilisee;

        // Nombre de paires trouvées → envoyé au back pour bonus +50/paire
         const nbPaires = pairesDecouvertes.length;

        fetch(`/level/${NIVEAU}/validate`, {
            method : 'POST',
            headers: { 'Content-Type': 'application/json' },
            body   : JSON.stringify({
                reponse          : reponseSelectionnee,
                tempsRestant     : tempsRestant,
                premierCoup      : premierCoup,
                sousTemp         : sousTemp,
                sansAide         : sansAide,
                pairesDecouvertes: nbPaires
                // scoreActuel n'est plus envoyé : le back recalcule tout seul
            })
        })
        .then(r => r.json())
        .then(result => handleValidationResult(result))
        .catch(() => toast('⚠️ Erreur réseau. Réessaie.'));
    }

    function handleValidationResult(result) {
        if (result.correct) {
            partieTerminee = true;
            stopTimer();
            clearInterval(autoSaveInterval);
            // Remplacer le score affiché par le score officiel calculé par le back
            score = result.scoreCalcule;
            updateScoreDisplay();
            showResultModal(true, result);

        } else if (result.locked || result.gameOver) {
            partieTerminee = true;
            stopTimer();
            showLockedModal();

        } else {
            // Mauvaise tentative finale (clic "Valider")
            tentativesMauvaises++;
            chances = result.chancesRestantes;
            // Pénalité visuelle -50 pour mauvaise tentative finale
            score   = Math.max(0, score - 50);
            updateScoreDisplay();
            renderChances();

            reponseSelectionnee = null;
            document.querySelectorAll('.answer-btn').forEach(b => b.classList.remove('selected'));
            const display = document.getElementById('selectedDisplay');
            if (display) display.innerHTML = '<span class="selected-placeholder">Sélectionne ta réponse...</span>';
            const btnVal = document.getElementById('btnValidate');
            if (btnVal) btnVal.disabled = true;

            toast(`❌ Mauvaise piste ! ${result.chancesRestantes} chance(s) restante(s). −50 pts`, 3000);
        }
    }

   
    //  CARTES D'AIDE

    function useAide(typeAide) {
        if (partieTerminee || enPause) return;

        if (aidesUtilisees.includes(typeAide)) {
            toast('Cette aide a déjà été utilisée.');
            return;
        }

        if (typeAide === 'REVELATION' && NIVEAU < 3) {
            toast('👁️ La révélation est disponible à partir du Niveau 3.');
            return;
        }

        fetch(`/level/${NIVEAU}/aide`, {
            method : 'POST',
            headers: { 'Content-Type': 'application/json' },
            body   : JSON.stringify({
                typeAide   : typeAide,
                scoreActuel: score,
                tempsActuel: tempsRestant
            })
        })
        .then(r => r.json())
        .then(result => {
            if (!result.success) {
                toast(result.message || 'Aide indisponible.');
                return;
            }

            aidesUtilisees.push(typeAide);
            aideUtilisee = true;
            grayOutAide(typeAide);

            // Pénalités visuelles des aides (identiques aux règles back)
            switch (typeAide) {
                case 'INDICE':
                    score = Math.floor(score * 0.90);
                    updateScoreDisplay();
                    showAideModal('💡', 'INDICE', result.message);
                    break;

                case 'ELIMINATION':
                    score = Math.floor(score * 0.80);
                    updateScoreDisplay();
                    if (result.carteElimineeId) eliminateCarte(result.carteElimineeId);
                    showAideModal('❌', 'ÉLIMINATION', result.message);
                    break;

                case 'REVELATION':
                    score = Math.floor(score * 0.50);
                    updateScoreDisplay();
                    if (result.carteReveleePosition !== undefined) {
                        revelerCarteFlash(result.carteReveleePosition);
                    }
                    showAideModal('👁️', 'RÉVÉLATION', result.message);
                    break;
            }
        })
        .catch(() => toast('⚠️ Erreur réseau.'));
    }

    function eliminateCarte(carteId) {
        const wrapper = document.querySelector(`.card-wrapper[data-id="${carteId}"]`);
        if (!wrapper) return;
        wrapper.querySelector('.card-inner').classList.add('flipped');
        setTimeout(() => wrapper.classList.add('card-eliminated'), 400);
    }

    function revelerCarteFlash(position) {
        const wrapper = document.querySelector(`.card-wrapper[data-pos="${position}"]`);
        if (!wrapper) return;
        const inner = wrapper.querySelector('.card-inner');
        inner.classList.add('flipped');
        setTimeout(() => {
            if (!wrapper.classList.contains('card-found')) {
                inner.classList.remove('flipped');
            }
        }, 2000);
    }

    function grayOutAide(typeAide) {
        const map = {
            'INDICE'     : 'btnIndice',
            'ELIMINATION': 'btnElimination',
            'REVELATION' : 'btnRevelation'
        };
        const btn = document.getElementById(map[typeAide]);
        if (btn) { btn.classList.add('aide-used'); btn.disabled = true; }
    }

   
    //  PAUSE / REPRISE / QUITTER / REJOUER

    function pause() {
        if (partieTerminee) return;
        enPause = true;
        stopTimer();
        saveProgress();
        showModal('pauseModal');
    }

    function resume() {
        enPause = false;
        hideModal('pauseModal');
        startTimer();
    }

    function restart() {
        stopTimer();
        clearInterval(autoSaveInterval);
        partieTerminee = true;

        document.querySelectorAll('.card-wrapper').forEach(wrapper => {
            wrapper.classList.remove('card-found', 'card-eliminated',
                                     'card-pending-hide', 'card-bombe-triggered');
            const inner = wrapper.querySelector('.card-inner');
            if (inner) inner.classList.remove('flipped');
            wrapper.style.pointerEvents = 'none';
        });

        const scoreEl = document.getElementById('scoreDisplay');
        if (scoreEl) scoreEl.textContent = '1000';

        tempsRestant = window.GAME_CONFIG.tempsTotal || window.GAME_CONFIG.tempsLimite;
        updateTimerDisplay();
        const timerEl = document.getElementById('gameTimer');
        if (timerEl) timerEl.classList.remove('timer-warning', 'timer-critical');

        chances = 3;
        renderChances();

        document.querySelectorAll('.pair-dot').forEach(d => {
            d.classList.remove('found');
            d.textContent = '○';
        });

        const overlay  = document.getElementById('answerLockOverlay');
        const section  = document.getElementById('answerSection');
        const progress = document.getElementById('lockProgress');
        if (overlay)  overlay.style.display = 'flex';
        if (section)  section.classList.add('locked');
        if (progress) progress.textContent  = `0 / ${window.GAME_CONFIG.totalPaires} paires`;

        document.querySelectorAll('.answer-btn').forEach(b => {
            b.classList.remove('selected');
            b.disabled = true;
        });
        const selDisplay = document.getElementById('selectedDisplay');
        if (selDisplay) selDisplay.innerHTML = '<span class="selected-placeholder">Sélectionne ta réponse...</span>';
        const btnVal = document.getElementById('btnValidate');
        if (btnVal) btnVal.disabled = true;

        ['btnIndice', 'btnElimination', 'btnRevelation'].forEach(id => {
            const btn = document.getElementById(id);
            if (btn) { btn.classList.remove('aide-used'); btn.disabled = false; }
        });

        ['pauseModal', 'bombeModal', 'aideModal', 'resultModal'].forEach(id => hideModal(id));

        fetch(`/level/${NIVEAU}/restart`, {
            method : 'POST',
            headers: { 'Content-Type': 'application/json' }
        })
        .then(() => {
            window.location.href = `/level/${NIVEAU}/play?t=${Date.now()}`;
        })
        .catch(() => {
            window.location.href = `/level/${NIVEAU}/play?t=${Date.now()}`;
        });
    }

    function quit() {
        stopTimer();
        clearInterval(autoSaveInterval);
        fetch(`/level/${NIVEAU}/quit`, {
            method : 'POST',
            headers: { 'Content-Type': 'application/json' },
            body   : JSON.stringify(buildSavePayload())
        })
        .then(r => r.json())
        .then(data => { window.location.href = data.redirect || '/levels'; })
        .catch(() => { window.location.href = '/levels'; });
    }

    
    //  SAUVEGARDE

    function buildSavePayload() {
        return {
            tempsRestant       : tempsRestant,
            scoreActuel        : score,
            pairesDecouvertes  : [...pairesDecouvertes],
            aidesUtilisees     : [...aidesUtilisees],
            tentativesMauvaises: tentativesMauvaises,
            bombesTouchees     : bombesTouchees
        };
    }

    function saveProgress() {
        if (partieTerminee) return;
        fetch(`/level/${NIVEAU}/save`, {
            method : 'POST',
            headers: { 'Content-Type': 'application/json' },
            body   : JSON.stringify(buildSavePayload())
        }).catch(() => {});
    }

    function autoSave() {
        if (!enPause && !partieTerminee) saveProgress();
    }

   
    //  CHRONOMÈTRE

    function startTimer() {
        stopTimer();
        timerInterval = setInterval(() => {
            if (tempsRestant <= 0) {
                stopTimer();
                handleTimeOut();
                return;
            }
            tempsRestant--;
            if (tempsRestant % 5 === 0 && tempsRestant > 0) autoSave();
            updateTimerDisplay();
            checkTimerWarning();
        }, 1000);
    }

    function stopTimer() {
        if (timerInterval) { clearInterval(timerInterval); timerInterval = null; }
    }

    function handleTimeOut() {
        partieTerminee = true;
        stopTimer();
        clearInterval(autoSaveInterval);
        saveProgress();
        showTimeoutModal();
    }

    function showTimeoutModal() {
        partieTerminee = true;
        const box = document.getElementById('resultBox');
        if (!box) return;
        box.innerHTML = `
            <div class="result-lost">
                <div style="font-size:3em">⏰</div>
                <h2 class="modal-title text-red">TEMPS ÉCOULÉ !</h2>
                <p class="modal-sub">
                    Le chrono a atteint zéro.<br>
                    L'enquête est suspendue, Détective.
                </p>
                <div class="modal-actions" style="margin-top:20px">
                    <button class="modal-btn btn-modal-primary" onclick="GameEngine.restart()">
                        🔄 Rejouer ce niveau
                    </button>
                    <a href="/levels" class="modal-btn btn-modal-secondary">
                        🗂 Retour aux dossiers
                    </a>
                </div>
            </div>`;
        showModal('resultModal');
    }

    function updateTimerDisplay() {
        const display = document.getElementById('timerDisplay');
        if (display) display.textContent = formatTime(Math.max(0, tempsRestant));
        checkTimerWarning();
    }

    function checkTimerWarning() {
        const timer = document.getElementById('gameTimer');
        if (!timer) return;
        timer.classList.remove('timer-warning', 'timer-critical');
        if      (tempsRestant <= 30)                   timer.classList.add('timer-critical');
        else if (tempsRestant <= tempsTotal * 0.3)     timer.classList.add('timer-warning');
    }

    function formatTime(seconds) {
        const m = String(Math.floor(seconds / 60)).padStart(2, '0');
        const s = String(seconds % 60).padStart(2, '0');
        return `${m}:${s}`;
    }

   
    //  SCORE & CHANCES

    function updateScoreDisplay(bounce = false) {
        const el = document.getElementById('scoreDisplay');
        if (!el) return;
        el.textContent = score;
        if (bounce) {
            el.style.transform = 'scale(1.4)';
            el.style.color     = '#69f0ae';
            setTimeout(() => { el.style.transform = ''; el.style.color = ''; }, 400);
        }
    }

    function renderChances() {
        const box = document.getElementById('chancesDisplay');
        if (!box) return;
        box.innerHTML = '';
        for (let i = 0; i < 3; i++) {
            const dot = document.createElement('span');
            dot.className   = 'chance-dot ' + (i < chances ? 'active' : 'lost');
            dot.textContent = i < chances ? '●' : '○';
            box.appendChild(dot);
        }
    }

   
    //  MODALS

    function showModal(id) {
        const el = document.getElementById(id);
        if (el) el.style.display = 'flex';
    }
    function hideModal(id) {
        const el = document.getElementById(id);
        if (el) el.style.display = 'none';
    }

    function closeAideModal() { hideModal('aideModal'); }

    function showAideModal(icon, titre, message) {
        const elIcon  = document.getElementById('aideModalIcon');
        const elTitle = document.getElementById('aideModalTitle');
        const elMsg   = document.getElementById('aideModalMessage');
        if (elIcon)  elIcon.textContent  = icon;
        if (elTitle) elTitle.textContent = titre;
        if (elMsg)   elMsg.textContent   = message;
        showModal('aideModal');
    }

    function showResultModal(won, result) {
        const box = document.getElementById('resultBox');
        if (!box) return;
        playSound(won ? 'win' : 'lose');

        const stars    = result.etoiles || 0;
        const starsMap = { 3: '⭐⭐⭐', 2: '⭐⭐', 1: '⭐', 0: '💀' };
        const starsHtml = stars > 0
            ? `<div class="result-stars">${starsMap[stars] || '⭐'}</div>`
            : `<div class="result-skull">💀</div>`;

        const nextNiveau = NIVEAU + 1;
        const hasNext    = nextNiveau <= 3;

        box.innerHTML = `
            <div class="result-won">
                <div class="result-icon">🔭</div>
                <h2 class="modal-title">DOSSIER RÉSOLU !</h2>
                ${starsHtml}
                <div class="result-score">
                    Score final : <strong>${result.scoreCalcule} pts</strong>
                </div>
                <p class="result-message">${result.message || ''}</p>
                <div class="result-buttons">
                    <button class="modal-btn btn-modal-secondary" onclick="GameEngine.restart()">
                        🔄 Rejouer
                    </button>
                    ${hasNext ? `
                    <a href="/level/${nextNiveau}/play" class="modal-btn btn-modal-primary">
                        Dossier 0${nextNiveau} →
                    </a>` : ''}
                    <a href="/levels" class="modal-btn btn-modal-secondary">
                        🗂 Dossiers
                    </a>
                </div>
            </div>`;
        showModal('resultModal');
    }

    function showLockedModal() {
        const box = document.getElementById('resultBox');
        if (!box) return;
        box.innerHTML = `
            <div class="result-lost">
                <div class="result-skull">💀</div>
                <h2 class="modal-title text-red">ENQUÊTE SUSPENDUE</h2>
                <p class="modal-sub">
                    3 tentatives épuisées.<br>
                    Revenez dans <strong>1h30</strong>, Détective.
                </p>
                <a href="/levels" class="modal-btn btn-modal-primary">
                    🗂 Retour aux dossiers
                </a>
            </div>`;
        showModal('resultModal');
    }


    //  TOAST

    let toastTimeout = null;
    function toast(message, duration = 2500) {
        const el  = document.getElementById('notifToast');
        const msg = document.getElementById('notifMessage');
        if (!el || !msg) return;
        msg.textContent = message;
        el.classList.add('visible');
        if (toastTimeout) clearTimeout(toastTimeout);
        toastTimeout = setTimeout(() => el.classList.remove('visible'), duration);
    }

    
    //  API PUBLIQUE

    return {
        init,
        selectAnswer,
        validate,
        useAide,
        pause,
        resume,
        restart,
        quit,
        closeBombeModal,
        closeAideModal,
        toast,
        updateAnswerLock,
        showTimeoutModal,
        toggleSound
    };

})();

document.addEventListener('DOMContentLoaded', () => GameEngine.init());