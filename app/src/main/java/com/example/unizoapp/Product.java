/*
 * Projet : UNIZO
 * Fichier : Product.java
 * Description : Modèle représentant un produit du catalogue étudiant
 * Responsable(s) :
 * - Lina Belarbi
 */
package com.example.unizoapp;

public class Product {
    private String id;
    private String title;
    private double price;
    private String category;
    private String description;
    private String imageUrl;
    private String sellerId;
    private boolean favorite;

    public Product() {}

    public Product(String id, String title, double price, String category,
                   String description, String imageUrl, String sellerId) {
        this.id = id;
        this.title = title;
        this.price = price;
        this.category = category;
        this.description = description;
        this.imageUrl = imageUrl;
        this.sellerId = sellerId;
        this.favorite = false;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public double getPrice() { return price; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }
    public String getSellerId() { return sellerId; }
    public boolean isFavorite() { return favorite; }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }
}
