package fr.univrouen.mealplanner.resource;

import fr.univrouen.mealplanner.model.ApiError;
import fr.univrouen.mealplanner.model.MealSlot;
import fr.univrouen.mealplanner.model.Recipe;
import fr.univrouen.mealplanner.repository.MenuRepository;
import fr.univrouen.mealplanner.repository.RecipeRepository;
import jakarta.inject.Inject;
import jakarta.json.JsonObject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Path("/recipes")
public class RecipeResource {

    @Inject
    private RecipeRepository recipeRepo;

    @Inject
    private MenuRepository menuRepo;
// Renvoie la liste des recettes selon les filtres
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getRecipes(@QueryParam("q") String keyword,
                               @QueryParam("tag") String tag,
                               @QueryParam("maxTime") Integer maxTime) {
        if (maxTime != null && maxTime <= 0) {
            return error(400, "maxTime must be greater than 0");
        }
        List<Recipe> list = recipeRepo.findAll(keyword, tag, maxTime);
        return Response.ok(list).build();
    }

    // Renvoie JSON ou XML selon Accept
    @GET
    @Path("/{id}")
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public Response getRecipe(@PathParam("id") int id,
                              @QueryParam("servings") Integer servings) {
        Optional<Recipe> opt = recipeRepo.findById(id);
        if (opt.isEmpty()) {
            return error(404, "Recipe " + id + " not found");
        }
        Recipe recipe = opt.get();
        if (servings != null) {
            if (servings <= 0) {
                return error(400, "servings must be greater than 0");
            }
            recipe = recipe.copyForServings(servings);
        }
        return Response.ok(recipe).build();
    }
// Crée une recette depuis JSON et retourne 201 avec Location
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createRecipe(Recipe recipe, @Context UriInfo uriInfo) {
        String err = recipeRepo.validate(recipe);
        if (err != null) {
            return error(400, err);
        }
        Recipe saved = recipeRepo.add(recipe);
        URI uri = uriInfo.getAbsolutePathBuilder().path(String.valueOf(saved.getId())).build();
        return Response.created(uri).entity(saved).build();
    }

    // Creation depuis un formulaire HTML avec redirection 303
    @POST
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    public Response createRecipeFromForm(@FormParam("title") String title,
                                         @FormParam("duration") Integer duration,
                                         @FormParam("servings") Integer servings,
                                         @FormParam("tags") String tagsRaw,
                                         @Context UriInfo uriInfo) {
        Recipe recipe = new Recipe();
        recipe.setTitle(title);
        recipe.setDescription("");
        recipe.setDuration(duration != null ? duration : 0);
        recipe.setServings(servings != null ? servings : 0);
        recipe.setRating(3);
        if (tagsRaw != null && !tagsRaw.isBlank()) {
            List<String> tags = Arrays.stream(tagsRaw.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
            recipe.setTags(tags);
        }

        String err = recipeRepo.validate(recipe);
        if (err != null) {
            return error(400, err);
        }
        Recipe saved = recipeRepo.add(recipe);
        URI redirectUri = uriInfo.getBaseUriBuilder()
                .replacePath(uriInfo.getBaseUri().getPath().replaceAll("/api/?$", "/"))
                .path("recipe.html")
                .queryParam("id", saved.getId())
                .build();
        return Response.seeOther(redirectUri).build();
    }
// Remplace la recette existante si elle existe, sinon renvoie 404
    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateRecipe(@PathParam("id") int id, Recipe recipe) {
        if (!recipeRepo.exists(id)) {
            return error(404, "Recipe " + id + " not found");
        }
        String err = recipeRepo.validate(recipe);
        if (err != null) {
            return error(400, err);
        }
        Recipe updated = recipeRepo.replace(id, recipe).orElseThrow();
        return Response.ok(updated).build();
    }

    // Modifie uniquement rating ou favorite
    @PATCH
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response patchRecipe(@PathParam("id") int id, JsonObject body) {
        Optional<Recipe> opt = recipeRepo.findById(id);
        if (opt.isEmpty()) {
            return error(404, "Recipe " + id + " not found");
        }
        if (body == null) {
            return error(400, "Request body is required");
        }
        Recipe recipe = opt.get();
        if (body.containsKey("rating")) {
            int newRating = body.getInt("rating");
            if (newRating < 1 || newRating > 5) {
                return error(400, "Rating must be between 1 and 5");
            }
            recipe.setRating(newRating);
        }
        if (body.containsKey("favorite")) {
            recipe.setFavorite(body.getBoolean("favorite"));
        }
        return Response.ok(recipe).build();
    }

    // Bloque la suppression si la recette est dans le menu
    @DELETE
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteRecipe(@PathParam("id") int id) {
        if (!recipeRepo.exists(id)) {
            return error(404, "Recipe " + id + " not found");
        }
        Optional<MealSlot> slot = menuRepo.findSlotUsingRecipe(id);
        if (slot.isPresent()) {
            MealSlot s = slot.get();
            return error(409, "Recipe " + id + " is used in this week's menu (" + s.getDay() + ", " + s.getMeal() + ")");
        }
        recipeRepo.delete(id);
        return Response.noContent().build();
    }

    private Response error(int status, String message) {
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ApiError(status, message))
                .build();
    }
}
