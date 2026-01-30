package com.escape404.escape404_back;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.escape404.escape404_back.dto.PuzzleDto;
import com.escape404.escape404_back.models.Parcours;
import com.escape404.escape404_back.models.Puzzle;
import com.escape404.escape404_back.repositories.ParcoursRepository;
import com.escape404.escape404_back.repositories.PuzzleRepository;
import com.escape404.escape404_back.services.impl.PuzzleServiceImpl;

/* Utilisation de SpringBootTest car (selon mes recherches): 
PuzzleRepository est une interface Spring Data, 
elle n’a aucune implémentation utilisable sans Spring,
et on ne peux pas l’instancier avec new */
@SpringBootTest
// Chaque test est exécuté dans une transaction
@Transactional
class PuzzleServiceTest {

    // @Autowired fourni une instnce du service avec les repositories injectés

    @Autowired
    private PuzzleRepository puzzleRepository;

    @Autowired
    private ParcoursRepository parcoursRepository;

    @Autowired
    private PuzzleServiceImpl puzzleService;

    private Parcours parcoursTest;
    private Puzzle puzzleTest;


    // @BeforeEach: ce qui est excuté avant chaque test
    @BeforeEach
    void setUp() {
        // Vide les tables
        puzzleRepository.deleteAll();
        parcoursRepository.deleteAll();

        // Crée un parcours
        parcoursTest = new Parcours();
        parcoursTest.setId("Id_parcours");
        parcoursTest.setTitle("Title");
        parcoursTest.setAuthor("Author");
        parcoursTest.setStart("p1");
        parcoursTest = parcoursRepository.save(parcoursTest);

        //crée les routes pour l'énigme
        Map<String, String> route = new HashMap<>();
        route.put("p2", "p3");

        // Crée une énigme
        puzzleTest = new Puzzle();
        puzzleTest.setId("p1");
        puzzleTest.setType("qcm");
        puzzleTest.setPrompt("Prompt");
        puzzleTest.setImage("Image");
        puzzleTest.setRoute(route);
        puzzleTest.setChoices(new ArrayList<>(List.of("A")));
        puzzleTest.setParcours(parcoursTest);
        puzzleTest = puzzleRepository.save(puzzleTest);
    }

    @Test
    // vérifie le nombre d'énigmes récupérées lors du GetAllPuzzle()
    void testGetAllPuzzles() {
        List<Puzzle> result = puzzleService.getAllPuzzles();
        assertEquals(1, result.size());
    }

    @Test
    // Vérifie que l'ID est le m^me
    void testGetPuzzleById() {
        Puzzle result = puzzleService.getPuzzleById(puzzleTest.getId());
        assertEquals(puzzleTest.getId(), result.getId());
    }

    @Test
    // Vérifie que le puzzle est converti en DTO (ID identique)
    void testConvertToDto() {
        PuzzleDto dto = puzzleService.convertToDto(puzzleTest);
        assertEquals(puzzleTest.getId(), dto.getId());
    }

    @Test
    // Vérifie que la taille de la liste lors de la conversion en DTO
    void testConvertAllToDTOs() {
        List<PuzzleDto> result = puzzleService.convertAllToDTOs();
        assertEquals(1, result.size());
    }

    @Test
    // vérifie que CountEnigmes() compte correctement
    void testCountPuzzles() {
        int count = puzzleService.countPuzzles();
        assertEquals(1, count);
    }

}