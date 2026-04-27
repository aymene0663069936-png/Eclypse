package com.eclypse.eclypse_game.entity;

import jakarta.persistence.*;


@Entity
@Table(name = "carte")
public class Carte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Niveau auquel appartient cette carte 
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "niveau_id", nullable = false)
    private Niveau niveau;

    // Position dans la grille 3×3 : 0 = haut-gauche, 8 = bas-droite 
    @Column(name = "position")
    private int position;

     
    @Column(name = "titre_carte", length = 100)
    private String titreCarte;

    
    @Column(name = "contenu", length = 500)
    private String contenu;

    // Type de la carte 
    @Enumerated(EnumType.STRING)
    @Column(name = "type_carte")
    private TypeCarte typeCarte;

    
  //Identifiant de la paire (1, 2 ou 3). Les deux cartes d'une même paire partagent le même pairId. NULL pour les bombes — elles n'ont pas de paire.
     
    @Column(name = "pair_id")
    private Integer pairId;

    /** Icône emoji affichée sur la carte : 📋 🔗 🚫 🧠 💣 */
    @Column(name = "icone", length = 10)
    private String icone;


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Niveau getNiveau() { return niveau; }
    public void setNiveau(Niveau niveau) { this.niveau = niveau; }

    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }

    public String getTitreCarte() { return titreCarte; }
    public void setTitreCarte(String titreCarte) { this.titreCarte = titreCarte; }

    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }

    public TypeCarte getTypeCarte() { return typeCarte; }
    public void setTypeCarte(TypeCarte typeCarte) { this.typeCarte = typeCarte; }

    public Integer getPairId() { return pairId; }
    public void setPairId(Integer pairId) { this.pairId = pairId; }

    public String getIcone() { return icone; }
    public void setIcone(String icone) { this.icone = icone; }
}