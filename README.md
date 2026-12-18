# MealPlanner — Planificateur de repas et catalogue de recettes (Jakarta EE)

Auteur : Abdelhadi Hammou


## Présentation du projet

MealPlanner est une application web développée en Jakarta EE 10 (Java 17) autour d'un service web REST et d'une interface client HTML, CSS et JavaScript. Elle permet de gérer un catalogue de recettes et de planifier les repas de la semaine courante :
- Catalogue de recettes : consultation, recherche par mot-clé, filtrage par tag et durée maximale, modification de la note et des favoris, création, modification et suppression.
- Détail d'une recette : recalcul dynamique des quantités d'ingrédients côté serveur selon le nombre de personnes et export au format XML.
- Menu de la semaine : affectation d'une recette et d'un nombre de personnes à chaque créneau, mise à jour immédiate, suppression d'un créneau ou réinitialisation complète de la semaine.

## Architecture technique

L'application repose sur une architecture sans état exposant une API REST sous `/api` et utilisant l'injection de dépendances via Jakarta CDI. Les données sont conservées en mémoire, sans base de données, pendant la durée de vie du serveur.

### Point d'entrée et Ressources REST
- RestApplication : Configure le point d'entrée de l'API REST et enregistre les ressources auprès de GlassFish.
- RecipeResource : Gère les opérations sur les recettes, le filtrage, le recalcul des quantités, l'export XML, la création depuis un formulaire HTML ainsi que le blocage de suppression lorsqu'une recette est utilisée dans le menu.
- TagResource : Fournit la liste des tags avec leur nombre de recettes ainsi que les recettes associées à un tag donné.
- MenuResource : Gère la consultation du menu de la semaine, l'ajout ou la mise à jour d'un créneau, la suppression d'un créneau et le vidage complet de la semaine.

### Repositories
- RecipeRepository : Bean CDI chargeant les recettes initiales depuis `recipes.json` au démarrage. Il centralise le filtrage, la génération d'identifiants uniques et la validation des recettes.
- MenuRepository : Bean CDI stockant les créneaux de la semaine courante et permettant de vérifier si une recette est actuellement planifiée.

### Modèle
- Recipe : Représente une recette avec ses informations, ses tags, sa note, ses ingrédients et ses étapes. Inclut la méthode permettant de recalculer les quantités pour un nombre de personnes donné.
- Ingredient : Représente un ingrédient avec sa quantité, son unité et sa catégorie.
- MealSlot : Représente un créneau du menu hebdomadaire.
- WeeklyMenu : Représente le menu complet de la semaine courante.
- TagCount : Associe un tag à son nombre de recettes.
- ApiError : Représente les messages d'erreur renvoyés en JSON.

### Interface client
Les pages statiques placées dans `webapp` utilisent Bootstrap et communiquent avec l'API REST via `fetch` :
- index.html et index.js : Affiche le catalogue avec les filtres de recherche ainsi que la modification directe de la note et des favoris.
- recipe.html et recipe.js : Affiche le détail d'une recette, permet de recalculer les quantités, de modifier ou supprimer la recette et d'exporter le fichier XML.
- form.html et form.js : Formulaire commun pour la création et la modification d'une recette.
- menu.html et menu.js : Présente le menu sous forme de cartes par jour avec enregistrement immédiat des créneaux.

### Bonus
- RecipeClient : Programme Java en ligne de commande permettant de récupérer une recette pour un nombre de personnes donné et d'afficher ses ingrédients.
- RecipeImporter : Programme Java lisant des recettes depuis un fichier JSON et les ajoutant à l'application via l'API REST.
- Export XML : Bouton sur la page de détail permettant de télécharger la recette au format XML.
