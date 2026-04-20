package com.eclypse.eclypse_game.controller;

import com.eclypse.eclypse_game.entity.Joueur;
import com.eclypse.eclypse_game.service.JoueurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {

    @Autowired
    private JoueurService joueurService;

    // Afficher la page Login
    @GetMapping("/login")
    public String showLogin() {
        return "login";
    }

    // Connexion
    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {

        Joueur joueur = joueurService.login(username, password);

        if (joueur != null) {
            session.setAttribute("joueur", joueur);
            return "redirect:/levels";
        } else {
            model.addAttribute("error", "Nom d'utilisateur ou mot de passe incorrect");
            return "login";
        }
    }

    // Créer un nouveau compte
    @PostMapping("/register")
    public String register(@RequestParam String username,
                           @RequestParam String password,
                           HttpSession session,
                           Model model) {

        boolean success = joueurService.register(username, password);

        if (success) {
            Joueur joueur = joueurService.login(username, password);
            session.setAttribute("joueur", joueur);
            return "redirect:/levels";
        } else {
            model.addAttribute("error", "Nom d'utilisateur déjà existant");
            return "login";
        }
    }

    // Déconnexion
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
