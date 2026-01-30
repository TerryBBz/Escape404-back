package com.escape404.escape404_back.controllers;

import java.util.List;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.escape404.escape404_back.services.ParcoursService;
import com.escape404.escape404_back.dto.ParcoursDto;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/parcours")
public class ParcoursController {

    private final ParcoursService parcoursService;

    public ParcoursController (ParcoursService parcoursService)
    {
        this.parcoursService = parcoursService;
    }

    @GetMapping
    public List<ParcoursDto> getAllParcours() {
        return parcoursService.convertAllToDTOs();
    }

}