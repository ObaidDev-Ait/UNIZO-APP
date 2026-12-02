/*
 * Projet : UNIZO
 * Fichier : FavoritesActivity.java
 * Description : Écran affichant les produits mis en favoris depuis le catalogue
 * Responsable(s) :
 * - Lina Belarbi
 */
package com.example.unizoapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class FavoritesActivity extends AppCompatActivity implements ProductAdapter.OnProductClickListener {

    private ProductAdapter adapter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        Toolbar toolbar = findViewById(R.id.tb_favorites);
        setSupportActionBar(toolbar);

        tvEmpty = findViewById(R.id.tv_empty_favorites);

        RecyclerView rvFavorites = findViewById(R.id.rv_favorites);
        rvFavorites.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new ProductAdapter(this);
        rvFavorites.setAdapter(adapter);

        NavigationHelper.setupBottomNav(this, R.id.ll_nav_favorites);
        refreshFavorites();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshFavorites();
    }

    private void refreshFavorites() {
        List<Product> favorites = ProductRepository.getFavoriteProducts();
        adapter.setProducts(favorites);
        tvEmpty.setVisibility(favorites.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onProductClick(Product product) {
        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra("productId", parseId(product.getId(), 1L));
        intent.putExtra("sellerId", parseId(product.getSellerId(), 2L));
        startActivity(intent);
    }

    @Override
    public void onFavoriteClick(Product product) {
        ProductRepository.toggleFavorite(product);
        refreshFavorites();
        Toast.makeText(this, "Retiré des favoris", Toast.LENGTH_SHORT).show();
    }

    private long parseId(String rawId, long fallback) {
        try {
            return Long.parseLong(rawId);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
