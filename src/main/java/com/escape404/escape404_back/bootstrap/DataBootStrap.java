package com.escape404.escape404_back.bootstrap;

import com.escape404.escape404_back.models.Parcours;
import com.escape404.escape404_back.models.Puzzle;
import com.escape404.escape404_back.repositories.ParcoursRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.*;

@Component
public class DataBootStrap implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataBootStrap.class);

    // Types d'énigmes obligatoires selon le standard
    private static final Set<String> SUPPORTED_PUZZLE_TYPES = Set.of("qcm", "text", "boolean");

    // Schema version supportée
    private static final int EXPECTED_SCHEMA_VERSION = 1;

    private final ParcoursRepository parcoursRepository;
    private final ResourcePatternResolver resourceResolver;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public DataBootStrap(ParcoursRepository parcoursRepository, ResourcePatternResolver resourceResolver) {
        this.parcoursRepository = parcoursRepository;
        this.resourceResolver = resourceResolver;
    }

    @Override
    public void run(String... args) throws Exception {
        logger.info("🎮 Démarrage du chargement des scénarios escape game (standard manifest.json)...");

        // Éviter les doublons au redémarrage
        if (parcoursRepository.count() > 0) {
            logger.info("📊 {} scénarios déjà en base, chargement ignoré", parcoursRepository.count());
            return;
        }

        try {
            // Scanner tous les fichiers manifest.json dans les sous-dossiers
            Resource[] manifestFiles = resourceResolver.getResources("classpath:dataParcours/*/manifest.json");

            if (manifestFiles.length == 0) {
                logger.warn("⚠️ Aucun fichier manifest.json trouvé dans dataParcours/");
                return;
            }

            logger.info("📁 {} fichiers manifest trouvés", manifestFiles.length);

            int loaded = 0;
            int errors = 0;

            for (Resource manifestFile : manifestFiles) {
                try {
                    loadScenarioFromManifest(manifestFile);
                    loaded++;
                    logger.info("Scénario chargé avec succès");
                } catch (ScenarioValidationException e) {
                    logger.error("Erreur de validation du scénario {} : {}",
                               extractScenarioName(manifestFile), e.getMessage());
                    errors++;
                } catch (Exception e) {
                    logger.error("Erreur critique lors du chargement de {} : {}",
                               manifestFile.getFilename(), e.getMessage());
                    errors++;
                }
            }

            logger.info("Chargement terminé : {} scénarios chargés, {} erreurs", loaded, errors);

            if (errors > 0) {
                logger.warn("Attention : {} scénarios n'ont pas pu être chargés", errors);
            }

        } catch (Exception e) {
            logger.error("💥 Erreur critique lors du scan des scénarios", e);
            throw e;
        }
    }

    /**
     * Charge un scénario complet depuis son fichier manifest.json
     * Effectue toutes les validations obligatoires du standard
     */
    private void loadScenarioFromManifest(Resource manifestFile) throws Exception {
        String scenarioName = extractScenarioName(manifestFile);
        logger.debug("📖 Chargement du scénario : {}", scenarioName);

        // 1. Validation existence fichier
        if (!manifestFile.exists()) {
            throw new ScenarioValidationException("manifest.json est absent");
        }

        // 2. Parse JSON
        JsonNode manifest;
        try {
            manifest = objectMapper.readTree(manifestFile.getInputStream());
        } catch (Exception e) {
            throw new ScenarioValidationException("Erreur parsing JSON : " + e.getMessage());
        }

        // 3. Validations obligatoires du standard
        validateManifestStructure(manifest, scenarioName);

        // 4. Créer l'entité Parcours
        Parcours parcours = buildParcoursFromManifest(manifest);

        // 5. Valider et créer les puzzles
        buildPuzzlesFromManifest(manifest, parcours, scenarioName);

        // 6. Validations finales
        validateScenarioIntegrity(parcours, scenarioName);

        // 7. Sauvegarde
        parcoursRepository.save(parcours);
        logger.info("💾 Scénario '{}' sauvegardé avec {} puzzles",
                   parcours.getTitle(), parcours.getPuzzles().size());
    }

    /**
     * Validation de la structure obligatoire du manifest.json
     */
    private void validateManifestStructure(JsonNode manifest, String scenarioName) throws ScenarioValidationException {
        // schemaVersion obligatoire
        if (!manifest.has("schemaVersion")) {
            throw new ScenarioValidationException("schemaVersion est absent");
        }

        int schemaVersion = manifest.get("schemaVersion").asInt(-1);
        if (schemaVersion != EXPECTED_SCHEMA_VERSION) {
            throw new ScenarioValidationException("schemaVersion est inconnue : " + schemaVersion + " (attendu: " + EXPECTED_SCHEMA_VERSION + ")");
        }

        // Champs obligatoires
        validateRequiredStringField(manifest, "id", scenarioName);
        validateRequiredStringField(manifest, "title", scenarioName);
        validateRequiredStringField(manifest, "author", scenarioName);
        validateRequiredStringField(manifest, "start", scenarioName);

        // Puzzles obligatoire
        if (!manifest.has("puzzles") || !manifest.get("puzzles").isObject()) {
            throw new ScenarioValidationException("puzzles est absent ou invalide");
        }

        if (manifest.get("puzzles").size() == 0) {
            throw new ScenarioValidationException("puzzles ne peut pas être vide");
        }
    }

    private void validateRequiredStringField(JsonNode manifest, String fieldName, String scenarioName) throws ScenarioValidationException {
        if (!manifest.has(fieldName) || manifest.get(fieldName).asText().trim().isEmpty()) {
            throw new ScenarioValidationException(fieldName + " est absent ou vide");
        }
    }

    /**
     * Construction de l'entité Parcours depuis le manifest
     */
    private Parcours buildParcoursFromManifest(JsonNode manifest) {
        String id = manifest.get("id").asText().trim();
        String title = manifest.get("title").asText().trim();
        String author = manifest.get("author").asText().trim();
        String start = manifest.get("start").asText().trim();

        return new Parcours(id, title, author, start);
    }

    /**
     * Construction et validation des puzzles
     */
    private void buildPuzzlesFromManifest(JsonNode manifest, Parcours parcours, String scenarioName) throws Exception {
        JsonNode puzzlesNode = manifest.get("puzzles");
        Set<String> allPuzzleIds = new HashSet<>();

        // Première passe : collecter tous les IDs de puzzles
        puzzlesNode.fieldNames().forEachRemaining(allPuzzleIds::add);

        // Vérifier que le puzzle de départ existe
        String startPuzzleId = parcours.getStart();
        if (!allPuzzleIds.contains(startPuzzleId)) {
            throw new ScenarioValidationException("Puzzle de départ '" + startPuzzleId + "' inexistant");
        }

        // Deuxième passe : créer et valider chaque puzzle
        for (String puzzleId : allPuzzleIds) {
            JsonNode puzzleNode = puzzlesNode.get(puzzleId);
            Puzzle puzzle = buildAndValidatePuzzle(puzzleId, puzzleNode, allPuzzleIds, scenarioName, parcours);
            parcours.addPuzzle(puzzle);
        }

        // Mettre à jour le puzzle de départ avec l'ID unique
        String uniqueStartId = parcours.getId() + "_" + startPuzzleId;
        parcours.setStart(uniqueStartId);
    }

    /**
     * Construction et validation d'un puzzle individuel
     */
    private Puzzle buildAndValidatePuzzle(String puzzleId, JsonNode puzzleNode, Set<String> allPuzzleIds, String scenarioName, Parcours parcours) throws Exception {
        // Validation des champs obligatoires du puzzle
        validatePuzzleRequiredFields(puzzleNode, puzzleId);

        String type = puzzleNode.get("type").asText().trim();
        String prompt = puzzleNode.get("prompt").asText().trim();
        String image = puzzleNode.get("image").asText().trim();

        // Validation du type d'énigme
        if (!SUPPORTED_PUZZLE_TYPES.contains(type)) {
            throw new ScenarioValidationException("Type d'énigme non supporté : " + type);
        }

        // Validation et parsing des routes
        Map<String, String> routes = parseAndValidateRoutes(puzzleNode, puzzleId, allPuzzleIds);

        // Transformer les routes pour utiliser des IDs uniques
        Map<String, String> uniqueRoutes = new HashMap<>();
        for (Map.Entry<String, String> route : routes.entrySet()) {
            String answer = route.getKey();
            String destination = route.getValue();

            // Si la destination est un puzzle (pas end_), la transformer en ID unique
            if (!destination.startsWith("end_")) {
                destination = parcours.getId() + "_" + destination;
            }

            uniqueRoutes.put(answer, destination);
        }

        // Validation et parsing des choices (seulement pour QCM)
        List<String> choices = parseAndValidateChoices(puzzleNode, type, routes, puzzleId);

        // Validation de l'image (vérification de l'existence sera faite plus tard)
        validateImageReference(image, scenarioName, puzzleId);

        // Créer un ID unique en combinant l'ID du parcours avec l'ID logique du puzzle
        String uniquePuzzleId = parcours.getId() + "_" + puzzleId;

        return new Puzzle(uniquePuzzleId, type, prompt, image, uniqueRoutes, choices);
    }

    private void validatePuzzleRequiredFields(JsonNode puzzleNode, String puzzleId) throws ScenarioValidationException {
        // Validation des champs string
        String[] stringFields = {"type", "prompt", "image"};
        for (String field : stringFields) {
            if (!puzzleNode.has(field) || puzzleNode.get(field).asText().trim().isEmpty()) {
                throw new ScenarioValidationException("Puzzle '" + puzzleId + "' : champ '" + field + "' absent ou vide");
            }
        }

        // Validation spéciale pour routes (objet JSON)
        if (!puzzleNode.has("routes") || !puzzleNode.get("routes").isObject() || puzzleNode.get("routes").size() == 0) {
            throw new ScenarioValidationException("Puzzle '" + puzzleId + "' : champ 'routes' absent ou vide");
        }
    }

    /**
     * Parse et valide les routes d'un puzzle
     */
    private Map<String, String> parseAndValidateRoutes(JsonNode puzzleNode, String puzzleId, Set<String> allPuzzleIds) throws ScenarioValidationException {
        JsonNode routesNode = puzzleNode.get("routes");

        if (!routesNode.isObject() || routesNode.size() == 0) {
            throw new ScenarioValidationException("Puzzle '" + puzzleId + "' : routes absent ou vide");
        }

        Map<String, String> routes = new HashMap<>();

        for (Iterator<Map.Entry<String, JsonNode>> it = routesNode.fields(); it.hasNext();) {
            Map.Entry<String, JsonNode> entry = it.next();
            String answer = entry.getKey();
            String nextPuzzleId = entry.getValue().asText().trim();

            // Valider que la destination existe (puzzle ou fin de jeu)
            if (!nextPuzzleId.startsWith("end_") && !allPuzzleIds.contains(nextPuzzleId)) {
                throw new ScenarioValidationException("Route invalide : " + puzzleId + " → " + nextPuzzleId + " (énigme inexistante)");
            }

            routes.put(answer, nextPuzzleId);
        }

        return routes;
    }

    /**
     * Parse et valide les choices pour les QCM
     */
    private List<String> parseAndValidateChoices(JsonNode puzzleNode, String type, Map<String, String> routes, String puzzleId) throws ScenarioValidationException {
        List<String> choices = new ArrayList<>();

        if ("qcm".equals(type)) {
            // Pour les QCM, choices est obligatoire
            if (!puzzleNode.has("choices") || !puzzleNode.get("choices").isArray()) {
                throw new ScenarioValidationException("Puzzle QCM '" + puzzleId + "' : choices absent ou invalide");
            }

            JsonNode choicesNode = puzzleNode.get("choices");
            if (choicesNode.size() == 0) {
                throw new ScenarioValidationException("Puzzle QCM '" + puzzleId + "' : choices ne peut pas être vide");
            }

            for (JsonNode choiceNode : choicesNode) {
                String choice = choiceNode.asText().trim();
                if (choice.isEmpty()) {
                    throw new ScenarioValidationException("Puzzle QCM '" + puzzleId + "' : choix vide trouvé");
                }
                choices.add(choice);
            }

            // Valider que toutes les routes correspondent aux choices (sauf "*")
            for (String routeKey : routes.keySet()) {
                if (!"*".equals(routeKey) && !choices.contains(routeKey)) {
                    throw new ScenarioValidationException("Puzzle QCM '" + puzzleId + "' : route '" + routeKey + "' ne correspond à aucun choix");
                }
            }
        } else {
            // Pour text et boolean, choices ne doit pas être présent
            if (puzzleNode.has("choices")) {
                logger.warn("⚠️ Puzzle '" + puzzleId + "' de type '" + type + "' a un champ 'choices' qui sera ignoré");
            }
        }

        return choices;
    }

    /**
     * Validation basique de la référence d'image
     */
    private void validateImageReference(String image, String scenarioName, String puzzleId) throws ScenarioValidationException {
        if (!image.startsWith("images/")) {
            throw new ScenarioValidationException("Puzzle '" + puzzleId + "' : image doit commencer par 'images/' (trouvé: '" + image + "')");
        }

        // Note: la vérification de l'existence physique du fichier pourrait être ajoutée ici
    }

    /**
     * Validations finales sur l'intégrité du scénario complet
     */
    private void validateScenarioIntegrity(Parcours parcours, String scenarioName) throws ScenarioValidationException {
        if (parcours.getPuzzles().isEmpty()) {
            throw new ScenarioValidationException("Le scénario doit contenir au moins un puzzle");
        }

        // Vérifier qu'il y a au moins une route vers une fin de jeu
        boolean hasEndRoute = parcours.getPuzzles().stream()
            .flatMap(puzzle -> puzzle.getRoute().values().stream())
            .anyMatch(route -> route.startsWith("end_"));

        if (!hasEndRoute) {
            logger.warn("⚠️ Scénario '{}' : aucune route vers une fin de jeu détectée (end_win/end_lose)", scenarioName);
        }

        // Vérifier l'accessibilité des puzzles (détection basique de puzzles orphelins)
        Set<String> accessiblePuzzles = new HashSet<>();
        accessiblePuzzles.add(parcours.getStart());

        boolean changed;
        do {
            changed = false;
            for (Puzzle puzzle : parcours.getPuzzles()) {
                if (accessiblePuzzles.contains(puzzle.getId())) {
                    for (String nextPuzzleId : puzzle.getRoute().values()) {
                        if (!nextPuzzleId.startsWith("end_") && accessiblePuzzles.add(nextPuzzleId)) {
                            changed = true;
                        }
                    }
                }
            }
        } while (changed);

        // Signaler les puzzles orphelins
        for (Puzzle puzzle : parcours.getPuzzles()) {
            if (!accessiblePuzzles.contains(puzzle.getId())) {
                logger.warn("⚠️ Puzzle orphelin détecté : '{}' (non accessible depuis le puzzle de départ)", puzzle.getId());
            }
        }
    }

    /**
     * Extrait le nom du scénario depuis le chemin du fichier manifest
     */
    private String extractScenarioName(Resource manifestFile) {
        try {
            String path = manifestFile.getURL().getPath();
            return new File(path).getParentFile().getName();
        } catch (Exception e) {
            return "inconnu";
        }
    }

    /**
     * Exception personnalisée pour les erreurs de validation de scénario
     */
    public static class ScenarioValidationException extends Exception {
        public ScenarioValidationException(String message) {
            super(message);
        }
    }
}