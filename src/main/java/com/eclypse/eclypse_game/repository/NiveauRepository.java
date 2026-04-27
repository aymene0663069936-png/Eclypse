// ══════════════════════════════════════════════════════════════
//  Fichier 1/2 : NiveauRepository.java
//  Chemin : src/main/java/com/eclypse/eclypse_game/repository/
// ══════════════════════════════════════════════════════════════
package com.eclypse.eclypse_game.repository;

import com.eclypse.eclypse_game.entity.Niveau;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;


@Repository
public interface NiveauRepository extends JpaRepository<Niveau, Long> {

   
    Optional<Niveau> findByNumero(int numero);
}
