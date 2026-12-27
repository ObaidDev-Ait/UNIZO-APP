/*
 * Projet : UNIZO
 * Fichier : ProductRepository.java
 * Description : Dépôt de données fictives en mémoire (liste, recherche, filtre par catégorie, favoris)
 * Responsable(s) :
 * - Lina Belarbi
 */
package com.example.unizoapp;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ProductRepository {

    public static final String CATEGORY_ALL = "Toutes";

    private static final List<Product> products = new ArrayList<>();
    private static boolean initialized = false;

    private ProductRepository() {}

    private static void initData() {
        if (initialized) {
            return;
        }
        initialized = true;

        products.add(new Product("1", "Manuel d'Algèbre L1", 80.0, "Livres",
                "Très bon état, sans annotations. Idéal pour semestre 1.", "ic_camera", "2"));
        products.add(new Product("2", "Calculatrice Scientifique Casio", 150.0, "Électronique",
                "Fonctionne parfaitement, autorisée aux examens.", "ic_camera", "2"));
        products.add(new Product("3", "Polycopié Physique S2", 25.0, "Cours",
                "Cours complet + TD corrigés imprimés.", "ic_camera", "2"));
        products.add(new Product("4", "Blouse de laboratoire M", 60.0, "Matériel",
                "Portée deux fois, 100% coton, taille M.", "ic_camera", "2"));
        products.add(new Product("5", "Clé USB 64 Go SanDisk", 90.0, "Électronique",
                "Neuve dans son emballage.", "ic_camera", "2"));
        products.add(new Product("6", "Annales Java & POO", 45.0, "Livres",
                "Recueil d'exercices et sujets d'examens corrigés.", "ic_camera", "2"));
    }

    public static List<Product> getAllProducts() {
        initData();
        return new ArrayList<>(products);
    }

    public static List<String> getCategories() {
        List<String> categories = new ArrayList<>();
        categories.add(CATEGORY_ALL);
        categories.add("Livres");
        categories.add("Électronique");
        categories.add("Cours");
        categories.add("Matériel");
        return categories;
    }

    /**
     * Recherche par mot-clé (titre ou description) et filtre par catégorie.
     */
    public static List<Product> filterProducts(String query, String category) {
        initData();
        String search = (query == null) ? "" : query.trim().toLowerCase();
        boolean allCategories = (category == null || category.isEmpty() || CATEGORY_ALL.equals(category));

        List<Product> result = new ArrayList<>();
        for (Product p : products) {
            boolean matchesCategory = allCategories || category.equalsIgnoreCase(p.getCategory());
            boolean matchesQuery = search.isEmpty()
                    || (p.getTitle() != null && p.getTitle().toLowerCase().contains(search))
                    || (p.getDescription() != null && p.getDescription().toLowerCase().contains(search));

            if (matchesCategory && matchesQuery) {
                result.add(p);
            }
        }
        return result;
    }

    public static void sortByPrice(List<Product> list, boolean ascending) {
        Collections.sort(list, new Comparator<Product>() {
            @Override
            public int compare(Product a, Product b) {
                return ascending
                        ? Double.compare(a.getPrice(), b.getPrice())
                        : Double.compare(b.getPrice(), a.getPrice());
            }
        });
    }

    public static void addProduct(String title, double price, String category, String description) {
        addProduct(title, price, category, description, "ic_camera", "1");
    }

    public static Product addProduct(String title, double price, String category,
                                     String description, String imageUrl, String sellerId) {
        initData();
        String newId = String.valueOf(products.size() + 1);
        Product product = new Product(newId, title, price, category, description, imageUrl, sellerId);
        products.add(0, product);
        return product;
    }

    /** Retourne le produit, ou null si l'id est inconnu. */
    public static Product getProductById(String id) {
        initData();
        for (Product p : products) {
            if (p.getId().equals(id)) {
                return p;
            }
        }
        return null;
    }

    public static boolean toggleFavorite(Product product) {
        initData();
        if (product == null) {
            return false;
        }
        boolean newState = !product.isFavorite();
        product.setFavorite(newState);
        return newState;
    }

    public static List<Product> getFavoriteProducts() {
        initData();
        List<Product> favorites = new ArrayList<>();
        for (Product p : products) {
            if (p.isFavorite()) {
                favorites.add(p);
            }
        }
        return favorites;
    }
}
