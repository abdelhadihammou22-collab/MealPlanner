package fr.univrouen.mealplanner.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.util.ArrayList;
import java.util.List;

// Les annotations necessaires pour l'export XML
@XmlRootElement(name = "recipe")
@XmlAccessorType(XmlAccessType.FIELD)
public class Recipe {
    private int id;
    private String title;
    private String description;
    private int duration;
    private int servings;

    @XmlElementWrapper(name = "tags")
    @XmlElement(name = "tag")
    private List<String> tags = new ArrayList<>();

    private int rating = 3;
    private boolean favorite = false;

    @XmlElementWrapper(name = "ingredients")
    @XmlElement(name = "ingredient")
    private List<Ingredient> ingredients = new ArrayList<>();

    @XmlElementWrapper(name = "steps")
    @XmlElement(name = "step")
    private List<String> steps = new ArrayList<>();

    public Recipe() {}

    // Retourne une copie avec les quantites recalculees sans modifier l'original
    public Recipe copyForServings(int targetServings) {
        Recipe copy = new Recipe();
        copy.setId(this.id);
        copy.setTitle(this.title);
        copy.setDescription(this.description);
        copy.setDuration(this.duration);
        copy.setServings(targetServings);
        copy.setTags(new ArrayList<>(this.tags));
        copy.setRating(this.rating);
        copy.setFavorite(this.favorite);
        copy.setSteps(new ArrayList<>(this.steps));

        double factor = (double) targetServings / this.servings;
        List<Ingredient> scaledList = new ArrayList<>();
        for (Ingredient ing : this.ingredients) {
            scaledList.add(ing.copyWithFactor(factor));
        }
        copy.setIngredients(scaledList);
        return copy;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }

    public int getServings() { return servings; }
    public void setServings(int servings) { this.servings = servings; }

    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags != null ? tags : new ArrayList<>(); }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public boolean isFavorite() { return favorite; }
    public void setFavorite(boolean favorite) { this.favorite = favorite; }

    public List<Ingredient> getIngredients() { return ingredients; }
    public void setIngredients(List<Ingredient> ingredients) { this.ingredients = ingredients != null ? ingredients : new ArrayList<>(); }

    public List<String> getSteps() { return steps; }
    public void setSteps(List<String> steps) { this.steps = steps != null ? steps : new ArrayList<>(); }
}
