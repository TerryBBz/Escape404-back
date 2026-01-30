package com.escape404.escape404_back.services;

import java.util.List;

import com.escape404.escape404_back.dto.ParcoursDto;
import com.escape404.escape404_back.models.Puzzle;
import com.escape404.escape404_back.models.Parcours;

public interface ParcoursService {
    public List<Parcours> getAllParcours();
    public Parcours getParcoursById(String id);
    public String getTitleByParcoursId(String id);
    public String getAuthorByParcoursId(String id);
    public List<Puzzle> getPuzzlesByParcoursId(String parcoursId);
    public int countParcours();
    public ParcoursDto convertToDTOById(String id);
    public List<ParcoursDto> convertAllToDTOs();

}
