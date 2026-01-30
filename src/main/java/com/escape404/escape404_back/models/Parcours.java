package com.escape404.escape404_back.models;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

@Entity
public class Parcours {

    private static final long schemaVersion = 1L;

    @Id
    private String id;

    private String title;
    private String author;
    private String start;

    @OneToMany(mappedBy = "parcours", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Puzzle> puzzles = new ArrayList<>();

    public Parcours() {}

    public Parcours(String id, String title, String author, String start) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.start = start;
    }

    public void addPuzzle(Puzzle puzzle) {
        puzzles.add(puzzle);
        puzzle.setParcours(this);
    }

    public void removePuzzle(Puzzle puzzle) {
        puzzles.remove(puzzle);
        puzzle.setParcours(null);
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

    @Override
    public String toString() {
        return "Parcours [schemaVersion=" + schemaVersion + ", id=" + id + ", title=" + title + ", author=" + author + ", start=" + start + ", puzzles=" + puzzles + "]";
    }

    @Override
    public int hashCode() {
        return (id == null) ? 0 : id.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Parcours other = (Parcours) obj;
        return id != null && id.equals(other.id);
    }
}
