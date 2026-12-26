/*
 * Projet : UNIZO
 * Fichier : ProductFormValidator.java
 * Description : Validation du formulaire de publication (sans dépendance Android)
 * Lot C : Détails, favoris, publication
 */
package com.example.unizoapp;

final class ProductFormValidator {

    static final double INVALID_PRICE = -1;

    private ProductFormValidator() {}

    static boolean isTitleValid(String title) {
        return title != null && title.trim().length() >= 3;
    }

    /**
     * Accepte "80", "45.5" ou "45,50". Un prix de 0 est permis (don ou échange).
     *
     * @return le prix, ou INVALID_PRICE si la saisie est incorrecte
     */
    static double parsePrice(String raw) {
        String value = (raw == null) ? "" : raw.trim();
        if (!value.matches("[0-9]{1,7}([.,][0-9]{1,2})?")) {
            return INVALID_PRICE;
        }
        return Double.parseDouble(value.replace(',', '.'));
    }
}
