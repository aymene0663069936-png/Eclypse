package com.eclypse.eclypse_game.controller;

import com.eclypse.eclypse_game.repository.JoueurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import jakarta.servlet.http.HttpSession;


 // Contrôleur de la page d'accueil (landing page).
 //GET / home.html si non connecté, sinon redirect /levels

@Controller
public class HomeController {

    @Autowired
    private JoueurRepository joueurRepository;

    @GetMapping("/")
    public String home(HttpSession session, Model model) {
        if (session.getAttribute("joueur") != null) {
            return "redirect:/levels";
        }
        // Nombre total de détectives pour affichage sur la landing page
        model.addAttribute("totalDetectives", joueurRepository.count());
        return "home";
    }
}