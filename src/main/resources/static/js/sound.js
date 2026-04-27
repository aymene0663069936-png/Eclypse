/**
 * ÉCLYPSE — sound.js
 * Musique d'ambiance partagée sur toutes les pages.
 * eclypse_muted → préférence musique fond
 * eclypse_sound → sons de jeu (géré par game.js, pas touché ici)
 */

/* toggleBgSound doit être global (appelé depuis onclick HTML) */
var bgAudio = null;

function toggleBgSound() {
    if (!bgAudio) return;
    if (bgAudio.paused) {
        bgAudio.play().catch(function() {});
        localStorage.setItem('eclypse_muted', 'false');
    } else {
        bgAudio.pause();
        localStorage.setItem('eclypse_muted', 'true');
    }
    _updateBgBtn();
}

function startBgMusicAfterInteraction() {
    if (!bgAudio) return;
    if (localStorage.getItem('eclypse_muted') !== 'true' && bgAudio.paused) {
        bgAudio.play().catch(function() {});
    }
    _updateBgBtn();
}

function _updateBgBtn() {
    var btn = document.getElementById('btnBgSound');
    if (!btn || !bgAudio) return;
    if (bgAudio.paused) {
        btn.textContent = '🔇';
        btn.style.opacity = '0.45';
        btn.style.borderColor = 'rgba(239,83,80,0.3)';
        btn.style.color = '#ef5350';
    } else {
        btn.textContent = '🎵';
        btn.style.opacity = '1';
        btn.style.borderColor = 'rgba(79,195,247,0.3)';
        btn.style.color = '#4fc3f7';
    }
}

document.addEventListener('DOMContentLoaded', function() {

    var isGamePage = document.body.classList.contains('game-body');
    var vol        = isGamePage ? 0.12 : 0.35;

    bgAudio        = document.createElement('audio');
    bgAudio.loop   = true;
    bgAudio.volume = vol;
    var src        = document.createElement('source');
    src.src        = '/sounds/soundgame.mp3?v=' + Date.now();
    src.type       = 'audio/mpeg';
    bgAudio.appendChild(src);
    document.body.appendChild(bgAudio);

    if (localStorage.getItem('eclypse_muted') !== 'true') {
        bgAudio.play().catch(function() {});
    }

    _updateBgBtn();
});