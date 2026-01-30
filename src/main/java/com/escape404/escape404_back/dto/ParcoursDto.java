package com.escape404.escape404_back.dto;

import java.util.ArrayList;
import java.util.List;

import com.escape404.escape404_back.models.Puzzle;

public class ParcoursDto {

    private String id;
    private String title;
    private String author;
    private String start;
    private List<Puzzle> puzzles = new ArrayList<>();

    public ParcoursDto() {}

    public ParcoursDto(String id, String title, String author, String start) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.start = start;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getStart() { return start; }
    public void setStart(String start) { this.start = start; }

    public List<Puzzle> getPuzzles() { return puzzles; }
    public void setPuzzles(List<Puzzle> puzzles) { this.puzzles = puzzles; }
}
