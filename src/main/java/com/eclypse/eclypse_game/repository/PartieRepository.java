package com.eclypse.eclypse_game.repository;

import com.eclypse.eclypse_game.entity.Joueur;
import com.eclypse.eclypse_game.entity.PartieSauvegardee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PartieRepository extends JpaRepository<PartieSauvegardee, Long> {

    
    Optional<PartieSauvegardee> findByJoueurAndNiveauNumero(Joueur joueur, int niveauNumero);

    
    List<PartieSauvegardee> findByJoueur(Joueur joueur);
    
    List<PartieSauvegardee> findByJoueurAndStatus(Joueur joueur, String status);
    
}