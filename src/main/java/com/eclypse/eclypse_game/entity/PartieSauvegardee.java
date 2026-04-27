package com.eclypse.eclypse_game.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "partie_sauvegardee")
public class PartieSauvegardee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "joueur_id", nullable = false)
    private Joueur joueur;

    @Column(name = "niveau_numero")
    private int niveauNumero;

    @Column(name = "status")
    private String status; // IN_PROGRESS / WON / LOST

    @Column(name = "score")
    private int score = 0;

    @Column(name = "chances")
    private int chances = 3;

    @Column(name = "temps_restant")
    private int tempsRestant = 120;

    @Column(name = "locked_until")
    private LocalDateTime lockedUntil;

    @Column(name = "cartes_decouvertes", length = 200)
    private String cartesDecouvertes = "[]";

    @Column(name = "aides_utilisees", length = 200)
    private String aidesUtilisees = "[]";

    @Column(name = "tentatives_mauvaises")
    private int tentativesMauvaises = 0;

    @Column(name = "bombes_touchees")
    private int bombesTouchees = 0;

    /**
     * JSON array des IDs de cartes dans l'ordre d'affichage de la grille.
     * Généré au createPartie/restart. Sauvegardé pour que la reprise
     * affiche les cartes exactement dans le même ordre.
     * Exemple : "[12,7,3,15,2,9,1,14,6]"
     */
    @Column(name = "cartes_order", length = 500)
    private String cartesOrder = "[]";

    @Column(name = "date_sauvegarde")
    private LocalDateTime dateSauvegarde;

    @Column(nullable = false, columnDefinition = "int default 0")
    private int scoreGagne = 0;
    
    
    @PrePersist
    @PreUpdate
    public void preSave() {
        this.dateSauvegarde = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Joueur getJoueur() { return joueur; }
    public void setJoueur(Joueur joueur) { this.joueur = joueur; }

    public int getNiveauNumero() { return niveauNumero; }
    public void setNiveauNumero(int niveauNumero) { this.niveauNumero = niveauNumero; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public int getChances() { return chances; }
    public void setChances(int chances) { this.chances = chances; }

    public int getTempsRestant() { return tempsRestant; }
    public void setTempsRestant(int tempsRestant) { this.tempsRestant = tempsRestant; }

    public LocalDateTime getLockedUntil() { return lockedUntil; }
    public void setLockedUntil(LocalDateTime lockedUntil) { this.lockedUntil = lockedUntil; }

    public LocalDateTime getDateSauvegarde() { return dateSauvegarde; }
    public void setDateSauvegarde(LocalDateTime dateSauvegarde) { this.dateSauvegarde = dateSauvegarde; }

    public String getCartesDecouvertes() { return cartesDecouvertes; }
    public void setCartesDecouvertes(String cartesDecouvertes) { this.cartesDecouvertes = cartesDecouvertes; }

    public String getAidesUtilisees() { return aidesUtilisees; }
    public void setAidesUtilisees(String aidesUtilisees) { this.aidesUtilisees = aidesUtilisees; }

    public int getTentativesMauvaises() { return tentativesMauvaises; }
    public void setTentativesMauvaises(int tentativesMauvaises) { this.tentativesMauvaises = tentativesMauvaises; }

    public int getBombesTouchees() { return bombesTouchees; }
    public void setBombesTouchees(int bombesTouchees) { this.bombesTouchees = bombesTouchees; }

    public String getCartesOrder() { return cartesOrder; }
    public void setCartesOrder(String cartesOrder) { this.cartesOrder = cartesOrder; }

    public int getScoreGagne() { return scoreGagne; }
    public void setScoreGagne(int scoreGagne) { this.scoreGagne = scoreGagne; }


}