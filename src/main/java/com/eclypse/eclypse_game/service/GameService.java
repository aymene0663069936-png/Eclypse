package com.eclypse.eclypse_game.service;

import com.eclypse.eclypse_game.dto.*;
import com.eclypse.eclypse_game.entity.*;
import com.eclypse.eclypse_game.repository.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class GameService {

    @Autowired private NiveauRepository  niveauRepository;
    @Autowired private PartieRepository  partieRepository;
    @Autowired private JoueurRepository  joueurRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();


    //  SESSION DE JEU


    public PartieSauvegardee getOrCreatePartie(Joueur joueur, Niveau niveau) {
        Optional<PartieSauvegardee> existing = partieRepository
            .findByJoueurAndNiveauNumero(joueur, niveau.getNumero());

        if (existing.isPresent()) {
            PartieSauvegardee p = existing.get();
            if (p.getCartesOrder() == null || p.getCartesOrder().equals("[]")) {
                p.setCartesOrder(generateCartesOrder(niveau.getCartes()));
                partieRepository.save(p);
            }
            return p;
        }

        PartieSauvegardee partie = new PartieSauvegardee();
        partie.setJoueur(joueur);
        partie.setNiveauNumero(niveau.getNumero());
        partie.setStatus("IN_PROGRESS");
        partie.setScore(0);
        partie.setScoreGagne(0);
        partie.setChances(3);
        partie.setTempsRestant(niveau.getTempsLimite());
        partie.setCartesDecouvertes("[]");
        partie.setAidesUtilisees("[]");
        partie.setTentativesMauvaises(0);
        partie.setBombesTouchees(0);
        partie.setCartesOrder(generateCartesOrder(niveau.getCartes()));
        return partieRepository.save(partie);
    }

    public void restartPartie(Joueur joueur, Niveau niveau) {
        Optional<PartieSauvegardee> existing = partieRepository
            .findByJoueurAndNiveauNumero(joueur, niveau.getNumero());

        PartieSauvegardee partie = existing.orElseGet(() -> {
            PartieSauvegardee p = new PartieSauvegardee();
            p.setJoueur(joueur);
            p.setNiveauNumero(niveau.getNumero());
            p.setScoreGagne(0);
            return p;
        });

        // scoreGagne intentionnellement NON réinitialisé :
        // il conserve le dernier score WON pour le classement
        partie.setStatus("IN_PROGRESS");
        partie.setScore(0);
        partie.setChances(3);
        partie.setTempsRestant(niveau.getTempsLimite());
        partie.setCartesDecouvertes("[]");
        partie.setAidesUtilisees("[]");
        partie.setTentativesMauvaises(0);
        partie.setBombesTouchees(0);
        partie.setLockedUntil(null);
        partie.setCartesOrder(generateCartesOrder(niveau.getCartes()));
        partieRepository.save(partie);
    }

    private String generateCartesOrder(List<Carte> cartes) {
        List<Long> ids = new ArrayList<>();
        for (Carte c : cartes) ids.add(c.getId());
        Collections.shuffle(ids);
        try {
            return objectMapper.writeValueAsString(ids);
        } catch (Exception e) {
            return "[]";
        }
    }

  
    //  DONNÉES POUR LE FRONTEND


    public String getCartesAsJSON(List<Carte> cartes, String savedOrder) {
        try {
            Map<Long, Carte> carteMap = new LinkedHashMap<>();
            for (Carte c : cartes) carteMap.put(c.getId(), c);

            List<Long> orderedIds = new ArrayList<>();
            if (savedOrder != null && !savedOrder.equals("[]") && !savedOrder.isBlank()) {
                orderedIds = objectMapper.readValue(savedOrder, new TypeReference<List<Long>>() {});
            }
            if (orderedIds.isEmpty() || orderedIds.size() != cartes.size()) {
                orderedIds = new ArrayList<>(carteMap.keySet());
            }

            List<Map<String, Object>> list = new ArrayList<>();
            for (int i = 0; i < orderedIds.size(); i++) {
                Carte c = carteMap.get(orderedIds.get(i));
                if (c == null) continue;
                Map<String, Object> map = new LinkedHashMap<>();
                map.put("id",         c.getId());
                map.put("position",   i);
                map.put("titreCarte", c.getTitreCarte());
                map.put("contenu",    c.getContenu());
                map.put("type",       c.getTypeCarte().name());
                map.put("pairId",     c.getPairId());
                map.put("icone",      c.getIcone());
                list.add(map);
            }
            return objectMapper.writeValueAsString(list);
        } catch (Exception e) {
            return "[]";
        }
    }

    public String getCartesAsJSON(List<Carte> cartes) {
        return getCartesAsJSON(cartes, null);
    }

    public List<String> getReponseOptions(Niveau niveau) {
        if (niveau.getOptionsReponse() == null || niveau.getOptionsReponse().isBlank()) {
            return new ArrayList<>();
        }
        List<String> options = new ArrayList<>(
            Arrays.asList(niveau.getOptionsReponse().split(","))
        );
        Collections.shuffle(options);
        return options;
    }


    //  BOMBE DÉCLENCHÉE
    //
    //  bombesTouchees est incrémenté ICI en BD.
    //  saveProgress() ne doit JAMAIS écraser cette valeur.


    public Map<String, Object> processBombe(Joueur joueur, int niveauNum, BombeRequestDTO request) {
        Map<String, Object> result = new HashMap<>();

        partieRepository.findByJoueurAndNiveauNumero(joueur, niveauNum).ifPresent(partie -> {
            int nouveauTemps = Math.max(0, request.getTempsRestant() - 20);
            partie.setTempsRestant(nouveauTemps);
            partie.setBombesTouchees(partie.getBombesTouchees() + 1);
            partieRepository.save(partie);
            result.put("nouveauTemps", nouveauTemps);
        });

        result.put("success",       true);
        result.put("penaliteTemps", -20);
        result.put("scorePenalite", -50);
        return result;
    }

    
    //  VALIDATION DE LA RÉPONSE
    

    public ValidateResultDTO validateAnswer(Joueur joueur, int niveauNum, ValidateRequestDTO request) {
        ValidateResultDTO result = new ValidateResultDTO();

        Niveau niveau = niveauRepository.findByNumero(niveauNum).orElse(null);
        if (niveau == null) { result.setMessage("Niveau introuvable."); return result; }

        PartieSauvegardee partie = partieRepository
            .findByJoueurAndNiveauNumero(joueur, niveauNum).orElse(null);
        if (partie == null) { result.setMessage("Session introuvable."); return result; }

        boolean correct = niveau.getReponseCorrecte()
            .trim().equalsIgnoreCase(request.getReponse().trim());

        if (correct) {
            int score   = calculerScore(request, partie, niveau);
            int etoiles = calculerEtoiles(score, request.isSansAide());

            partie.setStatus("WON");
            partie.setScore(score);
            // scoreGagne = dernier score WON, préservé même si le joueur rejoue et perd
            partie.setScoreGagne(score);
            partieRepository.save(partie);

            if (joueur.getLastLevelUnlocked() <= niveauNum) {
                joueur.setLastLevelUnlocked(niveauNum + 1);
            }

            // Score total = somme des scoreGagne de TOUTES les parties du joueur
            // (pas seulement les WON actives — un restart met status IN_PROGRESS
            //  mais scoreGagne reste intact)
            List<PartieSauvegardee> toutesParties = partieRepository.findByJoueur(joueur);
            int scoreTotal = toutesParties.stream()
                .mapToInt(PartieSauvegardee::getScoreGagne)
                .sum();

            joueur.setScoreTotal(scoreTotal);
            joueurRepository.save(joueur);

            long joueursDessus = joueurRepository.countByScoreTotalGreaterThan(joueur.getScoreTotal());
            long totalJoueurs  = Math.max(joueurRepository.count(), 1);
            int  rang          = (int) joueursDessus + 1;
            int  percentile    = (int)(100L * (totalJoueurs - joueursDessus) / totalJoueurs);

            result.setCorrect(true);
            result.setScoreCalcule(score);
            result.setEtoiles(etoiles);
            result.setMessage(buildVictoireMessage(etoiles));
            result.setRangMondial(rang);
            result.setPercentile(percentile);
            result.setTier(calculerTier(scoreTotal, rang));

        } else {
            int chancesRestantes = partie.getChances() - 1;
            partie.setChances(chancesRestantes);
            partie.setTentativesMauvaises(partie.getTentativesMauvaises() + 1);

            if (chancesRestantes <= 0) {
                partie.setStatus("LOST");
                partie.setLockedUntil(LocalDateTime.now().plusMinutes(90));
                partieRepository.save(partie);
                result.setLocked(true);
                result.setGameOver(true);
                result.setMessage("3 tentatives épuisées. Revenez dans 1h30, Détective.");
            } else {
                partieRepository.save(partie);
                result.setChancesRestantes(chancesRestantes);
                result.setMessage("Mauvaise piste. " + chancesRestantes + " chance(s) restante(s).");
            }
            result.setCorrect(false);
            result.setPenaliteTemps(30);
        }

        return result;
    }

     
    //  CALCUL DU SCORE  (source de vérité unique = back-end)
    //
    //  Score de base              :  1000 pts
    //  Bonus paires CONTRAINTE    :   +50  par paire
    //  Bonus premier coup         :   +100 pts
    //  Bonus sous temps           :   +150 pts (temps > 50% du total)
    //  Bonus sans aide            :   +200 pts
    //  Bonus zéro bombe (N4+)     :   +100 pts
    //  ──────────
    //  Pénalités :
    //    -50  par mauvaise tentative finale
    //    -50  par bombe touchée  ← lu depuis la BD (fiable)
    //    -150 si temps écoulé
    //  Aides (multiplicatives) :
    //    INDICE      → × 0.90
    //    ELIMINATION → × 0.80
    //    REVELATION  → × 0.50
    // 

    private int calculerScore(ValidateRequestDTO req, PartieSauvegardee partie, Niveau niveau) {
        int score = 1000;

        score += req.getPairesDecouvertes() * 50;

        if (req.isPremierCoup()) score += 100;
        if (req.isSousTemp())    score += 150;
        if (req.isSansAide())    score += 200;
        if (niveau.getNumero() >= 4 && partie.getBombesTouchees() == 0) score += 100;

        // tentativesMauvaises : incrémenté par validateAnswer() en BD → fiable
        // bombesTouchees      : incrémenté par processBombe()    en BD → fiable
        // saveProgress() ne touche PLUS à bombesTouchees → pas de désynchronisation
        score -= partie.getTentativesMauvaises() * 50;
        score -= partie.getBombesTouchees()       * 50;
        if (req.getTempsRestant() <= 0) score -= 150;

        try {
            List<String> aides = objectMapper.readValue(
                partie.getAidesUtilisees() != null ? partie.getAidesUtilisees() : "[]",
                new TypeReference<List<String>>() {}
            );
            for (String aide : aides) {
                switch (aide) {
                    case "INDICE"      -> score = (int)(score * 0.90);
                    case "ELIMINATION" -> score = (int)(score * 0.80);
                    case "REVELATION"  -> score = (int)(score * 0.50);
                }
            }
        } catch (Exception e) { /* ignorer */ }

        return Math.max(0, score);
    }

    
    
    //  TIERS
    
    public String calculerTier(int scoreTotal, int rang) {

        // Top joueurs
        if (rang <= 3) return "Grandmaster";

        // Seuils cohérents et progressifs (alignés gameplay)
        if (scoreTotal >= 6700) return "Diamond";
        if (scoreTotal >= 5200) return "Platinum";
        if (scoreTotal >= 3700) return "Gold";
        if (scoreTotal >= 2200)  return "Silver";
        return "Bronze";
    }

    
    //  ÉTOILES
    

    private int calculerEtoiles(int score, boolean sansAide) {
        if (score >= 1350 && sansAide) return 3;
        if (score >= 1050)             return 2;
        if (score >= 650)              return 1;
        return 0;
    }

    private String buildVictoireMessage(int etoiles) {
        return switch (etoiles) {
            case 3 -> "Enquête parfaite ! Premier coup, sans aide. ⭐⭐⭐";
            case 2 -> "Bon travail, Détective ! Dossier résolu. ⭐⭐";
            case 1 -> "Dossier fermé. Il y avait mieux. ⭐";
            default -> "Dossier résolu malgré tout. Réessaie pour un meilleur score.";
        };
    }

     
    //  CARTES D'AIDE
   
    public AideResultDTO useAide(Joueur joueur, int niveauNum, AideRequestDTO request) {
        AideResultDTO result = new AideResultDTO();

        Niveau niveau = niveauRepository.findByNumero(niveauNum).orElse(null);
        PartieSauvegardee partie = partieRepository
            .findByJoueurAndNiveauNumero(joueur, niveauNum).orElse(null);

        if (niveau == null || partie == null) {
            result.setSuccess(false);
            result.setMessage("Session introuvable.");
            return result;
        }

        if ("REVELATION".equals(request.getTypeAide()) && niveauNum < 3) {
            result.setSuccess(false);
            result.setMessage("La révélation est disponible à partir du niveau 3.");
            return result;
        }

        try {
            List<String> aides = objectMapper.readValue(
                partie.getAidesUtilisees() != null ? partie.getAidesUtilisees() : "[]",
                new TypeReference<List<String>>() {}
            );
            if (!aides.contains(request.getTypeAide())) {
                aides.add(request.getTypeAide());
                partie.setAidesUtilisees(objectMapper.writeValueAsString(aides));
                partieRepository.save(partie);
            }
        } catch (Exception e) { /* ignorer */ }

        result.setTypeAide(request.getTypeAide());
        result.setSuccess(true);

        switch (request.getTypeAide()) {
            case "INDICE" -> {
                String hint = getHintForNiveau(niveauNum);
                result.setContenu(hint);
                result.setMessage(hint);
            }
            case "ELIMINATION" -> {
                niveau.getCartes().stream()
                    .filter(c -> c.getTypeCarte() == TypeCarte.BOMBE)
                    .findFirst()
                    .ifPresent(b -> result.setCarteElimineeId(b.getId()));
                result.setMessage("Cette carte contredit les preuves — c'est un leurre.");
            }
            case "REVELATION" -> {
                niveau.getCartes().stream()
                    .filter(c -> c.getTypeCarte() == TypeCarte.CONTRAINTE)
                    .findFirst()
                    .ifPresent(c -> result.setCarteReveleePosition(c.getPosition()));
                result.setMessage("Un flash de lucidité — tu entrevois la vérité... puis elle disparaît.");
            }
        }

        return result;
    }

    private String getHintForNiveau(int numero) {
        return switch (numero) {
            case 1 -> "Combine la contrainte du badge avec la carte d'élimination.";
            case 2 -> "La relation chronologique est la clé.";
            case 3 -> "La carte Mémoire fait le lien avec le niveau 1.";
            case 4 -> "La portée du mécanisme est la contrainte décisive.";
            case 5 -> "Le code Omega et le sceau biométrique pointent vers la même personne.";
            default -> "Relis attentivement toutes les paires déjà trouvées.";
        };
    }

    
    //  SAUVEGARDE
    

    public void saveProgress(Joueur joueur, int niveauNum, SaveRequestDTO request) {
        partieRepository.findByJoueurAndNiveauNumero(joueur, niveauNum).ifPresent(partie -> {
            if ("WON".equals(partie.getStatus()) || "LOST".equals(partie.getStatus())) return;

            partie.setTempsRestant(request.getTempsRestant());
            partie.setScore(request.getScoreActuel());
            partie.setTentativesMauvaises(request.getTentativesMauvaises());
            // bombesTouchees intentionnellement absent géré uniquement par processBombe() en BD

            try {
                if (request.getPairesDecouvertes() != null)
                    partie.setCartesDecouvertes(
                        objectMapper.writeValueAsString(request.getPairesDecouvertes()));
                if (request.getAidesUtilisees() != null)
                    partie.setAidesUtilisees(
                        objectMapper.writeValueAsString(request.getAidesUtilisees()));
            } catch (Exception e) { /* ignorer */ }

            partieRepository.save(partie);
        });
    }
}