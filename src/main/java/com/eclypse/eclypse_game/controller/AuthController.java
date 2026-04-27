package com.eclypse.eclypse_game.controller;

import com.eclypse.eclypse_game.entity.Joueur;
import com.eclypse.eclypse_game.service.JoueurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

/**
 * Contrôleur d'authentification.
 *
 * CORRECTIONS :
 *  1. /login GET → redirige vers /levels si déjà connecté
 *  2. /register → message de succès avant de retourner login
 *  3. /logout → invalide la session proprement
 *  4. Validation basique des champs (longueur min/max)
 */
@Controller
public class AuthController {

    @Autowired
    private JoueurService joueurService;

    //  Page login 

    @GetMapping("/login")
    public String showLogin(HttpSession session) {
        // Déjà connecté → accueil direct
        if (session.getAttribute("joueur") != null) {
            return "redirect:/levels";
        }
        return "login";
    }

  

    // Connexion

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {

        // Validation basique
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            model.addAttribute("error", "Tous les champs sont obligatoires.");
            return "login";
        }

        Joueur joueur = joueurService.login(username.trim(), password);
        if (joueur == null) {
            model.addAttribute("error", "Nom d'utilisateur ou mot de passe incorrect.");
            return "login";
        }

        // Stocker dans la session
        session.setAttribute("joueur", joueur);
        session.setMaxInactiveInterval(3600);

        return "redirect:/levels?welcome=true";
    }

    //  Inscription

    @PostMapping("/register")
    public String register(@RequestParam String username,
                           @RequestParam String password,
                           Model model) {

        // Validation
        if (username == null || username.trim().length() < 3) {
            model.addAttribute("error", "Le nom d'utilisateur doit contenir au moins 3 caractères.");
            return "login";
        }
        if (password == null || password.length() < 4) {
            model.addAttribute("error", "Le mot de passe doit contenir au moins 4 caractères.");
            return "login";
        }
        if (username.trim().length() > 20) {
            model.addAttribute("error", "Le nom d'utilisateur ne doit pas dépasser 20 caractères.");
            return "login";
        }

        boolean ok = joueurService.register(username.trim(), password);
        if (!ok) {
            model.addAttribute("error", "Ce nom d'utilisateur est déjà pris. Choisis-en un autre.");
            return "login";
        }

        model.addAttribute("success", "Compte créé ! Connecte-toi maintenant.");
        return "login";
    }

    //  Déconnexion 

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}