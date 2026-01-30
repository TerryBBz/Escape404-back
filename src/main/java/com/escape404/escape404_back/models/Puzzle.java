package com.escape404.escape404_back.models;

import java.util.List;
import java.util.Map;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
public class Puzzle {

    @Id
    private String id;

    private String type;

    @Column(length = 500)
    private String prompt;

    private String image;

    @ElementCollection
    @CollectionTable(name = "puzzle_routes", joinColumns = @JoinColumn(name = "puzzle_id"))
    @MapKeyColumn(name = "route_key")
    @Column(name = "route_value")
    private Map<String, String> route;

    @ManyToOne(optional = false)
    @JoinColumn(name = "parcours_id")
    @JsonIgnore
    private Parcours parcours;

    @ElementCollection
    @CollectionTable(name = "puzzle_choices", joinColumns = @JoinColumn(name = "puzzle_id"))
    @Column(name = "choice")
    private List<String> choices;

    public Puzzle() {}

    public Puzzle(String id, String type, String prompt, String image, Map<String, String> route, List<String> choices) {
        this.id = id;
        this.type = type;
        this.prompt = prompt;
        this.image = image;
        this.route = route;
        this.choices = choices;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getPrompt() { return prompt; }
    public void setPrompt(String prompt) { this.prompt = prompt; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public Map<String, String> getRoute() { return route; }
    public void setRoute(Map<String, String> route) { this.route = route; }

    public Parcours getParcours() { return parcours; }
    public void setParcours(Parcours parcours) { this.parcours = parcours; }

    public List<String> getChoices() { return choices; }
    public void setChoices(List<String> choices) { this.choices = choices; }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((id == null) ? 0 : id.hashCode());
        result = prime * result + ((type == null) ? 0 : type.hashCode());
        result = prime * result + ((prompt == null) ? 0 : prompt.hashCode());
        result = prime * result + ((image == null) ? 0 : image.hashCode());
        result = prime * result + ((route == null) ? 0 : route.hashCode());
        result = prime * result + ((parcours == null) ? 0 : parcours.hashCode());
        result = prime * result + ((choices == null) ? 0 : choices.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        Puzzle other = (Puzzle) obj;
        if (id == null) {
            if (other.id != null)
                return false;
        } else if (!id.equals(other.id))
            return false;
        if (type == null) {
            if (other.type != null)
                return false;
        } else if (!type.equals(other.type))
            return false;
        if (prompt == null) {
            if (other.prompt != null)
                return false;
        } else if (!prompt.equals(other.prompt))
            return false;
        if (image == null) {
            if (other.image != null)
                return false;
        } else if (!image.equals(other.image))
            return false;
        if (route == null) {
            if (other.route != null)
                return false;
        } else if (!route.equals(other.route))
            return false;
        if (parcours == null) {
            if (other.parcours != null)
                return false;
        } else if (!parcours.equals(other.parcours))
            return false;
        if (choices == null) {
            if (other.choices != null)
                return false;
        } else if (!choices.equals(other.choices))
            return false;
        return true;
    }

    @Override
    public String toString() {
        return "Puzzle [id=" + id + ", type=" + type + ", prompt=" + prompt + ", image=" + image + ", route=" + route
                + ", parcours=" + parcours + ", choices=" + choices + "]";
    }
}