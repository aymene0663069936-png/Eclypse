package com.eclypse.eclypse_game.service;

import com.eclypse.eclypse_game.entity.Joueur;
import com.eclypse.eclypse_game.repository.JoueurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class JoueurService {

    @Autowired
    private JoueurRepository joueurRepository;

    // Enregistrement d'un nouveau joueur
    public boolean register(String username, String password) {
        if (joueurRepository.existsByUsername(username)) {
            return false; // L'utilisateur existe déjà
        }
        Joueur joueur = new Joueur();
        joueur.setUsername(username);
        joueur.setPassword(password);
        joueurRepository.save(joueur);
        return true;
    }

    // Se connecter
    public Joueur login(String username, String password) {
        Optional<Joueur> joueur = joueurRepository.findByUsername(username);
        if (joueur.isPresent() && joueur.get().getPassword().equals(password)) {
            return joueur.get();
        }
        return null;
    }
}