package com.escape404.escape404_back;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.escape404.escape404_back.dto.ParcoursDto;
import com.escape404.escape404_back.models.Parcours;
import com.escape404.escape404_back.models.Puzzle;
import com.escape404.escape404_back.repositories.ParcoursRepository;
import com.escape404.escape404_back.repositories.PuzzleRepository;
import com.escape404.escape404_back.services.impl.ParcoursServiceImpl;

/* Utilisation de SpringBootTest car (selon mes recherches): 
ParcoursRepository est une interface Spring Data, 
elle n’a aucune implémentation utilisable sans Spring,
et on ne peux pas l’instancier avec new */
@SpringBootTest
// Chaque test est exécuté dans une transaction
@Transactional
class ParcoursServiceTest {

    // @Autowired fourni une instnce du service avec les repositories injectés

    @Autowired
    private PuzzleRepository puzzleRepository;

    @Autowired
    private ParcoursRepository parcoursRepository;

    @Autowired
    private ParcoursServiceImpl parcoursService;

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
    // vérifie la taille de liste de Parcours + ses propriétés
    void testGetAllParcours() {
        List<Parcours> parcoursList = parcoursService.getAllParcours();
        assertEquals(1, parcoursList.size());
        assertEquals("Title", parcoursList.get(0).getTitle());
    }

    @Test
    // vérifie le nom du parcours trouvé en fonction de son ID (avec getParcoursById())
    void testGetParcoursById() {
        Parcours parcours = parcoursService.getParcoursById(parcoursTest.getId());
        assertEquals(parcoursTest.getTitle(), parcours.getTitle());
    }

    @Test
    // vérifie le nom du parcours trouvé en fonction de son ID (avec getTitleByParcoursId())
    void testGetTitleByParcoursId() {
        String title = parcoursService.getTitleByParcoursId(parcoursTest.getId());
        assertEquals("Title", title);
    }

    /*
    @Test
    // vérifie la taille de la liste + les propriétés de chaques enigmes en fonction de l'ID du parcours
    void testGetPuzzleByParcoursId() {
        List<Puzzle> puzzles = parcoursService.getPuzzleByParcoursId(parcoursTest.getId());
        assertEquals(1, enigmes.size());
        assertEquals("Consigne", enigmes.get(0).getEnigmeConsigne());
    } 
    */

    @Test
    // Vérifie que countParcours() compte bien les parcours
    void testCountParcours() {
        int count = parcoursService.countParcours();
        assertEquals(1, count);
    }

    @Test
    // Vérifie la création du DTO + nom et description doivent correspondrent
    void testConvertToDTOById() {
        ParcoursDto dto = parcoursService.convertToDTOById(parcoursTest.getId());
        assertEquals(parcoursTest.getId(), dto.getId());
        assertEquals("Title", dto.getTitle());
        assertEquals("Author", dto.getAuthor());
    }

    @Test
    // Vérifie la taille de la List de DTO crée + vérifie son nom
    void testConvertAllToDTOs() {
        List<ParcoursDto> dtoList = parcoursService.convertAllToDTOs();
        assertEquals(1, dtoList.size());
        assertEquals("Title", dtoList.get(0).getTitle());
    }

}
