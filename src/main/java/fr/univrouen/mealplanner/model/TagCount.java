package fr.univrouen.mealplanner.model;

// Represente un tag et son nombre de recettes
public class TagCount {
    private String name;
    private long count;

    public TagCount() {}

    public TagCount(String name, long count) {
        this.name = name;
        this.count = count;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public long getCount() { return count; }
    public void setCount(long count) { this.count = count; }
}
