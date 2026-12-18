package fr.univrouen.mealplanner;

import fr.univrouen.mealplanner.resource.MenuResource;
import fr.univrouen.mealplanner.resource.RecipeResource;
import fr.univrouen.mealplanner.resource.TagResource;
import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;
import java.util.Set;

@ApplicationPath("/api")
public class RestApplication extends Application {
    @Override
    public Set<Class<?>> getClasses() {
        return Set.of(
            RecipeResource.class,
            TagResource.class,
            MenuResource.class
        );
    }
}
