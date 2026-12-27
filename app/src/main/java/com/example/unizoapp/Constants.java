/*
 * Projet : UNIZO
 * Fichier : Constants.java
 * Description : Clés partagées (extras Intent et session)
 * Lot C : Détails, favoris, publication
 */
package com.example.unizoapp;

public final class Constants {

    // Extras Intent (valeurs identiques à celles déjà lues par ChatActivity)
    public static final String EXTRA_USER_ID = "userId";
    public static final String EXTRA_PRODUCT_ID = "productId";
    public static final String EXTRA_SELLER_ID = "sellerId";

    // Session (SharedPreferences écrites par LoginActivity)
    public static final String PREFS_NAME = "UnizoPrefs";
    public static final String PREF_USER_ID = "userId";
    public static final long DEFAULT_USER_ID = 1L;

    private Constants() {}
}
