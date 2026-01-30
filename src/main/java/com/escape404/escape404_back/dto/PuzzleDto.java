package com.escape404.escape404_back.dto;
import java.util.List;
import java.util.Map;

public class PuzzleDto {

    private String id;
    private String type;
    private String prompt;
    private String image; 
    private Map<String, String> route;
    private String idparcours;
    private List<String> choices;

    public PuzzleDto() {}

    public PuzzleDto(
            String id,
            String type,
            String image,
            String prompt,
            String idParcours,
            Map<String, String> route,
            List<String> choices
    ) {
        this.id = id;
        this.type = type;
        this.image = image;
        this.prompt = prompt;
        this.route = route;
        this.idparcours = idParcours;
        this.choices = choices;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public String getPrompt() { return prompt; }
    public void setPrompt(String prompt) { this.prompt = prompt; }

    public String getIdParcours() { return idparcours; }
    public void setIdParcours(String idparcours) { this.idparcours = idparcours; }

    public Map<String, String> getRoute() { return route; }
    public void setRoute(Map<String, String> route) {
        this.route = route;
    }

    public List<String> getChoices() { return choices; }
    public void setChoices(List<String> choices) { this.choices = choices; }
}
