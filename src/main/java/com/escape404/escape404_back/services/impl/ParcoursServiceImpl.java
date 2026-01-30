package com.escape404.escape404_back.services.impl;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import com.escape404.escape404_back.dto.ParcoursDto;
import com.escape404.escape404_back.models.Puzzle;
import com.escape404.escape404_back.models.Parcours;
import com.escape404.escape404_back.repositories.ParcoursRepository;
import com.escape404.escape404_back.services.ParcoursService;

@Service
public class ParcoursServiceImpl implements ParcoursService {

    private final ParcoursRepository parcoursRepository;

    public ParcoursServiceImpl(ParcoursRepository parcoursRepository) {
        this.parcoursRepository = parcoursRepository;
    }

    @Override
    public List<Parcours> getAllParcours() {
        return parcoursRepository.findAll();
    }

    @Override
    public Parcours getParcoursById(String id) {
        return parcoursRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Parcours not found"));
    }

    @Override
    public String getTitleByParcoursId(String id) {
        Parcours parcours = getParcoursById(id);
        return parcours.getTitle();
    }

    @Override
    public String getAuthorByParcoursId(String id) {
        Parcours parcours = getParcoursById(id);
        return parcours.getAuthor();
    }

    @Override
    public List<Puzzle> getPuzzlesByParcoursId(String parcoursId) {
        Parcours parcours = getParcoursById(parcoursId);
        return parcours.getPuzzles();
    }

    @Override
    public int countParcours() {
        return (int) parcoursRepository.count();
    }

    @Override
    public ParcoursDto convertToDTOById(String id) {
        Parcours parcours = getParcoursById(id);
        ParcoursDto dto = new ParcoursDto();
        dto.setId(parcours.getId());
        dto.setTitle(parcours.getTitle());
        dto.setAuthor(parcours.getAuthor());
        dto.setStart(parcours.getStart());
        dto.setPuzzles(parcours.getPuzzles());
        return dto;
    }

    @Override
    public List<ParcoursDto> convertAllToDTOs() {
        List<Parcours> parcoursList = getAllParcours();
        List<ParcoursDto> dtoList = new ArrayList<>();
        for (Parcours parcours : parcoursList) {
            ParcoursDto dto = new ParcoursDto();
            dto.setId(parcours.getId());
            dto.setTitle(parcours.getTitle());
            dto.setAuthor(parcours.getAuthor());
            dto.setStart(parcours.getStart());
            dto.setPuzzles(parcours.getPuzzles());
            dtoList.add(dto);
        }
        return dtoList;
    }
}

