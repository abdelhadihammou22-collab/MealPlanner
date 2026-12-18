const grid = document.getElementById("recipesGrid");
const countLabel = document.getElementById("recipeCount");
const tagSelect = document.getElementById("tagSelect");
const errorBox = document.getElementById("errorBox");

function showError(msg) {
    errorBox.textContent = msg;
    errorBox.classList.remove("d-none");
}

function clearError() {
    errorBox.classList.add("d-none");
}

// Charge les tags pour remplir la liste deroulante
async function loadTags() {
    try {
        const res = await fetch("api/tags");
        const tags = await res.json();
        tags.forEach(t => {
            const opt = document.createElement("option");
            opt.value = t.name;
            opt.textContent = `${t.name} (${t.count})`;
            tagSelect.appendChild(opt);
        });
    } catch (e) {
        showError("Unable to load tags.");
    }
}

// Recupere les recettes selon les filtres choisis
async function loadRecipes() {
    clearError();
    const params = new URLSearchParams();
    const q = document.getElementById("searchInput").value.trim();
    const tag = tagSelect.value;
    const maxTime = document.getElementById("timeSelect").value;

    if (q) params.set("q", q);
    if (tag) params.set("tag", tag);
    if (maxTime) params.set("maxTime", maxTime);

    const url = "api/recipes" + (params.toString() ? "?" + params.toString() : "");
    try {
        const res = await fetch(url);
        if (!res.ok) {
            const err = await res.json();
            showError(err.message || "Error loading recipes");
            return;
        }
        const recipes = await res.json();
        renderRecipes(recipes);
    } catch (e) {
        showError("Network error while loading recipes.");
    }
}

// Affiche les cartes de recettes dans la page
function renderRecipes(recipes) {
    grid.innerHTML = "";
    countLabel.textContent = `${recipes.length} recipe${recipes.length > 1 ? "s" : ""}`;

    if (recipes.length === 0) {
        grid.innerHTML = `<p class="text-muted">No recipes found.</p>`;
        return;
    }

    recipes.forEach(r => {
        const card = document.createElement("div");
        card.className = "recipe-card p-3 d-flex flex-wrap justify-content-between align-items-center gap-3";

        const tagsHtml = (r.tags || [])
            .map(t => `<span class="tag-badge me-1">${t}</span>`)
            .join("");

        let optionsHtml = "";
        for (let i = 1; i <= 5; i++) {
            optionsHtml += `<option value="${i}" ${i === r.rating ? "selected" : ""}>${i}/5</option>`;
        }

        card.innerHTML = `
            <div>
                <h2 class="h5 mb-1">
                    <a class="recipe-link" href="recipe.html?id=${r.id}">${r.title}</a>
                </h2>
                <div class="text-muted small mb-2">
                    ${r.duration} min - ${r.servings} servings
                </div>
                <div>${tagsHtml}</div>
            </div>
            <div class="d-flex align-items-center gap-3">
                <div class="d-flex align-items-center gap-1 small">
                    <span class="fw-semibold">Note :</span>
                    <select class="form-select form-select-sm rating-select" data-id="${r.id}" style="width: auto;">
                        ${optionsHtml}
                    </select>
                </div>
                <button class="fav-btn ${r.favorite ? "active" : ""}" data-id="${r.id}" data-fav="${r.favorite}">
                    ${r.favorite ? "Favori" : "Ajouter"}
                </button>
            </div>
        `;
        grid.appendChild(card);
    });

    grid.querySelectorAll(".rating-select").forEach(sel => {
        sel.addEventListener("change", () => updateRating(sel.dataset.id, Number(sel.value)));
    });

    grid.querySelectorAll(".fav-btn").forEach(btn => {
        btn.addEventListener("click", () => toggleFavorite(btn.dataset.id, btn.dataset.fav !== "true"));
    });
}

// Modifie uniquement la note avec PATCH
async function updateRating(id, rating) {
    const res = await fetch(`api/recipes/${id}`, {
        method: "PATCH",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ rating })
    });
    if (res.ok) loadRecipes();
}

// Modifie uniquement le favori avec PATCH
async function toggleFavorite(id, favorite) {
    const res = await fetch(`api/recipes/${id}`, {
        method: "PATCH",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ favorite })
    });
    if (res.ok) loadRecipes();
}

document.getElementById("filterForm").addEventListener("submit", e => {
    e.preventDefault();
    loadRecipes();
});

loadTags();
loadRecipes();
