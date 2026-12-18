package fr.univrouen.mealplanner.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "ingredient")
@XmlAccessorType(XmlAccessType.FIELD)
public class Ingredient {
    private String name;
    private double quantity;
    private String unit;
    private String category;

    public Ingredient() {}

    public Ingredient(String name, double quantity, String unit, String category) {
        this.name = name;
        this.quantity = quantity;
        this.unit = unit != null ? unit : "";
        this.category = category != null ? category : "grocery";
    }

    // Calcule une nouvelle quantite arrondie a deux decimales
    public Ingredient copyWithFactor(double factor) {
        double scaled = Math.round(this.quantity * factor * 100.0) / 100.0;
        return new Ingredient(this.name, scaled, this.unit, this.category);
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getQuantity() { return quantity; }
    public void setQuantity(double quantity) { this.quantity = quantity; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}
