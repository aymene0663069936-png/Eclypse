package com.eclypse.eclypse_game.dto;

/** Envoyé par le frontend quand le joueur retourne une carte bombe */
public class BombeRequestDTO {

    /** ID de la carte bombe déclenchée */
    private Long carteId;

    /** Temps restant au moment du déclenchement (en secondes) */
    private int tempsRestant;

    public Long getCarteId() { return carteId; }
    public void setCarteId(Long carteId) { this.carteId = carteId; }

    public int getTempsRestant() { return tempsRestant; }
    public void setTempsRestant(int tempsRestant) { this.tempsRestant = tempsRestant; }
}