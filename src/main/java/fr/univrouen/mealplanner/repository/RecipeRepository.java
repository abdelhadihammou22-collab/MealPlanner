package fr.univrouen.mealplanner.repository;

import fr.univrouen.mealplanner.model.Ingredient;
import fr.univrouen.mealplanner.model.Recipe;
import fr.univrouen.mealplanner.model.TagCount;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@ApplicationScoped
public class RecipeRepository {

    private final Map<Integer, Recipe> recipes = new LinkedHashMap<>();
    private final AtomicInteger idSeq = new AtomicInteger(0);

    // Charge les 14 recettes depuis recipes.json
    @PostConstruct
    public void init() {
        try (InputStream is = getClass().getResourceAsStream("/recipes.json");
             Jsonb jsonb = JsonbBuilder.create()) {
            if (is != null) {
                Recipe[] loaded = jsonb.fromJson(is, Recipe[].class);
                int maxId = 0;
                for (Recipe r : loaded) {
                    recipes.put(r.getId(), r);
                    if (r.getId() > maxId) {
                        maxId = r.getId();
                    }
                }
                idSeq.set(maxId);
            }
        } catch (Exception e) {
            throw new RuntimeException("Impossible de charger recipes.json", e);
        }
    }
    // Filtre les recettes selon le mot-cle, le tag et la duree maximale
    public List<Recipe> findAll(String keyword, String tag, Integer maxTime) {
        return recipes.values().stream()
                .filter(r -> {
                    if (keyword != null && !keyword.isBlank()) {
                        return r.getTitle() != null &&
                               r.getTitle().toLowerCase().contains(keyword.trim().toLowerCase());
                    }
                    return true;
                })
                .filter(r -> {
                    if (tag != null && !tag.isBlank()) {
                        return r.getTags().stream()
                                .anyMatch(t -> t.equalsIgnoreCase(tag.trim()));
                    }
                    return true;
                })
                .filter(r -> maxTime == null || r.getDuration() <= maxTime)
                .sorted(Comparator.comparingInt(Recipe::getId))
                .collect(Collectors.toList());
    }

    public Optional<Recipe> findById(int id) {
        return Optional.ofNullable(recipes.get(id));
    }

    public boolean exists(int id) {
        return recipes.containsKey(id);
    }

    // Genere un nouvel ID unique et ajoute la recette 
    public synchronized Recipe add(Recipe recipe) {
        int id = idSeq.incrementAndGet();
        recipe.setId(id);
        recipes.put(id, recipe);
        return recipe;
    }
    // Remplace la recette existante si elle existe, sinon renvoie Optional.empty()
    public synchronized Optional<Recipe> replace(int id, Recipe updated) {
        if (!recipes.containsKey(id)) {
            return Optional.empty();
        }
        updated.setId(id);
        recipes.put(id, updated);
        return Optional.of(updated);
    }

    public synchronized boolean delete(int id) {
        return recipes.remove(id) != null;
    }
    // Renvoie la liste des tags avec le nombre de recettes pour chaque tag
    public List<TagCount> getTagCounts() {
        Map<String, Long> counts = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Recipe r : recipes.values()) {
            for (String t : r.getTags()) {
                counts.merge(t.toLowerCase(), 1L, Long::sum);
            }
        }
        List<TagCount> result = new ArrayList<>();
        counts.forEach((name, count) -> result.add(new TagCount(name, count)));
        return result;
    }
    // Renvoie la liste des recettes qui contiennent le tag
    public List<Recipe> findByTag(String tag) {
        return recipes.values().stream()
                .filter(r -> r.getTags().stream().anyMatch(t -> t.equalsIgnoreCase(tag)))
                .collect(Collectors.toList());
    }

    // Verifie les champs obligatoires de la recette
    public String validate(Recipe r) {
        if (r == null) return "Recipe body is required";
        if (r.getTitle() == null || r.getTitle().isBlank()) return "Title is required";
        if (r.getDuration() <= 0) return "Duration must be greater than 0";
        if (r.getServings() <= 0) return "Servings must be greater than 0";
        if (r.getRating() < 1 || r.getRating() > 5) return "Rating must be between 1 and 5";
        if (r.getIngredients() != null) {
            for (Ingredient ing : r.getIngredients()) {
                if (ing.getName() == null || ing.getName().isBlank()) {
                    return "Each ingredient must have a name";
                }
                if (ing.getQuantity() <= 0) {
                    return "Each ingredient quantity must be greater than 0";
                }
            }
        }
        return null;
    }
}
