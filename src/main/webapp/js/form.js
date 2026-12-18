const paramId = new URLSearchParams(window.location.search).get("id");
const errorBox = document.getElementById("errorBox");

function showError(msg) {
    errorBox.textContent = msg;
    errorBox.classList.remove("d-none");
}

// Si un id est present dans l'URL on pre-remplit le formulaire
async function loadExisting() {
    if (!paramId) return;
    document.getElementById("pageTitle").textContent = "Edit recipe";
    const res = await fetch(`api/recipes/${paramId}`);
    if (!res.ok) {
        showError("Unable to load recipe.");
        return;
    }
    const r = await res.json();
    document.getElementById("title").value = r.title || "";
    document.getElementById("description").value = r.description || "";
    document.getElementById("duration").value = r.duration;
    document.getElementById("servings").value = r.servings;
    document.getElementById("rating").value = r.rating;
    document.getElementById("favorite").checked = !!r.favorite;
    document.getElementById("tags").value = (r.tags || []).join(", ");
    document.getElementById("ingredients").value = (r.ingredients || [])
        .map(i => `${i.name}; ${i.quantity}; ${i.unit || ""}; ${i.category || "grocery"}`)
        .join("\n");
    document.getElementById("steps").value = (r.steps || []).join("\n");
}

// Envoie la recette en POST pour une creation ou en PUT pour une modification
document.getElementById("recipeForm").addEventListener("submit", async e => {
    e.preventDefault();
    errorBox.classList.add("d-none");

    const tags = document.getElementById("tags").value
        .split(",").map(s => s.trim()).filter(Boolean);

    const ingredients = document.getElementById("ingredients").value
        .split("\n").map(l => l.trim()).filter(Boolean)
        .map(line => {
            const parts = line.split(";").map(p => p.trim());
            return {
                name: parts[0] || "",
                quantity: parseFloat(parts[1]) || 0,
                unit: parts[2] || "",
                category: parts[3] || "grocery"
            };
        });

    const steps = document.getElementById("steps").value
        .split("\n").map(s => s.trim()).filter(Boolean);

    const payload = {
        title: document.getElementById("title").value.trim(),
        description: document.getElementById("description").value.trim(),
        duration: parseInt(document.getElementById("duration").value, 10),
        servings: parseInt(document.getElementById("servings").value, 10),
        rating: parseInt(document.getElementById("rating").value, 10),
        favorite: document.getElementById("favorite").checked,
        tags,
        ingredients,
        steps
    };

    const url = paramId ? `api/recipes/${paramId}` : "api/recipes";
    const method = paramId ? "PUT" : "POST";

    const res = await fetch(url, {
        method,
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
    });

    if (res.ok) {
        const saved = await res.json();
        window.location.href = `recipe.html?id=${saved.id}`;
    } else {
        const err = await res.json();
        showError(err.message || "Validation error");
    }
});

loadExisting();
