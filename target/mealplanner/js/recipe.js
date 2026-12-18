const paramId = new URLSearchParams(window.location.search).get("id");
const errorBox = document.getElementById("errorBox");
const errorText = document.getElementById("errorText");
const content = document.getElementById("recipeContent");
let currentServings = null;
let currentRecipe = null;

function showError(msg) {
    errorText.textContent = msg;
    errorBox.classList.remove("d-none");
}

// Charge la recette depuis le serveur avec le nombre de personnes voulu
async function fetchRecipe(servings = null) {
    if (!paramId) {
        showError("Missing recipe id in URL.");
        return;
    }
    const url = servings ? `api/recipes/${paramId}?servings=${servings}` : `api/recipes/${paramId}`;
    const res = await fetch(url);
    if (!res.ok) {
        const err = await res.json();
        showError(err.message || "Recipe not found");
        return;
    }
    const r = await res.json();
    currentRecipe = r;
    currentServings = r.servings;
    renderRecipe(r);
}

// Remplit la page avec les details de la recette
function renderRecipe(r) {
    content.classList.remove("d-none");
    document.title = `${r.title} - MealPlanner`;
    document.getElementById("crumbTitle").textContent = r.title;
    document.getElementById("rTitle").textContent = r.title;
    document.getElementById("rDuration").textContent = r.duration;
    document.getElementById("rDesc").textContent = r.description || "";
    document.getElementById("editLink").href = `form.html?id=${r.id}`;
    document.getElementById("servingsDisplay").textContent = `${r.servings} servings`;

    document.getElementById("rTags").innerHTML = (r.tags || [])
        .map(t => `<span class="tag-badge me-1">${t}</span>`)
        .join("");

    document.getElementById("rStars").textContent = `Note : ${r.rating}/5`;

    const favBtn = document.getElementById("rFav");
    favBtn.className = `fav-btn ${r.favorite ? "active" : ""}`;
    favBtn.textContent = r.favorite ? "Favori" : "Ajouter aux favoris";
    favBtn.onclick = async () => {
        const res = await fetch(`api/recipes/${r.id}`, {
            method: "PATCH",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ favorite: !r.favorite })
        });
        if (res.ok) fetchRecipe(currentServings);
    };

    const ingList = document.getElementById("ingredientsList");
    ingList.innerHTML = (r.ingredients || []).map(ing => `
        <li class="list-group-item d-flex justify-content-between">
            <span>${ing.name}</span>
            <strong>${ing.quantity}${ing.unit ? " " + ing.unit : ""}</strong>
        </li>
    `).join("");

    const stepsList = document.getElementById("stepsList");
    stepsList.innerHTML = (r.steps || []).map(s => `<li class="mb-2">${s}</li>`).join("");
}

// Boutons pour recalculer les quantites cote serveur
document.getElementById("minusBtn").addEventListener("click", () => {
    if (currentServings > 1) fetchRecipe(currentServings - 1);
});

document.getElementById("plusBtn").addEventListener("click", () => {
    fetchRecipe(currentServings + 1);
});

// Supprime la recette ou affiche l'erreur 409 si elle est dans le menu
document.getElementById("deleteBtn").addEventListener("click", async () => {
    if (!confirm("Delete this recipe?")) return;
    const response = await fetch(`api/recipes/${paramId}`, { method: "DELETE" });
    if (response.status === 204) {
        window.location.href = "index.html";
    } else {
        const error = await response.json();
        showError(`This recipe cannot be deleted: ${error.message}`);
    }
});

// Recupere la recette en XML et lance le telechargement
document.getElementById("exportXmlBtn").addEventListener("click", async () => {
    const res = await fetch(`api/recipes/${paramId}`, {
        headers: { "Accept": "application/xml" }
    });
    if (!res.ok) {
        showError("Unable to export XML.");
        return;
    }
    const xmlText = await res.text();
    const blob = new Blob([xmlText], { type: "application/xml" });
    const link = document.createElement("a");
    link.href = URL.createObjectURL(blob);
    link.download = `recipe-${paramId}.xml`;
    link.click();
});

fetchRecipe();
