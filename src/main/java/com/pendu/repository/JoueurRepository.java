package com.pendu.repository;

import com.pendu.model.Joueur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JoueurRepository extends JpaRepository<Joueur, Long> {
    Optional<Joueur> findByNom(String nom);
    List<Joueur> findAllByOrderByScoreTotalDesc();
}
