
package com.eclypse.eclypse_game.controller;

import com.eclypse.eclypse_game.dto.LeaderboardDTO;
import com.eclypse.eclypse_game.entity.Joueur;
import com.eclypse.eclypse_game.repository.JoueurRepository;
import com.eclypse.eclypse_game.service.GameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import jakarta.servlet.http.HttpSession;

import java.util.ArrayList;
import java.util.List;


@Controller
public class LeaderboardController {

    @Autowired
    private JoueurRepository joueurRepository;

    @Autowired
    private GameService gameService;

    @GetMapping("/leaderboard")
    public String showLeaderboard(HttpSession session, Model model) {

        List<Joueur> joueurs = joueurRepository.findTop50ByOrderByScoreTotalDesc();

        List<LeaderboardDTO> topJoueurs = new ArrayList<>();

        int rang = 1;
        for (Joueur j : joueurs) {

            LeaderboardDTO dto = new LeaderboardDTO();
            dto.setId(j.getId());
            dto.setUsername(j.getUsername());
            dto.setScoreTotal(j.getScoreTotal());

            // SOURCE UNIQUE DE VÉRITÉ
            dto.setTier(gameService.calculerTier(j.getScoreTotal(), rang));

            dto.setRang(rang);

            topJoueurs.add(dto);
            rang++;
        }

        model.addAttribute("topJoueurs", topJoueurs);
        model.addAttribute("totalJoueurs", joueurRepository.count());

        Joueur joueur = (Joueur) session.getAttribute("joueur");
        model.addAttribute("joueur", joueur);

        if (joueur != null) {
            long rangJoueur =
                    joueurRepository.countByScoreTotalGreaterThan(joueur.getScoreTotal()) + 1;
            model.addAttribute("rangJoueur", rangJoueur);
        }

        return "leaderboard";
    }
}