package fr.univrouen.mealplanner.client;

import fr.univrouen.mealplanner.model.Recipe;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.nio.file.Files;
import java.nio.file.Path;

// Lit des recettes depuis un fichier JSON et les envoie via POST
public class RecipeImporter {
    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.out.println("Usage: RecipeImporter <path-to-json-file>");
            return;
        }
        String json = Files.readString(Path.of(args[0]));
        try (Jsonb jsonb = JsonbBuilder.create();
             Client client = ClientBuilder.newClient()) {
            Recipe[] list = jsonb.fromJson(json, Recipe[].class);
            for (Recipe r : list) {
                Response res = client.target("http://localhost:8080/mealplanner/api/recipes")
                        .request(MediaType.APPLICATION_JSON)
                        .post(Entity.json(r));
                System.out.println(r.getTitle() + " -> Status " + res.getStatus() + " | Location: " + res.getLocation());
                res.close();
            }
        }
    }
}
