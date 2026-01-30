package com.escape404.escape404_back.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.escape404.escape404_back.models.Puzzle;


 
public interface PuzzleRepository extends JpaRepository<Puzzle, String> {

    /**
     * Récupérer tous les puzzles d'un parcours
     */
    List<Puzzle> findByParcoursId(String parcoursId);

    /**
     * Récupérer un puzzle spécifique par son ID et son parcours
     */
    Optional<Puzzle> findByIdAndParcoursId(String puzzleId, String parcoursId);

    /**
     * Compter le nombre de puzzles dans un parcours
     */
    long countByParcoursId(String parcoursId);

    /**
     * Vérifier si un puzzle existe dans un parcours donné
     */
    boolean existsByIdAndParcoursId(String puzzleId, String parcoursId);

    /**
     * Récupérer tous les puzzles d'un type donné dans un parcours
     */
    List<Puzzle> findByParcoursIdAndType(String parcoursId, String type);

    /**
     * Recherche personnalisée : trouver les puzzles qui ont une route vers un puzzle donné
     * Utile pour détecter les puzzles "parents" d'un puzzle donné
     */
    @Query("SELECT p FROM Puzzle p JOIN p.route r WHERE r = :targetPuzzleId")
    List<Puzzle> findPuzzlesWithRouteTo(@Param("targetPuzzleId") String targetPuzzleId);
}