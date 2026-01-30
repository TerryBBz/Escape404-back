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
 * Tests d'intégration pour ParcoursController
 * Teste tous les endpoints HTTP du controller
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@TestPropertySource(locations = "classpath:application.properties")
class ParcoursControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testGetAllParcours_ReturnsJsonArray() throws Exception {
        // Test de l'endpoint GET /parcours
        mockMvc.perform(get("/parcours")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2)); // 2 parcours chargés par DataBootStrap
    }

    @Test
    void testGetAllParcours_ReturnsParcoursWithCorrectStructure() throws Exception {
        // Test de la structure des objets retournés
        mockMvc.perform(get("/parcours"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].title").exists())
                .andExpect(jsonPath("$[0].author").exists())
                .andExpect(jsonPath("$[0].start").exists())
                .andExpect(jsonPath("$[0].puzzles").exists());
    }

    @Test
    void testGetAllParcours_ReturnsExpectedParcours() throws Exception {
        // Test que le parcours spécifique est présent
        mockMvc.perform(get("/parcours"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == 'bureau_professeur_blob')]").exists());
    }

    @Test
    void testGetAllParcours_CorsHeaders() throws Exception {
        // Test des headers CORS
        mockMvc.perform(get("/parcours")
                .header("Origin", "http://localhost:4200"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));
    }
}