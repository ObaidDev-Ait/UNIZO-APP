// Données de test identiques à ProductRepository.java
const products = [
  { id: 1, title: "Manuel d'Algèbre L1", price: 80, category: "Livres", description: "Très bon état, sans annotations. Idéal pour semestre 1." },
  { id: 2, title: "Calculatrice Scientifique Casio", price: 150, category: "Électronique", description: "Fonctionne parfaitement, autorisée aux examens." },
  { id: 3, title: "Polycopié Physique S2", price: 25, category: "Cours", description: "Cours complet + TD corrigés imprimés." },
  { id: 4, title: "Blouse de laboratoire M", price: 60, category: "Matériel", description: "Portée deux fois, 100% coton, taille M." },
  { id: 5, title: "Clé USB 64 Go SanDisk", price: 90, category: "Électronique", description: "Neuve dans son emballage." },
  { id: 6, title: "Annales Java & POO", price: 45, category: "Livres", description: "Recueil d'exercices et sujets d'examens corrigés." },
];
const categories = ["Toutes", "Livres", "Électronique", "Cours", "Matériel"];
const HEART = '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 20.5C5 14.5 3 11.8 3 8.6 3 6 5 4 7.5 4 9.300 4 11 5 12 6.600 13 5 14.700 4 16.500 4 19 4 21 6 21 8.600c0 3.200-2 5.900-9 11.900z"/></svg>';

const $ = (id) => document.getElementById(id);
const favorites = new Set();
let category = categories[0];
let showFavorites = false;

function createProduct(product) {
  const item = document.createElement("li");
  const info = document.createElement("div");
  const name = document.createElement("p");
  const meta = document.createElement("p");
  const price = document.createElement("span");
  name.className = "name";
  name.textContent = product.title;
  meta.className = "meta";
  price.className = "price";
  price.textContent = `${product.price} MAD`;
  meta.append(price, ` · ${product.category}`);
  info.append(name, meta);

  const heart = document.createElement("button");
  heart.type = "button";
  heart.className = "heart";
  heart.dataset.id = product.id;
  heart.innerHTML = HEART;
  heart.setAttribute("aria-label", `Favori : ${product.title}`);
  heart.setAttribute("aria-pressed", favorites.has(product.id));
  heart.addEventListener("click", () => toggleFavorite(product.id));

  item.append(info, heart);
  return item;
}

function toggleFavorite(id) {
  if (!favorites.delete(id)) favorites.add(id);
  render();
  // La liste est reconstruite : on garde le focus clavier au même endroit
  const next = document.querySelector(`.heart[data-id="${id}"]`) || $("tab-fav");
  next.focus({ preventScroll: true });
}

function render() {
  const query = $("search").value.trim().toLowerCase();
  const visible = products.filter((p) =>
    showFavorites
      ? favorites.has(p.id)
      : (category === categories[0] || p.category === category) &&
        `${p.title}\n${p.description}`.toLowerCase().includes(query));

  $("demo-title").textContent = showFavorites ? "Mes favoris" : "Catalogue UNIZO";
  $("search").hidden = showFavorites;
  $("chips").hidden = showFavorites;
  $("products").replaceChildren(...visible.map(createProduct));
  $("products").hidden = visible.length === 0;
  $("empty").hidden = visible.length > 0;
  $("empty").textContent = showFavorites
    ? "Aucun produit en favoris pour le moment"
    : "Aucun produit trouvé";
  $("fav-count").textContent = favorites.size;
  $("tab-home").setAttribute("aria-pressed", !showFavorites);
  $("tab-fav").setAttribute("aria-pressed", showFavorites);
  for (const chip of $("chips").children) {
    chip.setAttribute("aria-pressed", chip.textContent === category);
  }
}

for (const name of categories) {
  const chip = document.createElement("button");
  chip.type = "button";
  chip.textContent = name;
  chip.addEventListener("click", () => { category = name; render(); });
  $("chips").append(chip);
}
$("search").addEventListener("input", render);
$("tab-home").addEventListener("click", () => { showFavorites = false; render(); });
$("tab-fav").addEventListener("click", () => { showFavorites = true; render(); });

$("copy").addEventListener("click", async () => {
  const button = $("copy");
  try {
    await navigator.clipboard.writeText($("clone").textContent);
    button.textContent = "Copié";
  } catch {
    getSelection().selectAllChildren($("clone"));
    button.textContent = "Ctrl + C";
  }
  setTimeout(() => { button.textContent = "Copier"; }, 2000);
});

render();
