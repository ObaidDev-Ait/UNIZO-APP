/*
 * Projet : UNIZO
 * Fichier : ProductRepositoryTest.java
 * Description : Tests unitaires pour la liste, la recherche, le filtre et les favoris
 * Responsable(s) :
 * - Lina Belarbi
 */
package com.example.unizoapp;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class ProductRepositoryTest {

    @Test
    public void getAllProducts_returnsInitialList() {
        List<Product> all = ProductRepository.getAllProducts();
        assertFalse(all.isEmpty());
    }

    @Test
    public void filterProducts_byCategoryAndQuery() {
        List<Product> books = ProductRepository.filterProducts("", "Livres");
        assertFalse(books.isEmpty());
        for (Product p : books) {
            assertEquals("Livres", p.getCategory());
        }

        List<Product> search = ProductRepository.filterProducts("casio", ProductRepository.CATEGORY_ALL);
        assertEquals(1, search.size());
        assertTrue(search.get(0).getTitle().contains("Casio"));
    }

    @Test
    public void toggleFavorite_updatesFavoritesList() {
        Product first = ProductRepository.getAllProducts().get(0);
        boolean initial = first.isFavorite();
        boolean toggled = ProductRepository.toggleFavorite(first);
        assertEquals(!initial, toggled);
        assertEquals(toggled, ProductRepository.getFavoriteProducts().contains(first));
        // Restore state
        ProductRepository.toggleFavorite(first);
    }
}
