package com.eclypse.eclypse_game.repository;

import com.eclypse.eclypse_game.entity.Joueur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface JoueurRepository extends JpaRepository<Joueur, Long> {
    Optional<Joueur> findByUsername(String username);
    boolean existsByUsername(String username);
}