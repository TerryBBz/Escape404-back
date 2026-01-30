package com.escape404.escape404_back;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Tests d'intégration pour PuzzleController
 * Teste tous les endpoints HTTP du controller
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@TestPropertySource(locations = "classpath:application.properties")
class PuzzleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // ========== Tests pour GET /puzzles ==========

    @Test
    void testGetAllPuzzles_ReturnsJsonArray() throws Exception {
        mockMvc.perform(get("/puzzles")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(7)); // 4 + 3 puzzles des 2 parcours
    }

    @Test
    void testGetAllPuzzles_ReturnsCorrectStructure() throws Exception {
        mockMvc.perform(get("/puzzles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].type").exists())
                .andExpect(jsonPath("$[0].prompt").exists())
                .andExpect(jsonPath("$[0].image").exists())
                .andExpect(jsonPath("$[0].route").exists())
                .andExpect(jsonPath("$[0].choices").exists())
                .andExpect(jsonPath("$[0].idParcours").exists());
    }

    // ========== Tests pour GET /puzzles/{puzzleId} ==========

    @Test
    void testGetPuzzleById_ExistingPuzzle() throws Exception {
        mockMvc.perform(get("/puzzles/bureau_professeur_blob_p1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value("bureau_professeur_blob_p1"))
                .andExpect(jsonPath("$.type").value("qcm"))
                .andExpect(jsonPath("$.idParcours").value("bureau_professeur_blob"))
                .andExpect(jsonPath("$.choices").isArray());
    }

    @Test
    void testGetPuzzleById_NonExistingPuzzle_Returns404() throws Exception {
        // Le service lance une RuntimeException avec message "non trouvée"
        // Le GlobalExceptionHandler la convertit en 404 Not Found
        mockMvc.perform(get("/puzzles/puzzle_inexistant"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetPuzzleById_EmptyId_Returns404() throws Exception {
        // Un ID vide/avec espaces cause une RuntimeException avec message "non trouvée"
        mockMvc.perform(get("/puzzles/ "))
                .andExpect(status().isNotFound());
    }

    // ========== Tests pour GET /puzzles/parcours/{parcoursId} ==========

    @Test
    void testGetPuzzlesByParcours_ExistingParcours() throws Exception {
        mockMvc.perform(get("/puzzles/parcours/bureau_professeur_blob"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(4)) // 4 puzzles dans ce parcours
                .andExpect(jsonPath("$[0].idParcours").value("bureau_professeur_blob"));
    }

    @Test
    void testGetPuzzlesByParcours_NonExistingParcours_Returns404() throws Exception {
        // Le ParcoursService lance une RuntimeException avec message "not found"
        // Le GlobalExceptionHandler la convertit en 404 Not Found
        mockMvc.perform(get("/puzzles/parcours/parcours_inexistant"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetPuzzlesByParcours_ValidateAllPuzzlesHaveSameParcours() throws Exception {
        mockMvc.perform(get("/puzzles/parcours/bureau_professeur_blob"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].idParcours").value("bureau_professeur_blob"))
                .andExpect(jsonPath("$[1].idParcours").value("bureau_professeur_blob"))
                .andExpect(jsonPath("$[2].idParcours").value("bureau_professeur_blob"))
                .andExpect(jsonPath("$[3].idParcours").value("bureau_professeur_blob")); // Tous ont le même idParcours (4 puzzles)
    }

    // ========== Tests pour GET /puzzles/image/{parcoursId}/{filename} ==========

    @Test
    void testGetImage_ExistingImage() throws Exception {
        // Test d'une image qui existe (basé sur les manifests)
        mockMvc.perform(get("/puzzles/image/bureau_professeur_blob/images/porte.png"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "image/png"));
    }

    @Test
    void testGetImage_NonExistingImage() throws Exception {
        mockMvc.perform(get("/puzzles/image/bureau_professeur_blob/images/inexistante.png"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetImage_NonExistingParcours() throws Exception {
        mockMvc.perform(get("/puzzles/image/parcours_inexistant/images/test.png"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetImage_InvalidImagePath() throws Exception {
        // Test d'un chemin invalide (sans /images/)
        mockMvc.perform(get("/puzzles/image/bureau_professeur_blob/invalid.png"))
                .andExpect(status().isNotFound());
    }

    // ========== Tests CORS ==========

    @Test
    void testPuzzleEndpoints_CorsHeaders() throws Exception {
        mockMvc.perform(get("/puzzles")
                .header("Origin", "http://localhost:4200"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));

        mockMvc.perform(get("/puzzles/bureau_professeur_blob_p1")
                .header("Origin", "http://localhost:4200"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));
    }

    // ========== Tests cas particuliers ==========

    @Test
    void testGetAllPuzzles_ContainsExpectedPuzzleTypes() throws Exception {
        mockMvc.perform(get("/puzzles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.type == 'qcm')]").exists())
                .andExpect(jsonPath("$[?(@.type == 'text')]").exists())
                .andExpect(jsonPath("$[?(@.type == 'boolean')]").exists());
    }

    @Test
    void testGetPuzzlesByParcours_PuzzleStructureValidation() throws Exception {
        mockMvc.perform(get("/puzzles/parcours/bureau_professeur_blob"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].route").exists())
                .andExpect(jsonPath("$[0].route").isNotEmpty())
                .andExpect(jsonPath("$[?(@.type == 'qcm')].choices").isArray())
                .andExpect(jsonPath("$[?(@.type == 'qcm')].choices").isNotEmpty());
    }
}