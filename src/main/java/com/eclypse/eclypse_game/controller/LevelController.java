package com.eclypse.eclypse_game.controller;

import com.eclypse.eclypse_game.entity.Joueur;
import com.eclypse.eclypse_game.entity.PartieSauvegardee;
import com.eclypse.eclypse_game.repository.PartieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.util.Optional;

@Controller
public class LevelController {

    @Autowired
    private PartieRepository partieRepository;

    /**
     * @param welcome true quand on arrive depuis /login → affiche le modal règles
     */
    @GetMapping("/levels")
    public String showLevels(HttpSession session,
                              Model model,
                              @RequestParam(value = "welcome", required = false) boolean welcome) {

        Joueur joueur = (Joueur) session.getAttribute("joueur");
        if (joueur == null) return "redirect:/login";

        // Charger les 5 parties (null si jamais jouée)
        for (int i = 1; i <= 5; i++) {
            Optional<PartieSauvegardee> partie =
                partieRepository.findByJoueurAndNiveauNumero(joueur, i);
            model.addAttribute("partie" + i, partie.orElse(null));
        }

        model.addAttribute("joueur", joueur);
        model.addAttribute("now", LocalDateTime.now());
        model.addAttribute("showWelcome", welcome);

        return "levels";
    }
}