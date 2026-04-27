package com.eclypse.eclypse_game.dto;

import java.util.List;


 // Données envoyées par le frontend pour sauvegarder l'état en cours.
 // Utilisé par l'auto-save (toutes les 30s), la pause, et le quit.
 
public class SaveRequestDTO {

    /** Temps restant en secondes */
    private int tempsRestant;

    /** Score courant */
    private int scoreActuel;

    /** Liste des pairId de paires trouvées (ex : [1, 2]) */
    private List<Integer> pairesDecouvertes;

    /** Liste des types d'aides utilisées (ex : ["INDICE"]) */
    private List<String> aidesUtilisees;

    /** Nombre de mauvaises tentatives de réponse */
    private int tentativesMauvaises;

    /** Nombre de bombes déclenchées */
    private int bombesTouchees;

    // Getters & Setters
    public int getTempsRestant() { return tempsRestant; }
    public void setTempsRestant(int tempsRestant) { this.tempsRestant = tempsRestant; }

    public int getScoreActuel() { return scoreActuel; }
    public void setScoreActuel(int scoreActuel) { this.scoreActuel = scoreActuel; }

    public List<Integer> getPairesDecouvertes() { return pairesDecouvertes; }
    public void setPairesDecouvertes(List<Integer> pairesDecouvertes) { this.pairesDecouvertes = pairesDecouvertes; }

    public List<String> getAidesUtilisees() { return aidesUtilisees; }
    public void setAidesUtilisees(List<String> aidesUtilisees) { this.aidesUtilisees = aidesUtilisees; }

    public int getTentativesMauvaises() { return tentativesMauvaises; }
    public void setTentativesMauvaises(int tentativesMauvaises) { this.tentativesMauvaises = tentativesMauvaises; }

    public int getBombesTouchees() { return bombesTouchees; }
    public void setBombesTouchees(int bombesTouchees) { this.bombesTouchees = bombesTouchees; }
}