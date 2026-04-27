package com.eclypse.eclypse_game.dto;


 // Requête de validation de la réponse finale du joueur.
 // Contient toutes les données nécessaires au calcul du score côté back.
 //
 // scoreActuel et bombesTouchees sont gardés pour compatibilité mais le back ne les utilise PAS pour le calcul final 
 //   - scoreActuel   : ignoré, le back recalcule depuis 1000 pts
 //   - bombesTouchees: ignoré, lu depuis la BD (géré par processBombe)
 


public class ValidateRequestDTO {

    /** Réponse sélectionnée par le joueur ("Nova", "Atlas", etc.) */
    private String reponse;

    /** Temps restant en secondes au moment de la validation */
    private int tempsRestant;

    /** Score courant calculé côté frontend (non utilisé par le back) */
    private int scoreActuel;

    /** true si c'est la 1ère tentative du joueur pour ce niveau (+100 pts) */
    private boolean premierCoup;

    /** true si résolu avec temps restant > 50% du temps limite (+150 pts) */
    private boolean sousTemp;

    /** true si aucune aide n'a été utilisée (+200 pts) */
    private boolean sansAide;

    /** Non utilisé par le back — bombesTouchees est lu depuis la BD */
    private int bombesTouchees;

    /** Nombre de paires trouvées (+50 pts chacune) */
    private int pairesDecouvertes;

    // Getters & Setters
    public String getReponse() { return reponse; }
    public void setReponse(String reponse) { this.reponse = reponse; }

    public int getTempsRestant() { return tempsRestant; }
    public void setTempsRestant(int tempsRestant) { this.tempsRestant = tempsRestant; }

    public int getScoreActuel() { return scoreActuel; }
    public void setScoreActuel(int scoreActuel) { this.scoreActuel = scoreActuel; }

    public boolean isPremierCoup() { return premierCoup; }
    public void setPremierCoup(boolean premierCoup) { this.premierCoup = premierCoup; }

    public boolean isSousTemp() { return sousTemp; }
    public void setSousTemp(boolean sousTemp) { this.sousTemp = sousTemp; }

    public boolean isSansAide() { return sansAide; }
    public void setSansAide(boolean sansAide) { this.sansAide = sansAide; }

    public int getBombesTouchees() { return bombesTouchees; }
    public void setBombesTouchees(int bombesTouchees) { this.bombesTouchees = bombesTouchees; }

    public int getPairesDecouvertes() { return pairesDecouvertes; }
    public void setPairesDecouvertes(int v) { this.pairesDecouvertes = v; }
}