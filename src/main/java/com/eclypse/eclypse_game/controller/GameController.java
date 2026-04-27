package com.eclypse.eclypse_game.controller;

import com.eclypse.eclypse_game.dto.*;
import com.eclypse.eclypse_game.entity.*;
import com.eclypse.eclypse_game.repository.*;
import com.eclypse.eclypse_game.service.GameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

import java.time.LocalDateTime;
import java.util.*;

//  1. Accès URL direct à un niveau verrouillé → redirige vers /levels
 //  2. Vérification lastLevelUnlocked ajoutée côté serveur
 // Endpoint /restart ajouté pour rejouer un niveau terminé


@Controller
public class GameController {

    @Autowired private NiveauRepository  niveauRepository;
    @Autowired private PartieRepository  partieRepository;
    @Autowired private JoueurRepository  joueurRepository;
    @Autowired private GameService       gameService;

    //  PAGE DE JEU

    @GetMapping("/level/{numero}/play")
    public String playLevel(@PathVariable int numero,
                             HttpSession session,
                             Model model) {

        // ── Session obligatoire 
        Joueur joueur = (Joueur) session.getAttribute("joueur");
        if (joueur == null) return "redirect:/login";

        // ── Niveau existe ? 
        Optional<Niveau> niveauOpt = niveauRepository.findByNumero(numero);
        if (niveauOpt.isEmpty()) return "redirect:/levels";
        Niveau niveau = niveauOpt.get();

        // BUG CORRIGÉ : Vérifier que le niveau est débloqué côté SERVEUR
        // Sans ça, le joueur pouvait accéder à /level/2/play même si niveau 1 non terminé
        if (numero > joueur.getLastLevelUnlocked()) {
            // Niveau verrouillé → retour aux dossiers
            return "redirect:/levels";
        }

        // ── Vérifier le cooldown (1h30 après 3 échecs) 
        Optional<PartieSauvegardee> partieOpt =
            partieRepository.findByJoueurAndNiveauNumero(joueur, numero);

        if (partieOpt.isPresent()) {
            PartieSauvegardee p = partieOpt.get();
            if (p.getLockedUntil() != null &&
                p.getLockedUntil().isAfter(LocalDateTime.now())) {
                // Encore sous cooldown → retour aux dossiers
                return "redirect:/levels";
            }
        }

        // ── Créer / restaurer la partie 
        PartieSauvegardee partie = gameService.getOrCreatePartie(joueur, niveau);

        // ── Alimenter le modèle
        model.addAttribute("niveau", niveau);
        model.addAttribute("partie", partie);
        model.addAttribute("joueur", joueur);

        model.addAttribute("cartesJSON",
            gameService.getCartesAsJSON(niveau.getCartes(), partie.getCartesOrder()));

        model.addAttribute("reponseOptions",
            gameService.getReponseOptions(niveau));

        model.addAttribute("cartesDecouvertesJSON",
            partie.getCartesDecouvertes() != null ? partie.getCartesDecouvertes() : "[]");

        model.addAttribute("aidesUtiliseesJSON",
            partie.getAidesUtilisees() != null ? partie.getAidesUtilisees() : "[]");

        // ── Nombre total de paires (pour verrouiller les réponses) 
        long totalPaires = niveau.getCartes().stream()
            .filter(c -> c.getPairId() != null)
            .map(com.eclypse.eclypse_game.entity.Carte::getPairId)
            .distinct()
            .count();
        model.addAttribute("totalPaires", (int) totalPaires);

        // ── Classe CSS de la grille selon le nombre de cartes 
        int cardCount = niveau.getCartes().size();
        String gridClass = cardCount <= 9  ? "grid-3x3" :
                           cardCount <= 12 ? "grid-4x3" :
                           cardCount <= 15 ? "grid-3x5" :
                           cardCount <= 16 ? "grid-4x4" : "grid-4x5";
        model.addAttribute("gridClass", gridClass);

        return "game";
    }

  
    @PostMapping("/level/{numero}/restart")
    @ResponseBody
    public Map<String, Object> restartLevel(@PathVariable int numero,
                                              HttpSession session) {
        Joueur joueur = (Joueur) session.getAttribute("joueur");
        if (joueur == null) return Map.of("success", false, "redirect", "/login");

        // Vérifier que le niveau est débloqué
        if (numero > joueur.getLastLevelUnlocked()) {
            return Map.of("success", false, "redirect", "/levels");
        }

        Optional<Niveau> niveauOpt = niveauRepository.findByNumero(numero);
        if (niveauOpt.isEmpty()) return Map.of("success", false);
        Niveau niveau = niveauOpt.get();

        // Réinitialise la partie
        gameService.restartPartie(joueur, niveau);

        return Map.of("success", true, "redirect", "/level/" + numero + "/play");
    }

    
    //  BOMBE
   
    @PostMapping("/level/{numero}/bombe")
    @ResponseBody
    public Map<String, Object> bombeTriggered(@PathVariable int numero,
                                               @RequestBody BombeRequestDTO request,
                                               HttpSession session) {
        Joueur joueur = (Joueur) session.getAttribute("joueur");
        if (joueur == null) return Map.of("success", false);
        return gameService.processBombe(joueur, numero, request);
    }

    
    //  VALIDATION
    

    @PostMapping("/level/{numero}/validate")
    @ResponseBody
    public ValidateResultDTO validateAnswer(@PathVariable int numero,
                                             @RequestBody ValidateRequestDTO request,
                                             HttpSession session) {
        Joueur joueur = (Joueur) session.getAttribute("joueur");
        if (joueur == null) {
            ValidateResultDTO err = new ValidateResultDTO();
            err.setMessage("Session expirée. Reconnectez-vous.");
            return err;
        }
        return gameService.validateAnswer(joueur, numero, request);
    }

    
    //  AIDE

    @PostMapping("/level/{numero}/aide")
    @ResponseBody
    public AideResultDTO useAide(@PathVariable int numero,
                                  @RequestBody AideRequestDTO request,
                                  HttpSession session) {
        Joueur joueur = (Joueur) session.getAttribute("joueur");
        if (joueur == null) {
            AideResultDTO err = new AideResultDTO();
            err.setSuccess(false);
            err.setMessage("Session expirée.");
            return err;
        }
        return gameService.useAide(joueur, numero, request);
    }

    
    //  SAVE (auto-save + pause)

    @PostMapping("/level/{numero}/save")
    @ResponseBody
    public Map<String, Object> saveProgress(@PathVariable int numero,
                                              @RequestBody SaveRequestDTO request,
                                              HttpSession session) {
        Joueur joueur = (Joueur) session.getAttribute("joueur");
        if (joueur == null) return Map.of("success", false);
        gameService.saveProgress(joueur, numero, request);
        return Map.of("success", true);
    }

   
    //  QUIT

    @PostMapping("/level/{numero}/quit")
    @ResponseBody
    public Map<String, Object> quitLevel(@PathVariable int numero,
                                          @RequestBody SaveRequestDTO request,
                                          HttpSession session) {
        Joueur joueur = (Joueur) session.getAttribute("joueur");
        if (joueur != null) {
            gameService.saveProgress(joueur, numero, request);
        }
        return Map.of("success", true, "redirect", "/levels");
    }
}