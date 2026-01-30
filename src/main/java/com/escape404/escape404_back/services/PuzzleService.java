package com.escape404.escape404_back.services;

import java.util.List;

import com.escape404.escape404_back.dto.PuzzleDto;
import com.escape404.escape404_back.models.Puzzle;

public interface PuzzleService {
    public List<Puzzle> getAllPuzzles();
    public Puzzle getPuzzleById(String id);
    public List<Puzzle> getPuzzlesByParcoursId(String parcoursId);
    public PuzzleDto convertToDto(Puzzle puzzle);
    public List<PuzzleDto> convertAllToDTOs();
    public int countPuzzles();
}