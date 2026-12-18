const days = [
    { key: "monday", label: "Monday" },
    { key: "tuesday", label: "Tuesday" },
    { key: "wednesday", label: "Wednesday" },
    { key: "thursday", label: "Thursday" },
    { key: "friday", label: "Friday" },
    { key: "saturday", label: "Saturday" },
    { key: "sunday", label: "Sunday" }
];
const meals = [
    { key: "lunch", label: "Lunch" },
    { key: "dinner", label: "Dinner" }
];

let allRecipes = [];
const menuBody = document.getElementById("menuBody");
const statusText = document.getElementById("statusText");
const errorBox = document.getElementById("errorBox");

function showError(msg) {
    errorBox.textContent = msg;
    errorBox.classList.remove("d-none");
}

// Charge en meme temps les recettes et le menu actuel
async function init() {
    const [rRes, mRes] = await Promise.all([fetch("api/recipes"), fetch("api/menu")]);
    allRecipes = await rRes.json();
    const menu = await mRes.json();
    renderMenu(menu);
}

// Affiche une carte pour chaque jour de la semaine
function renderMenu(menu) {
    document.getElementById("weekBadge").textContent = menu.week;
    const slotMap = {};
    (menu.slots || []).forEach(s => {
        slotMap[`${s.day}:${s.meal}`] = s;
    });

    menuBody.innerHTML = "";
    days.forEach(day => {
        const col = document.createElement("div");
        col.className = "col-md-6 col-lg-4";

        const slotsHtml = meals.map(meal => {
            const current = slotMap[`${day.key}:${meal.key}`];
            const options = allRecipes.map(r =>
                `<option value="${r.id}" ${current && current.recipeId === r.id ? "selected" : ""}>${r.title}</option>`
            ).join("");

            return `
                <div class="mb-2">
                    <label class="form-label small fw-semibold text-muted mb-1">${meal.label}</label>
                    <div class="input-group input-group-sm">
                        <select class="form-select slot-recipe" data-day="${day.key}" data-meal="${meal.key}">
                            <option value="">-</option>
                            ${options}
                        </select>
                        <input type="number" class="form-control slot-servings" style="max-width: 65px;" min="1"
                               data-day="${day.key}" data-meal="${meal.key}"
                               value="${current ? current.servings : 4}"
                               ${current ? "" : "disabled"}
                               title="Servings">
                    </div>
                </div>
            `;
        }).join("");

        col.innerHTML = `
            <div class="recipe-card p-3 h-100">
                <h2 class="h6 fw-bold mb-3 border-bottom pb-2" style="color: var(--primary);">${day.label}</h2>
                ${slotsHtml}
            </div>
        `;
        menuBody.appendChild(col);
    });

    updateCount(menu.slots ? menu.slots.length : 0);

    menuBody.querySelectorAll(".slot-recipe").forEach(sel => {
        sel.addEventListener("change", () => saveSlot(sel.dataset.day, sel.dataset.meal));
    });
    menuBody.querySelectorAll(".slot-servings").forEach(inp => {
        inp.addEventListener("change", () => saveSlot(inp.dataset.day, inp.dataset.meal));
    });
}

function updateCount(n) {
    statusText.textContent = `${n} / 14 meals planned`;
}

// Enregistre ou supprime un creneau immediatement via PUT ou DELETE
async function saveSlot(day, meal) {
    errorBox.classList.add("d-none");
    const sel = menuBody.querySelector(`.slot-recipe[data-day="${day}"][data-meal="${meal}"]`);
    const inp = menuBody.querySelector(`.slot-servings[data-day="${day}"][data-meal="${meal}"]`);
    const recipeId = sel.value;

    if (!recipeId) {
        inp.disabled = true;
        await fetch(`api/menu/${day}/${meal}`, { method: "DELETE" });
    } else {
        inp.disabled = false;
        const servings = parseInt(inp.value, 10) || 4;
        const res = await fetch(`api/menu/${day}/${meal}`, {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ recipeId: parseInt(recipeId, 10), servings })
        });
        if (!res.ok) {
            const err = await res.json();
            showError(err.message);
            return;
        }
    }

    const mRes = await fetch("api/menu");
    const menu = await mRes.json();
    updateCount(menu.slots.length);
}

// Vide tout le menu de la semaine
document.getElementById("clearWeekBtn").addEventListener("click", async () => {
    if (!confirm("Clear the whole week?")) return;
    await fetch("api/menu", { method: "DELETE" });
    const mRes = await fetch("api/menu");
    renderMenu(await mRes.json());
});

init();
