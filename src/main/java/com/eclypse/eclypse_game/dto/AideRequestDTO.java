package com.eclypse.eclypse_game.dto;

/**
 * Requête d'utilisation d'une carte d'aide.
 * typeAide doit être : "INDICE", "ELIMINATION" ou "REVELATION"
 */
public class AideRequestDTO {

    /** Type d'aide demandée : "INDICE", "ELIMINATION", "REVELATION" */
    private String typeAide;

    /** Score actuel du joueur (pour calcul de la pénalité %) */
    private int scoreActuel;

    /** Temps restant actuel */
    private int tempsActuel;

    public String getTypeAide() { return typeAide; }
    public void setTypeAide(String typeAide) { this.typeAide = typeAide; }

    public int getScoreActuel() { return scoreActuel; }
    public void setScoreActuel(int scoreActuel) { this.scoreActuel = scoreActuel; }

    public int getTempsActuel() { return tempsActuel; }
    public void setTempsActuel(int tempsActuel) { this.tempsActuel = tempsActuel; }
}