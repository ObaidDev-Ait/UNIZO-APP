/*
 * Projet : UNIZO
 * Fichier : LotCTest.java
 * Description : Tests unitaires de la publication et de la recherche par id
 * Lot C : Détails, favoris, publication
 */
package com.example.unizoapp;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class LotCTest {

    @Test
    public void parsePrice_acceptsPointCommaAndZero() {
        assertEquals(80, ProductFormValidator.parsePrice(" 80 "), 0);
        assertEquals(45.5, ProductFormValidator.parsePrice("45.5"), 0);
        assertEquals(45.5, ProductFormValidator.parsePrice("45,50"), 0);
        assertEquals(0, ProductFormValidator.parsePrice("0"), 0);
    }

    @Test
    public void parsePrice_rejectsInvalidInput() {
        for (String raw : new String[]{null, "", "-5", "abc", "1.2.3", "NaN", "1e5"}) {
            assertEquals(ProductFormValidator.INVALID_PRICE, ProductFormValidator.parsePrice(raw), 0);
        }
    }

    @Test
    public void isTitleValid_requiresThreeCharacters() {
        assertTrue(ProductFormValidator.isTitleValid("USB"));
        assertFalse(ProductFormValidator.isTitleValid("  a "));
        assertFalse(ProductFormValidator.isTitleValid(null));
    }

    @Test
    public void addProduct_keepsPhotoAndSeller() {
        Product added = ProductRepository.addProduct(
                "Lampe", 45.5, "Matériel", "", "/cache/lampe.jpg", "7");

        assertSame(added, ProductRepository.getProductById(added.getId()));
        assertSame(added, ProductRepository.getAllProducts().get(0));
        assertEquals("/cache/lampe.jpg", added.getImageUrl());
        assertEquals("7", added.getSellerId());
    }

    @Test
    public void getProductById_returnsNullWhenUnknown() {
        assertNull(ProductRepository.getProductById("-1"));
        assertNull(ProductRepository.getProductById(null));
    }
}
