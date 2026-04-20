package com.eclypse.eclypse_game.controller;

import com.eclypse.eclypse_game.entity.Joueur;
import com.eclypse.eclypse_game.entity.PartieSauvegardee;
import com.eclypse.eclypse_game.repository.PartieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.util.Optional;

@Controller
public class LevelController {

    @Autowired
    private PartieRepository partieRepository;

    @GetMapping("/levels")
    public String showLevels(HttpSession session, Model model) {

        // Vérifier si le joueur est connecté
        Joueur joueur = (Joueur) session.getAttribute("joueur");
        if (joueur == null) {
            return "redirect:/login";
        }

        // Niveau 1
        Optional<PartieSauvegardee> partie1 = partieRepository
            .findByJoueurAndNiveauNumero(joueur, 1);
        model.addAttribute("partie1", partie1.orElse(null));

        // Niveau 2
        Optional<PartieSauvegardee> partie2 = partieRepository
            .findByJoueurAndNiveauNumero(joueur, 2);
        model.addAttribute("partie2", partie2.orElse(null));

        // Niveau 3
        Optional<PartieSauvegardee> partie3 = partieRepository
            .findByJoueurAndNiveauNumero(joueur, 3);
        model.addAttribute("partie3", partie3.orElse(null));

        // Informations du joueur
        model.addAttribute("joueur", joueur);
        model.addAttribute("now", LocalDateTime.now());

        return "levels";
    }
}