package fr.univrouen.mealplanner.resource;

import fr.univrouen.mealplanner.model.ApiError;
import fr.univrouen.mealplanner.model.MealSlot;
import fr.univrouen.mealplanner.repository.MenuRepository;
import fr.univrouen.mealplanner.repository.RecipeRepository;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/menu")
public class MenuResource {

    @Inject
    private MenuRepository menuRepo;

    @Inject
    private RecipeRepository recipeRepo;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getMenu() {
        return Response.ok(menuRepo.getMenu()).build();
    }

    // Rejette automatiquement les jours et repas invalides
    @PUT
    @Path("{day: monday|tuesday|wednesday|thursday|friday|saturday|sunday}/{meal: lunch|dinner}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response setSlot(@PathParam("day") String day,
                            @PathParam("meal") String meal,
                            MealSlot body) {
        if (body == null) {
            return error(400, "Slot payload is required");
        }
        if (!recipeRepo.exists(body.getRecipeId())) {
            return error(400, "Recipe " + body.getRecipeId() + " does not exist");
        }
        if (body.getServings() <= 0) {
            return error(400, "Servings must be greater than 0");
        }

        // Retourne 201 pour un nouveau creneau ou 200 pour une mise a jour
        boolean created = menuRepo.setSlot(day, meal, body.getRecipeId(), body.getServings());
        MealSlot saved = new MealSlot(day, meal, body.getRecipeId(), body.getServings());
        return Response.status(created ? 201 : 200).entity(saved).build();
    }

    @DELETE
    @Path("{day: monday|tuesday|wednesday|thursday|friday|saturday|sunday}/{meal: lunch|dinner}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteSlot(@PathParam("day") String day, @PathParam("meal") String meal) {
        if (!menuRepo.removeSlot(day, meal)) {
            return error(404, "No meal scheduled for " + day + " " + meal);
        }
        return Response.noContent().build();
    }
    @DELETE
    public Response clearMenu() {
        menuRepo.clear();
        return Response.noContent().build();
    }

    private Response error(int status, String message) {
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ApiError(status, message))
                .build();
    }
}
