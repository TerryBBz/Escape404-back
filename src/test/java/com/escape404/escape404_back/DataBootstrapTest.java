package com.escape404.escape404_back;

import com.escape404.escape404_back.bootstrap.DataBootStrap;
import com.escape404.escape404_back.models.Parcours;
import com.escape404.escape404_back.repositories.ParcoursRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests automatisés obligatoires pour le DataBootstrap
 * Couvre les exigences de la note pédagogique :
 * - Validation d'un scénario valide
 * - Rejet d'un scénario invalide
 * - Progression dans le graphe (routes, route *, boucles)
 *
 * Partie réalisée avec assistance IA: structure des tests de validation JSON
 */
class DataBootstrapTest {

    @Mock
    private ParcoursRepository parcoursRepository;

    @Mock
    private ResourcePatternResolver resourceResolver;

    private DataBootStrap dataBootStrap;
    private ObjectMapper objectMapper = new ObjectMapper();

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        dataBootStrap = new DataBootStrap(parcoursRepository, resourceResolver);
    }

    /**
     * Test 1: Validation d'un scénario valide
     * Vérifie qu'un manifest.json correct est chargé sans erreur
     */
    @Test
    void testValidScenarioLoading() throws Exception {
        // Arrange - Créer un scénario valide
        String validManifest = """
            {
                "schemaVersion": 1,
                "id": "test_scenario",
                "title": "Test Scenario",
                "author": "Test Author",
                "start": "p1",
                "puzzles": {
                    "p1": {
                        "type": "qcm",
                        "prompt": "Question test ?",
                        "image": "images/test.png",
                        "choices": ["Choix A", "Choix B"],
                        "routes": {
                            "Choix A": "end_win",
                            "Choix B": "end_lose"
                        }
                    }
                }
            }
            """;

        Resource manifestResource = createTempManifestFile(validManifest, "valid-scenario");
        when(resourceResolver.getResources("classpath:dataParcours/*/manifest.json"))
            .thenReturn(new Resource[]{manifestResource});
        when(parcoursRepository.count()).thenReturn(0L);

        // Act - Exécuter le bootstrap
        assertDoesNotThrow(() -> dataBootStrap.run());

        // Assert - Vérifier qu'un parcours a été sauvegardé
        verify(parcoursRepository, times(1)).save(any(Parcours.class));
    }

    /**
     * Test 2: Rejet d'un scénario invalide - schemaVersion manquant
     */
    @Test
    void testRejectScenarioMissingSchemaVersion() throws Exception {
        // Arrange - Scénario sans schemaVersion
        String invalidManifest = """
            {
                "id": "test_scenario",
                "title": "Test Scenario",
                "author": "Test Author",
                "start": "p1",
                "puzzles": {
                    "p1": {
                        "type": "qcm",
                        "prompt": "Question test ?",
                        "image": "images/test.png",
                        "choices": ["Choix A"],
                        "routes": {"*": "end_win"}
                    }
                }
            }
            """;

        Resource manifestResource = createTempManifestFile(invalidManifest, "invalid-scenario");
        when(resourceResolver.getResources("classpath:dataParcours/*/manifest.json"))
            .thenReturn(new Resource[]{manifestResource});
        when(parcoursRepository.count()).thenReturn(0L);

        // Act & Assert - Le bootstrap doit s'exécuter mais ne pas sauvegarder le scénario invalide
        assertDoesNotThrow(() -> dataBootStrap.run());
        verify(parcoursRepository, never()).save(any(Parcours.class));
    }

    /**
     * Test 3: Rejet d'un scénario invalide - type d'énigme non supporté
     */
    @Test
    void testRejectUnsupportedPuzzleType() throws Exception {
        // Arrange - Scénario avec type "slider" non supporté
        String invalidManifest = """
            {
                "schemaVersion": 1,
                "id": "test_scenario",
                "title": "Test Scenario",
                "author": "Test Author",
                "start": "p1",
                "puzzles": {
                    "p1": {
                        "type": "slider",
                        "prompt": "Question test ?",
                        "image": "images/test.png",
                        "routes": {"*": "end_win"}
                    }
                }
            }
            """;

        Resource manifestResource = createTempManifestFile(invalidManifest, "invalid-type");
        when(resourceResolver.getResources("classpath:dataParcours/*/manifest.json"))
            .thenReturn(new Resource[]{manifestResource});
        when(parcoursRepository.count()).thenReturn(0L);

        // Act & Assert
        assertDoesNotThrow(() -> dataBootStrap.run());
        verify(parcoursRepository, never()).save(any(Parcours.class));
    }

    /**
     * Test 4: Rejet route invalide - puzzle inexistant
     */
    @Test
    void testRejectInvalidRoute() throws Exception {
        // Arrange - Route vers puzzle inexistant
        String invalidManifest = """
            {
                "schemaVersion": 1,
                "id": "test_scenario",
                "title": "Test Scenario",
                "author": "Test Author",
                "start": "p1",
                "puzzles": {
                    "p1": {
                        "type": "text",
                        "prompt": "Question test ?",
                        "image": "images/test.png",
                        "routes": {
                            "test": "p9",
                            "*": "end_win"
                        }
                    }
                }
            }
            """;

        Resource manifestResource = createTempManifestFile(invalidManifest, "invalid-route");
        when(resourceResolver.getResources("classpath:dataParcours/*/manifest.json"))
            .thenReturn(new Resource[]{manifestResource});
        when(parcoursRepository.count()).thenReturn(0L);

        // Act & Assert
        assertDoesNotThrow(() -> dataBootStrap.run());
        verify(parcoursRepository, never()).save(any(Parcours.class));
    }

    /**
     * Test 5: Validation QCM - route non présente dans choices
     */
    @Test
    void testRejectQcmInvalidChoiceRoute() throws Exception {
        // Arrange - QCM avec route ne correspondant pas aux choix
        String invalidManifest = """
            {
                "schemaVersion": 1,
                "id": "test_scenario",
                "title": "Test Scenario",
                "author": "Test Author",
                "start": "p1",
                "puzzles": {
                    "p1": {
                        "type": "qcm",
                        "prompt": "Question test ?",
                        "image": "images/test.png",
                        "choices": ["Choix A", "Choix B"],
                        "routes": {
                            "Choix C": "end_win",
                            "*": "end_lose"
                        }
                    }
                }
            }
            """;

        Resource manifestResource = createTempManifestFile(invalidManifest, "invalid-qcm");
        when(resourceResolver.getResources("classpath:dataParcours/*/manifest.json"))
            .thenReturn(new Resource[]{manifestResource});
        when(parcoursRepository.count()).thenReturn(0L);

        // Act & Assert
        assertDoesNotThrow(() -> dataBootStrap.run());
        verify(parcoursRepository, never()).save(any(Parcours.class));
    }

    /**
     * Test 6: Progression dans le graphe - scénario avec boucle
     */
    @Test
    void testGraphProgressionWithLoop() throws Exception {
        // Arrange - Scénario avec boucle (p1 -> p2 -> p1)
        String loopManifest = """
            {
                "schemaVersion": 1,
                "id": "loop_scenario",
                "title": "Loop Test",
                "author": "Test Author",
                "start": "p1",
                "puzzles": {
                    "p1": {
                        "type": "boolean",
                        "prompt": "Premier choix ?",
                        "image": "images/test1.png",
                        "routes": {
                            "true": "p2",
                            "false": "p1"
                        }
                    },
                    "p2": {
                        "type": "text",
                        "prompt": "Code secret ?",
                        "image": "images/test2.png",
                        "routes": {
                            "123": "end_win",
                            "*": "p1"
                        }
                    }
                }
            }
            """;

        Resource manifestResource = createTempManifestFile(loopManifest, "loop-scenario");
        when(resourceResolver.getResources("classpath:dataParcours/*/manifest.json"))
            .thenReturn(new Resource[]{manifestResource});
        when(parcoursRepository.count()).thenReturn(0L);

        // Act - Charger le scénario avec boucle
        assertDoesNotThrow(() -> dataBootStrap.run());

        // Assert - Le scénario doit être accepté malgré la boucle
        verify(parcoursRepository, times(1)).save(any(Parcours.class));
    }

    /**
     * Test 7: Progression dans le graphe - route par défaut "*"
     */
    @Test
    void testDefaultRouteHandling() throws Exception {
        // Arrange - Scénario utilisant route par défaut "*"
        String defaultRouteManifest = """
            {
                "schemaVersion": 1,
                "id": "default_route_scenario",
                "title": "Default Route Test",
                "author": "Test Author",
                "start": "p1",
                "puzzles": {
                    "p1": {
                        "type": "text",
                        "prompt": "Entrez le code (ou autre chose) ?",
                        "image": "images/test.png",
                        "routes": {
                            "code123": "end_win",
                            "*": "end_lose"
                        }
                    }
                }
            }
            """;

        Resource manifestResource = createTempManifestFile(defaultRouteManifest, "default-route");
        when(resourceResolver.getResources("classpath:dataParcours/*/manifest.json"))
            .thenReturn(new Resource[]{manifestResource});
        when(parcoursRepository.count()).thenReturn(0L);

        // Act
        assertDoesNotThrow(() -> dataBootStrap.run());

        // Assert
        verify(parcoursRepository, times(1)).save(any(Parcours.class));
    }

    /**
     * Test 8: Validation des 3 types obligatoires
     */
    @Test
    void testAllSupportedPuzzleTypes() throws Exception {
        // Arrange - Scénario avec les 3 types obligatoires
        String allTypesManifest = """
            {
                "schemaVersion": 1,
                "id": "all_types_scenario",
                "title": "All Types Test",
                "author": "Test Author",
                "start": "p1",
                "puzzles": {
                    "p1": {
                        "type": "qcm",
                        "prompt": "Question QCM ?",
                        "image": "images/qcm.png",
                        "choices": ["A", "B", "C"],
                        "routes": {
                            "A": "p2",
                            "*": "end_lose"
                        }
                    },
                    "p2": {
                        "type": "text",
                        "prompt": "Question texte ?",
                        "image": "images/text.png",
                        "routes": {
                            "answer": "p3",
                            "*": "end_lose"
                        }
                    },
                    "p3": {
                        "type": "boolean",
                        "prompt": "Question vrai/faux ?",
                        "image": "images/boolean.png",
                        "routes": {
                            "true": "end_win",
                            "false": "end_lose"
                        }
                    }
                }
            }
            """;

        Resource manifestResource = createTempManifestFile(allTypesManifest, "all-types");
        when(resourceResolver.getResources("classpath:dataParcours/*/manifest.json"))
            .thenReturn(new Resource[]{manifestResource});
        when(parcoursRepository.count()).thenReturn(0L);

        // Act
        assertDoesNotThrow(() -> dataBootStrap.run());

        // Assert - Les 3 types sont supportés
        verify(parcoursRepository, times(1)).save(any(Parcours.class));
    }

    /**
     * Test 9: Gestion aucun manifest trouvé
     */
    @Test
    void testNoManifestFound() throws Exception {
        // Arrange - Aucun manifest trouvé
        when(resourceResolver.getResources("classpath:dataParcours/*/manifest.json"))
            .thenReturn(new Resource[0]);
        when(parcoursRepository.count()).thenReturn(0L);

        // Act
        assertDoesNotThrow(() -> dataBootStrap.run());

        // Assert - Aucune sauvegarde
        verify(parcoursRepository, never()).save(any(Parcours.class));
    }

    /**
     * Test 10: Éviter doublons - parcours déjà en base
     */
    @Test
    void testSkipLoadingWhenDataExists() throws Exception {
        // Arrange - Données déjà existantes
        when(parcoursRepository.count()).thenReturn(5L);

        // Act
        assertDoesNotThrow(() -> dataBootStrap.run());

        // Assert - Pas de scan de ressources si données déjà présentes
        verify(resourceResolver, never()).getResources(anyString());
        verify(parcoursRepository, never()).save(any(Parcours.class));
    }

    // Helper methods

    private Resource createTempManifestFile(String content, String scenarioName) throws IOException {
        Path scenarioDir = tempDir.resolve(scenarioName);
        scenarioDir.toFile().mkdirs();

        File manifestFile = scenarioDir.resolve("manifest.json").toFile();
        objectMapper.writeValue(manifestFile, objectMapper.readTree(content));

        return new FileSystemResource(manifestFile);
    }
}