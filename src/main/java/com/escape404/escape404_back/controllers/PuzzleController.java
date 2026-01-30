package com.escape404.escape404_back.controllers;

import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.escape404.escape404_back.dto.PuzzleDto;
import com.escape404.escape404_back.services.ParcoursService;
import com.escape404.escape404_back.services.PuzzleService;


@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/puzzles")
public class PuzzleController {

    private final PuzzleService puzzleService;
    private final ParcoursService parcoursService;

    public PuzzleController(PuzzleService puzzleService, ParcoursService parcoursService) {
        this.puzzleService = puzzleService;
        this.parcoursService = parcoursService;
    }

    @GetMapping
    public List<PuzzleDto> getAllPuzzles() {
        return puzzleService.convertAllToDTOs();
    }

    @GetMapping("/{puzzleId}")
    public PuzzleDto getPuzzleById(@PathVariable String puzzleId) {
        return puzzleService.convertToDto(puzzleService.getPuzzleById(puzzleId));
    }

    @GetMapping("/parcours/{parcoursId}")
    public List<PuzzleDto> getPuzzlesByParcours(@PathVariable String parcoursId) {
        return parcoursService.getPuzzlesByParcoursId(parcoursId)
                            .stream()
                            .map(puzzleService::convertToDto)
                            .toList();
    }

    @GetMapping("/image/{parcoursId}/{*filename}")
    public ResponseEntity<Resource> getImage( @PathVariable String parcoursId, @PathVariable String filename) {

        // Chemin dans resources - normalisation pour éviter les doubles slashes
        String cleanFilename = filename.startsWith("/") ? filename.substring(1) : filename;
        String resourcePath = "dataParcours/" + parcoursId + "/" + cleanFilename;
        Resource resource = new ClassPathResource(resourcePath);

        // Vérifie si le fichier existe
        if (!resource.exists() || !resource.isReadable()) {
            return ResponseEntity.notFound().build();
        }

        // Déterminer le type de contenu
        String contentType;
        try {
            contentType = Files.probeContentType(resource.getFile().toPath());
            if (contentType == null) contentType = "application/octet-stream";
        } catch (IOException e) {
            contentType = "application/octet-stream";
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .body(resource);
        }

}
