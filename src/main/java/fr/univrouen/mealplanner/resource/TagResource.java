package fr.univrouen.mealplanner.resource;

import fr.univrouen.mealplanner.model.ApiError;
import fr.univrouen.mealplanner.model.Recipe;
import fr.univrouen.mealplanner.model.TagCount;
import fr.univrouen.mealplanner.repository.RecipeRepository;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/tags")
public class TagResource {

    @Inject
    private RecipeRepository recipeRepo;
    // Renvoie la liste des tags avec le nombre de recettes pour chaque tag
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getTags() {
        List<TagCount> tags = recipeRepo.getTagCounts();
        return Response.ok(tags).build();
    }
    // Renvoie la liste des recettes pour un tag donné
    @GET
    @Path("/{tag}/recipes")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getRecipesByTag(@PathParam("tag") String tag) {
        List<Recipe> list = recipeRepo.findByTag(tag);
        if (list.isEmpty()) {
            return Response.status(404)
                    .entity(new ApiError(404, "No recipes found for tag: " + tag))
                    .build();
        }
        return Response.ok(list).build();
    }
}
