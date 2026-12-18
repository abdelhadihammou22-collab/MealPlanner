package fr.univrouen.mealplanner.model;

// Represente un creneau du menu de la semaine
public class MealSlot {
    private String day;
    private String meal;
    private int recipeId;
    private int servings;

    public MealSlot() {}

    public MealSlot(String day, String meal, int recipeId, int servings) {
        this.day = day;
        this.meal = meal;
        this.recipeId = recipeId;
        this.servings = servings;
    }

    public String getDay() { return day; }
    public void setDay(String day) { this.day = day; }

    public String getMeal() { return meal; }
    public void setMeal(String meal) { this.meal = meal; }

    public int getRecipeId() { return recipeId; }
    public void setRecipeId(int recipeId) { this.recipeId = recipeId; }

    public int getServings() { return servings; }
    public void setServings(int servings) { this.servings = servings; }
}
