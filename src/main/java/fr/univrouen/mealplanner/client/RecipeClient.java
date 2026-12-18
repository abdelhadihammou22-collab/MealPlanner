package fr.univrouen.mealplanner.client;

import fr.univrouen.mealplanner.model.Ingredient;
import fr.univrouen.mealplanner.model.Recipe;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

// Client Java en ligne de commande pour recuperer une recette et ses ingredients
public class RecipeClient {
    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: RecipeClient <id> <servings>");
            return;
        }
        String id = args[0];
        String servings = args[1];

        try (Client client = ClientBuilder.newClient()) {
            Response res = client.target("http://localhost:8080/mealplanner/api/recipes/" + id)
                    .queryParam("servings", servings)
                    .request(MediaType.APPLICATION_JSON)
                    .get();

            if (res.getStatus() == 200) {
                Recipe r = res.readEntity(Recipe.class);
                System.out.println(r.getTitle() + " (" + r.getServings() + " servings):");
                for (Ingredient ing : r.getIngredients()) {
                    System.out.println("- " + ing.getName() + ": " + ing.getQuantity() + " " + ing.getUnit());
                }
            } else {
                System.out.println("Error " + res.getStatus() + ": " + res.readEntity(String.class));
            }
        }
    }
}
