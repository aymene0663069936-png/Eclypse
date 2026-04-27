package com.eclypse.eclypse_game.entity;

import jakarta.persistence.*;
import java.util.List;


@Entity
@Table(name = "niveau")
public class Niveau {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Numéro du niveau : 1, 2, 3... */
    @Column(name = "numero", unique = true, nullable = false)
    private int numero;

    // Titre court affiché dans le dossier : "QUI ?", "OÙ ?", "POURQUOI ?" */
    @Column(name = "titre", length = 100)
    private String titre;

    // La question principale que le joueur doit résoudre */
    @Column(name = "question", length = 500)
    private String question;

    // Texte de mission affiché dans le panneau droit */
    @Column(name = "description_mission", length = 1000)
    private String descriptionMission;

    // La réponse correcte (doit correspondre exactement à une option) */
    @Column(name = "reponse_correcte", length = 200)
    private String reponseCorrecte;

    /** Temps limite en secondes (défaut : 300 = 5 minutes) */
    @Column(name = "temps_limite")
    private int tempsLimite = 300;

 
     // Options de réponse séparées par des virgules

    @Column(name = "options_reponse", length = 500)
    private String optionsReponse;

    // Les 9 cartes de ce niveau, triées par position 
    @OneToMany(mappedBy = "niveau", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @OrderBy("position ASC")
    private List<Carte> cartes;



    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public String getDescriptionMission() { return descriptionMission; }
    public void setDescriptionMission(String descriptionMission) { this.descriptionMission = descriptionMission; }

    public String getReponseCorrecte() { return reponseCorrecte; }
    public void setReponseCorrecte(String reponseCorrecte) { this.reponseCorrecte = reponseCorrecte; }

    public int getTempsLimite() { return tempsLimite; }
    public void setTempsLimite(int tempsLimite) { this.tempsLimite = tempsLimite; }

    public String getOptionsReponse() { return optionsReponse; }
    public void setOptionsReponse(String optionsReponse) { this.optionsReponse = optionsReponse; }

    public List<Carte> getCartes() { return cartes; }
    public void setCartes(List<Carte> cartes) { this.cartes = cartes; }
}