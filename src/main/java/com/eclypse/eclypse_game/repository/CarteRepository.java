package com.eclypse.eclypse_game.repository;

import com.eclypse.eclypse_game.entity.Carte;
import com.eclypse.eclypse_game.entity.Niveau;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;


@Repository
public interface CarteRepository extends JpaRepository<Carte, Long> {

    
    List<Carte> findByNiveauOrderByPositionAsc(Niveau niveau);
}