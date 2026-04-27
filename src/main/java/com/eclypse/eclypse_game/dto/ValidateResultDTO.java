package com.eclypse.eclypse_game.dto;

import java.util.List;

/**
 * Résultat de la validation renvoyé au frontend après que le joueur clique sur "Valider".
 * 
 * NOUVEAUX CHAMPS :
 *  - rangMondial   : classement global du joueur (1 = meilleur)
 *  - percentile    : ex. 97 → top 3% mondial
 *  - tier          : "Bronze" / "Silver" / "Gold" / "Platinum" / "Diamond" / "Grandmaster"
 *  - breakdown     : liste des lignes du détail de score
 *  - penaliteTemps : secondes à soustraire côté frontend sur mauvaise réponse (ex: -30)
 */
public class ValidateResultDTO {

    private boolean correct;
    private int scoreCalcule;
    private int etoiles;
    private int chancesRestantes;
    private boolean gameOver;
    private boolean locked;
    private String message;

    // ── Nouveaux champs — écran résultat enrichi

    /** Rang mondial basé sur le scoreTotal cumulé. */
    private int rangMondial;

    /** Percentile 0-100. Ex: 97 = top 3%. */
    private int percentile;

    /**
     * Tier calculé selon le score final du niveau :
     *   Grandmaster : top 100 mondial
     *   Diamond     : ≥ 1 200 pts  (~3% des joueurs)
     *   Platinum    : ≥   900 pts
     *   Gold        : ≥   700 pts
     *   Silver      : ≥   400 pts
     *   Bronze      :  < 400 pts
     */
    private String tier;

    /** Détail ligne par ligne du calcul. Ex: ["Base : +1000", "Premier coup : +100"] */
    private List<String> breakdown;

    /** Pénalité temps en secondes sur mauvaise réponse (valeur positive, ex: 30). */
    private int penaliteTemps;

    // ── Getters & Setters ─────────────────────────────────────

    public boolean isCorrect() { return correct; }
    public void setCorrect(boolean correct) { this.correct = correct; }

    public int getScoreCalcule() { return scoreCalcule; }
    public void setScoreCalcule(int scoreCalcule) { this.scoreCalcule = scoreCalcule; }

    public int getEtoiles() { return etoiles; }
    public void setEtoiles(int etoiles) { this.etoiles = etoiles; }

    public int getChancesRestantes() { return chancesRestantes; }
    public void setChancesRestantes(int chancesRestantes) { this.chancesRestantes = chancesRestantes; }

    public boolean isGameOver() { return gameOver; }
    public void setGameOver(boolean gameOver) { this.gameOver = gameOver; }

    public boolean isLocked() { return locked; }
    public void setLocked(boolean locked) { this.locked = locked; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public int getRangMondial() { return rangMondial; }
    public void setRangMondial(int rangMondial) { this.rangMondial = rangMondial; }

    public int getPercentile() { return percentile; }
    public void setPercentile(int percentile) { this.percentile = percentile; }

    public String getTier() { return tier; }
    public void setTier(String tier) { this.tier = tier; }

    public List<String> getBreakdown() { return breakdown; }
    public void setBreakdown(List<String> breakdown) { this.breakdown = breakdown; }

    public int getPenaliteTemps() { return penaliteTemps; }
    public void setPenaliteTemps(int penaliteTemps) { this.penaliteTemps = penaliteTemps; }
}