package fr.univrouen.mealplanner.repository;

import fr.univrouen.mealplanner.model.MealSlot;
import fr.univrouen.mealplanner.model.WeeklyMenu;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.LocalDate;
import java.time.temporal.IsoFields;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@ApplicationScoped
public class MenuRepository {

    private final Map<String, MealSlot> slots = new LinkedHashMap<>();

    // Renvoie la semaine courante au format ISO
    public static String currentWeek() {
        LocalDate today = LocalDate.now();
        return String.format("%d-W%02d",
                today.get(IsoFields.WEEK_BASED_YEAR),
                today.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR));
    }

    private String key(String day, String meal) {
        return day.toLowerCase() + ":" + meal.toLowerCase();
    }

    public WeeklyMenu getMenu() {
        return new WeeklyMenu(currentWeek(), new ArrayList<>(slots.values()));
    }

    // Retourne true si le creneau est nouveau et false s'il est remplace
    public synchronized boolean setSlot(String day, String meal, int recipeId, int servings) {
        String k = key(day, meal);
        boolean created = !slots.containsKey(k);
        slots.put(k, new MealSlot(day.toLowerCase(), meal.toLowerCase(), recipeId, servings));
        return created;
    }
    // Supprime le creneau et retourne true si un creneau existait, false sinon
    public synchronized boolean removeSlot(String day, String meal) {
        return slots.remove(key(day, meal)) != null;
    }

    public synchronized void clear() {
        slots.clear();
    }

    // Verifie si une recette est deja utilisee dans le menu
    public Optional<MealSlot> findSlotUsingRecipe(int recipeId) {
        return slots.values().stream()
                .filter(s -> s.getRecipeId() == recipeId)
                .findFirst();
    }
}
