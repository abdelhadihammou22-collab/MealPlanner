package fr.univrouen.mealplanner.model;

import java.util.ArrayList;
import java.util.List;

// Represente le menu complet de la semaine courante
public class WeeklyMenu {
    private String week;
    private List<MealSlot> slots = new ArrayList<>();

    public WeeklyMenu() {}

    public WeeklyMenu(String week, List<MealSlot> slots) {
        this.week = week;
        this.slots = slots;
    }

    public String getWeek() { return week; }
    public void setWeek(String week) { this.week = week; }

    public List<MealSlot> getSlots() { return slots; }
    public void setSlots(List<MealSlot> slots) { this.slots = slots; }
}
