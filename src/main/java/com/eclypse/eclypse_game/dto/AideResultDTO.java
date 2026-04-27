package com.eclypse.eclypse_game.dto;


 // Résultat de l'utilisation d'une carte d'aide, renvoyé au frontend.
 
 // Selon le typeAide :
 //  INDICE     :contenu = texte de l'indice
 //  ELIMINATION : carteElimineeId = ID de la carte à barrer visuellement
 //  REVELATION  : carteReveleePosition = position (0-8) de la carte à flasher
 
public class AideResultDTO {

    /** true si l'aide a bien été appliquée */
    private boolean success;

    /** Type d'aide utilisée : "INDICE", "ELIMINATION", "REVELATION" */
    private String typeAide;

    /** Pour INDICE : texte de l'indice logique */
    private String contenu;

    /** Pour ELIMINATION : ID de la carte bombe/fausse à éliminer visuellement */
    private Long carteElimineeId;

    /** Pour REVELATION : position (0-8) de la carte solution à flasher 2 secondes */
    private int carteReveleePosition;

    /** Message narratif affiché dans le modal */
    private String message;

    // Getters & Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getTypeAide() { return typeAide; }
    public void setTypeAide(String typeAide) { this.typeAide = typeAide; }

    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }

    public Long getCarteElimineeId() { return carteElimineeId; }
    public void setCarteElimineeId(Long carteElimineeId) { this.carteElimineeId = carteElimineeId; }

    public int getCarteReveleePosition() { return carteReveleePosition; }
    public void setCarteReveleePosition(int pos) { this.carteReveleePosition = pos; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}