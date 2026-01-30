package com.escape404.escape404_back.services.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.escape404.escape404_back.dto.PuzzleDto;
import com.escape404.escape404_back.models.Puzzle;
import com.escape404.escape404_back.repositories.PuzzleRepository;
import com.escape404.escape404_back.services.PuzzleService;

@Service
public class PuzzleServiceImpl implements PuzzleService {

    private final PuzzleRepository puzzleRepository;

    public PuzzleServiceImpl(PuzzleRepository puzzleRepository) {
        this.puzzleRepository = puzzleRepository;
    }

    @Override
    public List<Puzzle> getAllPuzzles() {
        return puzzleRepository.findAll();
    }

    @Override
    public Puzzle getPuzzleById(String id) {
        return puzzleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("puzzle non trouvée"));
    }

    @Override
    public List<Puzzle> getPuzzlesByParcoursId(String parcoursId) {
        return puzzleRepository.findByParcoursId(parcoursId);
    }
    @Override
    public PuzzleDto convertToDto(Puzzle puzzle) {
        PuzzleDto dto = new PuzzleDto();
        dto.setId(puzzle.getId());
        dto.setType(puzzle.getType());
        dto.setPrompt(puzzle.getPrompt());
        dto.setImage(puzzle.getImage());
        dto.setIdParcours(puzzle.getParcours() != null ? puzzle.getParcours().getId() : null);
        dto.setRoute(puzzle.getRoute());
        dto.setChoices(puzzle.getChoices());
        return dto;
    }

    @Override
    public List<PuzzleDto> convertAllToDTOs() {
        List<PuzzleDto> dtoList = new ArrayList<>();
        for (Puzzle e : getAllPuzzles()) {
            dtoList.add(convertToDto(e));
        }
        return dtoList;
    }

    @Override
    public int countPuzzles() {
        return (int) puzzleRepository.count();
    }
}
